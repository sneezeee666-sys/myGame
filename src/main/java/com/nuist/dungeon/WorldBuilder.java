package com.nuist.dungeon;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class WorldBuilder {
    private static final Random rand = new Random();

    private static String getBossName(int stage) {
        String[] names = {"石像鬼", "暗黑法师", "独眼巨人", "恶龙", "死亡骑士"};
        if (stage <= names.length) return names[stage-1];
        return "终极魔物";
    }

    /**
     * 生成一关地牢
     * @param stage  大关（1开始）
     * @param level  小关（1开始）
     * @param playerName 玩家名字
     */
    public static World build(int stage, int level, String playerName) {

        // 难度系数：大关影响地图尺寸，小关影响敌人强度
        double diffFactor = 1.0 + (stage - 1) * 0.3 + (level - 1) * 0.1;

        // 地图大小随大关逐渐增大
        int width = 40 + (stage - 1) * 5;
        int height = 20 + (stage - 1) * 3;
        World world = new World(width, height);
        char[][] tiles = world.getTiles();

        if (level == 5) {
            // Boss 层：单个大房间
            int roomW = 10, roomH = 8;
            int roomX = (width - roomW) / 2;
            int roomY = (height - roomH) / 2;
            // 清空房间内部
            for (int y = roomY; y < roomY + roomH; y++) {
                for (int x = roomX; x < roomX + roomW; x++) {
                    tiles[y][x] = '.';
                }
            }
            // 玩家出生在房间中央
            int px = roomX + roomW / 2;
            int py = roomY + roomH / 2;
            Player player = new Player(px, py, playerName);
            world.setPlayer(player);
            // 生成 Boss
            // 在生成 Boss 前，决定体型和对应名字、属性
            Boss.Size size;
            String bossName;

            //用随机数来生成boss
            int bossRandom = rand.nextInt(100);
            if (bossRandom <= 50) {
                size = Boss.Size.SMALL;
                bossName = "哥布林酋长";
            } else if (bossRandom <= 80) {
                size = Boss.Size.MEDIUM;
                bossName = "暗影骑士";
            } else {
                size = Boss.Size.LARGE;
                bossName = "远古巨龙";
            }
            // 你原来的 getBossName 也可改用这个

            Boss boss = new Boss(
                    roomX + roomW / 2, roomY + 2,
                    bossName,
                    30 + stage * 20,                // HP
                    5 + stage * 2,                  // 攻击力
                    50 + stage * 20,                // 经验
                    size
            );
            world.addEnemy(boss);
            System.out.println("你遭遇了本关 Boss：" + bossName);
            return world;
        }

        // 1. 全部填充为墙
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles[y][x] = '█';
            }
        }

        // 2. 随机生成房间（数量也随大关增加）
        int roomCount = 0 + stage*2;  // 大关越高，房间越多
        List<int[]> rooms = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            int rw = 4 + rand.nextInt(6);
            int rh = 4 + rand.nextInt(6);
            int rx = 1 + rand.nextInt(width - rw - 2);
            int ry = 1 + rand.nextInt(height - rh - 2);

            boolean overlap = false;
            for (int[] room : rooms) {
                if (!(rx + rw + 1 < room[0] || room[0] + room[2] + 1 < rx ||
                        ry + rh + 1 < room[1] || room[1] + room[3] + 1 < ry)) {
                    overlap = true;
                    break;
                }
            }
            if (!overlap) {
                rooms.add(new int[]{rx, ry, rw, rh});
                for (int y = ry; y < ry + rh; y++) {
                    for (int x = rx; x < rx + rw; x++) {
                        tiles[y][x] = '.';
                    }
                }
                if (rooms.size() >= roomCount) break;
            }
        }

        // 3. 走廊连接
        for (int i = 0; i < rooms.size() - 1; i++) {
            int[] r1 = rooms.get(i);
            int[] r2 = rooms.get(i + 1);
            int x1 = r1[0] + r1[2] / 2;
            int y1 = r1[1] + r1[3] / 2;
            int x2 = r2[0] + r2[2] / 2;
            int y2 = r2[1] + r2[3] / 2;
            for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
                tiles[y1][x] = '.';
            }
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                tiles[y][x2] = '.';
            }
        }

        // 4. 放置玩家到第一个房间中心
        int[] firstRoom = rooms.get(0);
        int px = firstRoom[0] + firstRoom[2] / 2;
        int py = firstRoom[1] + firstRoom[3] / 2;
        Player player = new Player(px, py, playerName);
        world.setPlayer(player);







        // 5. 放置敌人（等级、数量、属性随难度提升）
        int baseEnemyCount = 3 + level;             // 小关越高敌人越多
        int enemyCount = baseEnemyCount + stage * 2; // 大关也加敌人

        for (int i = 1; i < rooms.size() && enemyCount > 0; i++) {
            int[] room = rooms.get(i);
            // 每个房间最多放2个敌人
            for (int j = 0; j < 2 && enemyCount > 0; j++) {
                int ex = room[0] + 1 + rand.nextInt(room[2] - 2);
                int ey = room[1] + 1 + rand.nextInt(room[3] - 2);
                // 避开玩家出生点
                if (ex == px && ey == py) continue;

                // 随机等级
                Grade grade = randomGrade(stage, level);
                // 根据等级和难度系数计算属性
                int hp = (int)((rand.nextInt(grade.hpMax - grade.hpMin + 1) + grade.hpMin) * diffFactor);
                int atk = (int)((rand.nextInt(grade.atkMax - grade.atkMin + 1) + grade.atkMin) * diffFactor);
                int exp = (int)((rand.nextInt(grade.expMax - grade.expMin + 1) + grade.expMin) * diffFactor);

                String name = randomMonsterName(grade);
                Enemy enemy = new Enemy(ex, ey, name, hp, atk, grade.symbol, exp);
                world.addEnemy(enemy);
                enemyCount--;
            }
        }




        return world;
    }
    // 权重计算
    private static int[] getGradeWeights(int stage, int level) {
        int[] weights = new int[Grade.values().length]; // E, D, C, B, A, S
        weights[0] = 80; // E
        weights[1] = 40;  // D
        weights[2] = 18;  // C
        weights[3] = 10 + stage;            // B
        weights[4] = 6 + stage * 2 + level;// A
        weights[5] = 1 + stage * 3 + level * 2; // S
        // 确保权重不出现负数
        for (int i = 0; i < weights.length; i++) {
            if (weights[i] < 0) weights[i] = 0;
        }
        return weights;
    }

    private static Grade randomGrade(int stage, int level) {
        int[] weights = getGradeWeights(stage, level);
        int total = 0;
        for (int w : weights) total += w;
        int r = rand.nextInt(total);
        for (int i = 0; i < weights.length; i++) {
            r -= weights[i];
            if (r < 0) return Grade.values()[i];
        }
        return Grade.E; // fallback
    }

    // 随机种族
    private static final String[] RACE = {"骷髅兵", "哥布林", "蝙蝠", "小恶魔"};

    private static String randomMonsterName(Grade grade) {
        String race = RACE[rand.nextInt(RACE.length)];
        return grade.name() + "级" + race;
    }


}