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

        // 开局(1-1)赠送初始物品，仅此一次
        if (stage == 1 && level == 1) {
            player.getInventory().addStarterItems();
        }
    }

    public void run() {
        // 保险：如果没有任何敌人，则强制生成一个（避免游戏秒结束）
        if (world.getEnemies().isEmpty()) {
            System.out.println("⚠️ 检测到空敌人，强制生成一个逃跑的史莱姆...");
            int px = player.getX();
            int py = player.getY();
            outer:
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    int nx = px + dx;
                    int ny = py + dy;
                    if (nx >= 0 && nx < world.getWidth() && ny >= 0 && ny < world.getHeight() && world.getTiles()[ny][nx] == '.' && !(nx == px && ny == py)) {
                        Enemy filler = new Enemy(nx, ny, "E级史莱姆", 5, 1, 'E', 3);
                        world.addEnemy(filler);
                        System.out.println("已在 (" + nx + "," + ny + ") 生成保底敌人。");
                        break outer;
                    }
                }
            }
        }

        System.out.println("===== 无尽地牢 =====");
        System.out.println("进入第 " + stage + "-" + level + " 层...");
        System.out.println("如需帮助，输入 H 查看操作说明");
        boolean isChoose = false;

        while (player.isAlive()) {

            if (level == 1 && !isChoose) {
                chooseCards();
                isChoose = true;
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

                // 保存旧玩家状态（包括背包）
                String name = player.getName();
                int oldLevel = player.getLevel();
                int oldExp = player.getExp();
                int oldExpToNext = player.getExpToNext();
                int oldAttack = player.getAttack();
                int oldMaxHp = player.getMaxHp();
                boolean oldSpecialAttack = player.hasSpecialAttack();   // ← 保存永久特殊攻击状态
                Inventory oldInventory = player.getInventory();   // 旧背包

                // 关卡递增
                if (level < MAX_LEVEL) {
                    level++;
                } else {
                    stage++;
                    level = 1;
                }
                System.out.println("你进入了第 " + stage + "-" + level + " 层...");
                isChoose = false;

                // 生成新世界
                world = WorldBuilder.build(stage, level, name);
                player = world.getPlayer();

                // 恢复属性
                player.setLevel(oldLevel);
                player.setExp(oldExp);
                player.setExpToNext(oldExpToNext);
                player.setAttack(oldAttack);
                player.setMaxHp(oldMaxHp);
//                player.setHp((int)(oldMaxHp * 0.6));
                // 过关恢复：当前生命 + 最大生命的 30%，不超过上限
                // 恢复特殊攻击状态...
// 转移背包...
// 层间回血（基于已恢复的最大生命）
                int recovery = (int)(player.getMaxHp() * 0.3);
                player.setHp(Math.min(player.getHp() + recovery, player.getMaxHp()));

                if (oldSpecialAttack) {
                    player.enableSpecialAttack(true);   // ← 恢复永久特殊攻击
                }

                // 转移背包物品（初始物品只会在1-1添加，这里只是把玩家打到的物品带过去）
                for (Item item : oldInventory.getItems()) {
                    player.getInventory().addItem(item);
                }

                continue;
            }

            printMap();

            System.out.print("按B打开背包，方向 (W/A/S/D/Q): ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.isEmpty()) continue;

            char cmd = input.charAt(0);

            if (cmd == 'b') {
                openBackpack();
                continue;
            }

            if (DevConfig.devMode && input.length() == 1 && Character.isDigit(cmd)) {
                switch (cmd) {
                    case '1':
                        forceNextLevel();
                        continue;
                    case '2':
                        forcePrevLevel();
                        continue;
                    case '3':
                        player.setHp(player.getMaxHp());
                        System.out.println("[开发] 生命已回满。");
                        continue;
                    case '4':
                        for (int i = 0; i < 5; i++) player.levelUp();
                        System.out.println("[开发] 已提升5级。");
                        continue;
                }
            }

            if (cmd == 'q') {
                System.out.println("你退出了游戏。");
                break;
            }

            if (cmd == 'h') {
                printHelp();
                continue;
            }

            int dx = 0, dy = 0;
            switch (cmd) {
                case 'w':
                    dy = -1;
                    break;
                case 'a':
                    dx = -1;
                    break;
                case 's':
                    dy = 1;
                    break;
                case 'd':
                    dx = 1;
                    break;
                default:
                    System.out.println("无效输入！按B打开背包，使用 W/A/S/D，或连续按同一方向快速移动。");
                    continue;
            }

            // 步数解析
            int steps;
            if (input.length() > 1 && input.chars().allMatch(c -> c == cmd)) {
                steps = input.length();
            } else {
                steps = 1;
                String numPart = input.substring(1).trim();
                if (!numPart.isEmpty()) {
                    try {
                        steps = Integer.parseInt(numPart);
                        if (steps < 1) steps = 1;
                        if (steps > 100) steps = 100;
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            // 执行多步移动
            for (int i = 0; i < steps; i++) {
                if (!player.isAlive()) break;

                int nx = player.getX() + dx;
                int ny = player.getY() + dy;

                // 1. 先检查敌人（敌人优先）
                Enemy enemy = world.getEnemyAt(nx, ny);
                if (enemy != null) {
                    if (enemy instanceof Boss) {
                        bossBattle((Boss) enemy);
                    } else {
                        battle(enemy);
                    }
                    break;
                }

                // 2. 检查宝箱（没有敌人，且该格子是宝箱）
                if (world.hasChestAt(nx, ny)) {
                    player.setX(nx);
                    player.setY(ny);
                    openChest(nx, ny);
                    break;
                }

                // 3. 普通移动
                if (world.isWalkable(nx, ny)) {
                    player.setX(nx);
                    player.setY(ny);
                } else {
                    System.out.println("此路不通！");
                    break;
                }

                // 移动后检查是否所有敌人已死（可能战斗中死亡）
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
                } else if (world.hasChestAt(x, y)) {
                    System.out.print('$');
                } else {
                    char tile = tiles[y][x];
                    System.out.print(tile == '#' ? '#' : tile == '.' ? '·' : tile);
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    /**
     * 根据怪物等级尝试掉落物品
     */
    private void tryDropLoot(Enemy enemy) {
        Grade grade = enemy.getGrade();
        if (grade == null) return; // 没有等级信息（如旧版敌人或Boss）不处理

        int gradeIndex = grade.ordinal(); // E=0, D=1, C=2, B=3, A=4, S=5
        double dropChance = 0.10 + gradeIndex * 0.05; // 10%~35%
        if (Math.random() < dropChance) {
            // 随机物品：生命药水 50%，攻击护符 25%，防御护符 25%
            int r = (int)(Math.random() * 100);
            Item loot;
            if (r < 50) {
                int healAmount = 10 + (int)(Math.random() * 11); // 10~20点
                loot = new HealthPotion(healAmount);
            } else if (r < 75) {
                loot = new AttackAmulet();
            } else {
                loot = new DefenseAmulet();
            }
            player.getInventory().addItem(loot);
            System.out.println(enemy.getName() + " 掉落了 " + loot.getName() + "！");
        }
    }

    private void battle(Enemy enemy) {
        System.out.println("\n遭遇了 " + enemy.getName() + "！准备战斗！");
        while (player.isAlive() && enemy.isAlive()) {
            player.attack(enemy);
            if (!enemy.isAlive()) {
                System.out.println(enemy.getName() + " 被击败！");
                player.gainExp(enemy.getExpReward());
                // 新增：尝试掉落
                tryDropLoot(enemy);
                break;
            }
            enemy.attack(player);
            if (!player.isAlive()) {
                System.out.println(player.getName() + " 倒下了...");
                break;
            }
            System.out.println("--- 你: HP " + player.getHp() + "/" + player.getMaxHp() + "  |  " + enemy.getName() + ": HP " + enemy.getHp() + "/" + enemy.getMaxHp());
        }
        if (player.isAlive()) {
            System.out.println("战斗结束，你存活了下来！");
        }
    }

    private void printHelp() {
        System.out.println("===== 操作说明 =====");
        System.out.println("B : 打开背包");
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
                System.out.println((i + 1) + ". " + cards[i].getName() + " - " + cards[i].getDesc());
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
            } catch (NumberFormatException ignored) {
            }
            System.out.println("无效输入。");
        }
    }

    private void bossBattle(Boss boss) {
        System.out.println("⚔️ Boss 战开始！⚔️");
        System.out.println("你面对的是：" + boss.getName() + "　(体型：" + boss.getSize() + ")");
        System.out.println("Tips: 尝试从不同方向攻击，也许会发现弱点！");

        while (player.isAlive() && boss.isAlive()) {
            printHealthBar("你的", player.getHp(), player.getMaxHp());
            printHealthBar(boss.getName(), boss.getHp(), boss.getMaxHp());

            String direction = getDirection(player.getX(), player.getY(), boss.getX(), boss.getY());
            System.out.println("你位于 Boss 的 " + direction + " 方向。");

            System.out.print("选择行动：1.攻击  2.防御  ");
            if (player.hasSpecialAttack() || player.hasTempSpecialAttack()) {
                System.out.print("3.特殊攻击（已解锁：会心一击）  ");
            } else {
                System.out.print("3.特殊攻击（未解锁）  ");
            }
            System.out.println("Q.逃跑?");
            String choice = scanner.nextLine().trim().toLowerCase();

            if (choice.equals("b")) {
                openBackpack();
                continue;
            }

            if (choice.equals("q")) {
                if (Math.random() < 0.5) {
                    System.out.println("逃跑成功！Boss 消失了。");
                    world.getEnemies().remove(boss);
                    break;
                } else {
                    System.out.println("逃跑失败！Boss 趁机攻击了你。");
                    int dmg = boss.getAttack();
                    player.takeDamage(dmg);
                    System.out.println("受到 " + dmg + " 点伤害！");
                    if (!player.isAlive()) break;
                    continue;
                }
            }

            boolean defending = false;
            int playerDamage = 0;

            if (choice.equals("1") || choice.equals("3")) {
                if (DevConfig.devMode) {
                    playerDamage = 999;
                    System.out.println("开发者攻击！");
                } else {
                    int baseAtk = player.getAttack();
                    if (choice.equals("3")) {
                        if (!player.hasSpecialAttack() && !player.hasTempSpecialAttack()) {
                            System.out.println("你没有学会特殊攻击！");
                            continue;
                        }
                        if (player.hasTempSpecialAttack()) {
                            player.enableTempSpecialAttack(false);
                        }
                    }
                    double multiplier = getWeakPointMultiplier(direction, boss);
                    playerDamage = (int)(baseAtk * multiplier);
                    if (multiplier > 1.0) {
                        System.out.println("弱点攻击！伤害 x" + multiplier);
                    } else {
                        System.out.println("方向不利，伤害没有加成。");
                    }
                }
                System.out.println("你造成 " + playerDamage + " 点伤害！");
                boss.takeDamage(playerDamage);
            } else if (choice.equals("2")) {
                System.out.println("你进入防御姿态，本回合受到的伤害减半。");
                defending = true;
            } else {
                System.out.println("无效指令，你犹豫了一下，什么也没做。");
            }

            if (!boss.isAlive()) {
                System.out.println(boss.getName() + " 被击败！");
                player.gainExp(boss.getExpReward());
                break;
            }

            // Boss 反击
            if (!DevConfig.devMode) {
                double multi = boss.getAttackMultiplier();
                int rawDmg = (int) (boss.getAttack() * multi);
                if (defending) rawDmg /= 2;
                System.out.println(boss.getName() + " 对你造成 " + rawDmg + " 点伤害！");
                player.takeDamage(rawDmg);
            } else {
                System.out.println("[开发] Boss 攻击无效。");
            }
            player.clearTempEffects();
        }

        if (!player.isAlive()) {
            System.out.println(player.getName() + " 倒下了...");
        } else if (!boss.isAlive()) {
            System.out.println("你战胜了 " + boss.getName() + "！");
        }
    }

    private String getDirection(int px, int py, int bx, int by) {
        int dx = px - bx;
        int dy = py - by;
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? "右" : "左";
        } else if (Math.abs(dy) > Math.abs(dx)) {
            return dy > 0 ? "下" : "上";
        } else {
            if (dx > 0 && dy > 0) return "右下";
            if (dx > 0 && dy < 0) return "右上";
            if (dx < 0 && dy > 0) return "左下";
            return "左上";
        }
    }

    /*private double getDirectionMultiplier(String direction, Boss.Size size) {
        switch (size) {
            case LARGE:
                if (direction.contains("后") || direction.equals("上") || direction.equals("下")) {
                    return 2.0;
                }
                return 1.0;
            case MEDIUM:
                if (direction.equals("左") || direction.equals("右")) {
                    return 2.0;
                }
                return 1.0;
            case SMALL:
                if (direction.contains("前") || direction.equals("上") || direction.equals("下")) {
                    return 1.5;
                }
                return 1.0;
            default:
                return 1.0;
        }
    }*/

    /**
     * 根据玩家相对 Boss 的方位，判断是否攻击到弱点
     * 弱点定义：FRONT = 正面（左右），BACK = 背面，SIDE = 上下
     */
    private double getWeakPointMultiplier(String direction, Boss boss) {
        Boss.WeakPoint weak = boss.getWeakPoint();
        boolean hitWeak = false;
        switch (weak) {
            case FRONT: // 正面：下、左下、右下
                if (direction.equals("下") || direction.equals("左下") || direction.equals("右下"))
                    hitWeak = true;
                break;
            case BACK:  // 背面：上、左上、右上
                if (direction.equals("上") || direction.equals("左上") || direction.equals("右上"))
                    hitWeak = true;
                break;
            case SIDE:  // 侧面：左、右，或任何包含左/右的方向
                if (direction.equals("左") || direction.equals("右") ||
                        direction.contains("左") || direction.contains("右"))
                    hitWeak = true;
                break;
        }
        return hitWeak ? 2.0 : 1.0;
    }



    private void printHealthBar(String owner, int hp, int maxHp) {
        int barLen = 20;
        int filled = (int) ((double) hp / maxHp * barLen);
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
        int oldExp = player.getExp();
        int oldExpToNext = player.getExpToNext();
        int oldAttack = player.getAttack();
        int oldMaxHp = player.getMaxHp();
        boolean oldSpecialAttack = player.hasSpecialAttack();   // ← 保存永久特殊攻击状态
        Inventory oldInventory = player.getInventory();

        world = WorldBuilder.build(stage, level, name);
        player = world.getPlayer();

        player.setLevel(oldLevel);
        player.setExp(oldExp);
        player.setExpToNext(oldExpToNext);
        player.setAttack(oldAttack);
        player.setMaxHp(oldMaxHp);
        player.setHp((int) (oldMaxHp * 0.6));
        if (oldSpecialAttack) {
            player.enableSpecialAttack(true);   // ← 恢复永久特殊攻击
        }
    }

    private void openBackpack() {
        Inventory inv = player.getInventory();
        if (inv.isEmpty()) {
            System.out.println("背包是空的。");
            return;
        }
        System.out.println("===== 背包 =====");
        for (int i = 0; i < inv.getItems().size(); i++) {
            Item item = inv.getItems().get(i);
            System.out.println((i + 1) + ". " + item.getName() + " - " + item.getDescription());
        }
        System.out.println("输入序号使用物品，或按回车返回。");
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) return;
        try {
            int idx = Integer.parseInt(input) - 1;
            inv.useItem(idx, player, this);
        } catch (NumberFormatException e) {
            System.out.println("输入无效。");
        }
    }

    /**
     * 打开宝箱
     */
    private void openChest(int x, int y) {
        System.out.println("\n你发现了一个宝箱！");
        // 随机奖励：生命药水、攻击护符、防御护符
        int r = (int) (Math.random() * 3);
        Item reward;
        switch (r) {
            case 0:
                reward = new HealthPotion(10 + (int) (Math.random() * 11)); // 10~20
                break;
            case 1:
                reward = new AttackAmulet();
                break;
            default:
                reward = new DefenseAmulet();
                break;
        }
        player.getInventory().addItem(reward);
        System.out.println("获得了：" + reward.getName() + " - " + reward.getDescription());
        world.removeChestAt(x, y);
    }
}