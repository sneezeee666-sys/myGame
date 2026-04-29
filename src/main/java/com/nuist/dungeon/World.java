package com.nuist.dungeon;


import java.util.ArrayList;
import java.util.List;

public class World {
    private int width;
    private int height;
    private char[][] tiles;         // '#' 墙, '.' 地板
    private List<Enemy> enemies;
    private Player player;

    public World(int width, int height) {
        this.width = width;
        this.height = height;
        tiles = new char[height][width];
        enemies = new ArrayList<>();
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public char[][] getTiles() { return tiles; }
    public Player getPlayer() { return player; }
    public void setPlayer(Player player) { this.player = player; }
    public List<Enemy> getEnemies() { return enemies; }
    public void addEnemy(Enemy e) { enemies.add(e); }

    /** 判断该坐标是否可以通行（是地板且没有其他实体） */
    public boolean isWalkable(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) {
            return false;
        }
        if (tiles[y][x] != '.') {
            return false;
        }
        // 检查是否有敌人在这里
        for (Enemy e : enemies) {
            if (e.isAlive() && e.getX() == x && e.getY() == y) {
                return false; // 有敌人时不能走进去，必须战斗
            }
        }
        return true;
    }

    /** 获取指定位置的活着的敌人（用于触发战斗），没有则返回 null */
    public Enemy getEnemyAt(int x, int y) {
        for (Enemy e : enemies) {
            if (e.isAlive() && e.getX() == x && e.getY() == y) {
                return e;
            }
        }
        return null;
    }
}