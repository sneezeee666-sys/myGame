package com.nuist.dungeon;

import java.util.Scanner;

public class Game {
    private World world;
    private Player player;
    private Scanner scanner;
    private int stage;
    private int level;

    private static final int MAX_LEVEL = 5;

    public Game(String playerName) {
        this.scanner = new Scanner(System.in);
        this.stage = 1;
        this.level = 1;
        this.world = WorldBuilder.build(stage, level, playerName);
        this.player = world.getPlayer();
    }

    public void run() {
        System.out.println("===== 无尽地牢 =====");
        System.out.println("进入第 " + stage + "-" + level + " 层...");
        System.out.println("如需帮助，输入 H 查看操作说明");


        while (player.isAlive()) {
            if (level == 1) {
                chooseCards();
                // 标记已选，防止再次触发
            }

            boolean allDead = true;
            for (Enemy e : world.getEnemies()) {
                if (e.isAlive()) {
                    allDead = false;
                    break;
                }
            }

            if (allDead) {
                System.out.println("本层所有敌人已被消灭！");
                if (level < MAX_LEVEL) {
                    level++;
                } else {
                    stage++;
                    level = 1;
                }
                System.out.println("你进入了第 " + stage + "-" + level + " 层...");
                String name = player.getName();
                int oldLevel = player.getLevel();
                int oldExp = player.getExp();
                int oldExpToNext = player.getExpToNext();
                int oldAttack = player.getAttack();
                int oldMaxHp = player.getMaxHp();

                world = WorldBuilder.build(stage, level, name);
                player = world.getPlayer();
                player.setLevel(oldLevel);
                player.setExp(oldExp);
                player.setExpToNext(oldExpToNext);
                player.setAttack(oldAttack);
                player.setMaxHp(oldMaxHp);
                player.setHp((int)(oldMaxHp * 0.6));
                continue;
            }

            printMap();

            System.out.print("方向 (W/A/S/D/Q): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.isEmpty()) continue;

            char cmd = input.charAt(0);

            if (DevConfig.devMode && input.length() == 1 && Character.isDigit(cmd)) {
                switch (cmd) {
                    case '1': // 下一关
                        forceNextLevel();
                        continue;
                    case '2': // 上一关
                        forcePrevLevel();
                        continue;
                    case '3': // 回满血
                        player.setHp(player.getMaxHp());
                        System.out.println("[开发] 生命已回满。");
                        continue;
                    case '4': // 升5级
                        for (int i = 0; i < 5; i++) player.levelUp();

                        System.out.println("[开发] 已提升5级。");
                        continue;
                }
            }

            if (cmd == 'q') {
                System.out.println("你退出了游戏。");
                break;
            }
            //            帮助提示
            if (cmd == 'h') {
                printHelp();
                continue;
            }


            int dx = 0, dy = 0;
            switch (cmd) {
                case 'w': dy = -1; break;
                case 'a': dx = -1; break;
                case 's': dy = 1;  break;
                case 'd': dx = 1;  break;
                default:
                    System.out.println("无效输入！使用 W/A/S/D，或连续按同一方向快速移动。");
                    continue;
            }



            // ---- 步数解析优化 ----
            int steps;
            if (input.length() > 1 && input.chars().allMatch(c -> c == cmd)) {
                // 输入纯方向字符串如 "www" → 步数 = 长度
                steps = input.length();
            } else {
                // 原逻辑：解析数字或默认1步
                steps = 1;
                String numPart = input.substring(1).trim();
                if (!numPart.isEmpty()) {
                    try {
                        steps = Integer.parseInt(numPart);
                        if (steps < 1) steps = 1;
                        if (steps > 100) steps = 100;
                    } catch (NumberFormatException ignored) {}
                }
            }

            // 执行多步移动
            for (int i = 0; i < steps; i++) {
                if (!player.isAlive()) break;

                int nx = player.getX() + dx;
                int ny = player.getY() + dy;

                Enemy enemy = world.getEnemyAt(nx, ny);
                if (enemy != null) {
                    battle(enemy);
                    break;
                }

                if (world.isWalkable(nx, ny)) {
                    player.setX(nx);
                    player.setY(ny);
                } else {
                    System.out.println("此路不通！");
                    break;
                }

                boolean stillAllDead = true;
                for (Enemy e : world.getEnemies()) {
                    if (e.isAlive()) {
                        stillAllDead = false;
                        break;
                    }
                }
                if (stillAllDead) break;
            }
        }
        System.out.println("游戏结束。你到达了第 " + stage + "-" + level + " 层。");
    }

    private void printMap() {
        char[][] tiles = world.getTiles();
        System.out.println();
        System.out.println("[" + stage + "-" + level + "] " + player.getStatus());
        for (int y = 0; y < world.getHeight(); y++) {
            for (int x = 0; x < world.getWidth(); x++) {
                Enemy e = world.getEnemyAt(x, y);
                if (e != null && e.isAlive()) {
                    System.out.print(e.getSymbol());
                } else if (player.getX() == x && player.getY() == y) {
                    System.out.print(player.getSymbol());
                } else {
                    char tile = tiles[y][x];
                    // 墙壁用砖块，地板用中心点，视觉更柔和
                    System.out.print(tile == '#' ? '█' : tile == '.' ? '·' : tile);
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    private void battle(Enemy enemy) {
        System.out.println("\n遭遇了 " + enemy.getName() + "！准备战斗！");
        while (player.isAlive() && enemy.isAlive()) {
            player.attack(enemy);
            if (!enemy.isAlive()) {
                System.out.println(enemy.getName() + " 被击败！");
                player.gainExp(enemy.getExpReward());
                break;
            }
            enemy.attack(player);
            if (!player.isAlive()) {
                System.out.println(player.getName() + " 倒下了...");
                break;
            }
            System.out.println("--- 你: HP " + player.getHp() + "/" + player.getMaxHp() +
                    "  |  " + enemy.getName() + ": HP " + enemy.getHp() + "/" + enemy.getMaxHp());
        }
        if (player.isAlive()) {
            System.out.println("战斗结束，你存活了下来！");
        }
    }
    private void printHelp() {
        System.out.println("===== 操作说明 =====");
        System.out.println("W / A / S / D  : 移动角色");
        System.out.println("连续输入同方向键 (如 www) 或方向+数字 (如 w3) : 快速移动");
        System.out.println("Q : 退出游戏");
        System.out.println("H : 显示本帮助");
        System.out.println("===================");
    }

    private void chooseCards() {
        System.out.println("\n===== 卡牌强化时间！ =====");
        Card[] cards = {Card.randomCard(), Card.randomCard(), Card.randomCard()};
        boolean canRefresh = true;
        while (true) {
            for (int i = 0; i < 3; i++) {
                System.out.println((i+1) + ". " + cards[i].getName() + " - " + cards[i].getDesc());
            }
            System.out.print("选择一张卡牌 (1/2/3)");
            if (canRefresh) System.out.print("，或输入 r 刷新一次");
            System.out.print("：");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("r") && canRefresh) {
                cards = new Card[]{Card.randomCard(), Card.randomCard(), Card.randomCard()};
                canRefresh = false;
                System.out.println("卡牌已刷新。");
                continue;
            }
            try {
                int idx = Integer.parseInt(input) - 1;
                if (idx >= 0 && idx < 3) {
                    Card selected = cards[idx];
                    selected.applyTo(player);
                    System.out.println("选择了：" + selected.getName());
                    break;
                }
            } catch (NumberFormatException ignored) {}
            System.out.println("无效输入。");
        }
    }

    private void bossBattle(Boss boss) {
        System.out.println("\n⚔️ Boss 战开始！⚔️");
        System.out.println("你面对的是：" + boss.getName());
        while (player.isAlive() && boss.isAlive()) {
            // 显示血条
            printHealthBar("你的", player.getHp(), player.getMaxHp());
            printHealthBar(boss.getName(), boss.getHp(), boss.getMaxHp());

            System.out.println("选择行动：1.攻击  2.防御  3.特殊攻击(需已解锁)  Q.逃跑?");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (choice.equals("q")) {
                System.out.println("你逃跑了！（Boss 不会追）");
                break;
            }

            boolean defending = false;
            if (choice.equals("1")) {
                if (DevConfig.devMode) {
                    // 开发者模式一击必杀
                    System.out.println("开发者攻击！");
                    boss.takeDamage(999);
                } else {
                    player.attack(boss);
                }
            } else if (choice.equals("2")) {
                System.out.println("你进入防御姿态，本回合受到的伤害减半。");
                defending = true;
            } else if (choice.equals("3") && player.hasSpecialAttack()) {
                System.out.println("使用秘技·会心一击！造成双倍伤害！");
                int dmg = player.getAttack() * 2;
                boss.takeDamage(dmg);
                System.out.println("造成了 " + dmg + " 点伤害！");
            } else {
                System.out.println("无效指令，普通攻击。");
                player.attack(boss);
            }

            if (!boss.isAlive()) {
                System.out.println(boss.getName() + " 被击败！");
                player.gainExp(boss.getExpReward());
                break;
            }

            // Boss 反击
            if (!DevConfig.devMode) {
                double multi = boss.getAttackMultiplier();
                int rawDmg = (int)(boss.getAttack() * multi);
                if (defending) rawDmg /= 2;
                System.out.println(boss.getName() + " 对你造成 " + rawDmg + " 点伤害！");
                player.takeDamage(rawDmg);
            } else {
                System.out.println("[开发] Boss 攻击无效。");
            }
        }
        if (!player.isAlive()) {
            System.out.println(player.getName() + " 倒下了...");
        } else if (!boss.isAlive()) {
            System.out.println("Boss 被击败！");
        }
    }

    private void printHealthBar(String owner, int hp, int maxHp) {
        int barLen = 20;
        int filled = (int)((double)hp / maxHp * barLen);
        // 原来：String bar = "█".repeat(filled) + "░".repeat(barLen - filled);
        StringBuilder barBuilder = new StringBuilder();
        for (int i = 0; i < filled; i++) {
            barBuilder.append("█");
        }
        for (int i = 0; i < barLen - filled; i++) {
            barBuilder.append("░");
        }
        String bar = barBuilder.toString();
        System.out.println(owner + " HP: [" + bar + "] " + hp + "/" + maxHp);
    }

    private void forceNextLevel() {
        for (Enemy e : world.getEnemies()) {
            e.takeDamage(999);
        }
    }

    private void forcePrevLevel() {
        if (level > 1) {
            level--;
        } else if (stage > 1) {
            stage--;
            level = MAX_LEVEL;
        } else {
            System.out.println("已经是第一关。");
            return;
        }
        rebuildWorld();
    }

    private void rebuildWorld() {
        String name = player.getName();
        int oldLevel = player.getLevel();
        // ... 保留所有属性
        world = WorldBuilder.build(stage, level, name);
        player = world.getPlayer();
        // 还原玩家属性（同过关逻辑）
        player.setLevel(oldLevel); // ... 其他 setter
    }
}