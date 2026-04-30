package com.nuist.dungeon;

public class Boss extends Enemy {
    public enum Size { SMALL, MEDIUM, LARGE }
    public enum WeakPoint { FRONT, BACK, SIDE }  // 正面、背面、侧面

    private Size size;
    private WeakPoint weakPoint;   // 本场Boss的弱点

    public Boss(int x, int y, String name, int hp, int attack, int expReward, Size size) {
        super(x, y, name, hp, attack, '&', expReward);
        this.size = size;
        // 弱点由体型决定，不再随机
        switch (size) {
            case SMALL:  this.weakPoint = WeakPoint.FRONT; break;
            case MEDIUM: this.weakPoint = WeakPoint.SIDE;  break;
            case LARGE:  this.weakPoint = WeakPoint.BACK;  break;
        }
    }

    public Size getSize() { return size; }
    public WeakPoint getWeakPoint() { return weakPoint; }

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