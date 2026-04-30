package com.nuist.dungeon;


public class Boss extends Enemy {
    public enum Size { SMALL, MEDIUM, LARGE }
    private Size size;
    private String bossSymbol = "👾";
    public Boss(int x, int y, String name, int hp, int attack, int expReward,Size  size) {
        super(x, y, name, hp, attack,'&',expReward);
        this.size = size;
    }

    public Size getSize() { return size; }

    /** Boss 可能使用特殊攻击，返回本次伤害倍数 */
    public double getAttackMultiplier() {
        double r = Math.random();
        if (r < 0.3) {
            System.out.println(name + " 蓄力猛击！");
            return 2.0;
        } else if (r < 0.5) {
            System.out.println(name + " 快速连击！");
            return 1.5;
        }
        return 1.0;
    }
}