package com.nuist.dungeon;


public class Enemy extends Entity {
    private int expReward;  // 击败后给予的经验

    public Enemy(int x, int y, String name, int hp, int attack, char symbol, int expReward) {
        super(x, y, hp, attack, symbol, name);
        this.expReward = expReward;
    }

    public int getExpReward() { return expReward; }
}