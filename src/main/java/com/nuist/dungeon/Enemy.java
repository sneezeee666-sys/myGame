/*
package com.nuist.dungeon;


public class Enemy extends Entity {
    private int expReward;  // 击败后给予的经验

    public Enemy(int x, int y, String name, int hp, int attack, char symbol, int expReward) {
        super(x, y, hp, attack, symbol, name);
        this.expReward = expReward;
    }

    public int getExpReward() { return expReward; }
}*/


package com.nuist.dungeon;

public class Enemy extends Entity {
    private int expReward;  // 击败后给予的经验
    private Grade grade;    // 怪物等级（用于掉落概率计算）

    // 原构造函数（保留，兼容未指定等级的敌人）
    public Enemy(int x, int y, String name, int hp, int attack, char symbol, int expReward) {
        super(x, y, hp, attack, symbol, name);
        this.expReward = expReward;
        this.grade = null;
    }

    // 新构造函数（带等级）
    public Enemy(int x, int y, String name, int hp, int attack, char symbol, int expReward, Grade grade) {
        super(x, y, hp, attack, symbol, name);
        this.expReward = expReward;
        this.grade = grade;
    }

    public int getExpReward() { return expReward; }
    public Grade getGrade() { return grade; }
}