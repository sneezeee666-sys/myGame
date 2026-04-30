package com.nuist.dungeon;

import java.util.ArrayList;
import java.util.List;

public class World {
    private int width;
    private int height;
    private char[][] tiles;         // '█' 墙, '.' 地板
    private List<Enemy> enemies;
    private Player player;
    private List<int[]> chests;     // 宝箱坐标 [x, y]

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        tiles = new char[height][width];
        enemies = new ArrayList<>();
        chests = new ArrayList<>();
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public char[][] getTiles() { return tiles; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public List<Enemy> getEnemies() { return enemies; }
    public void addEnemy(Enemy e) { enemies.add(e); }

    // ========= 宝箱管理 =========
    public void addChest(int x, int y) {
        chests.add(new int[]{x, y});
    }

    public boolean hasChestAt(int x, int y) {
        for (int[] chest : chests) {
            if (chest[0] == x && chest[1] == y) return true;
        }
        return false;
    }

    public void removeChestAt(int x, int y) {
        chests.removeIf(chest -> chest[0] == x && chest[1] == y);
    }

    /** 判断坐标是否可以通行（是地板且没有活着的敌人） */
    public boolean isWalkable(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return false;
        if (tiles[y][x] != '.') return false;
        for (Enemy e : enemies) {
            if (e.isAlive() && e.getX() == x && e.getY() == y) return false;
        }
        return true;
    }

    /** 获取指定位置的活着的敌人，没有则返回 null */
    public Enemy getEnemyAt(int x, int y) {
        for (Enemy e : enemies) {
            if (e.isAlive() && e.getX() == x && e.getY() == y) return e;
        }
        return null;
    }
}