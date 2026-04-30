package com.nuist.dungeon;

public abstract class Entity {
    protected int x, y;        // 在地图上的位置
    protected int maxHp;
    protected int hp;
    protected int attack;
    protected char symbol;     // 在地图上显示的字符
    protected String name;

    public Entity(int x, int y, int maxHp, int attack, char symbol, String name) {
        this.x = x;
        this.y = y;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.attack = attack;
        this.symbol = symbol;
        this.name = name;
    }

    public Entity() {

    }

    public int getX() { return x; }
    public int getY() { return y; }
    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttack() { return attack; }
    public char getSymbol() { return symbol; }
    public String getName() { return name; }
    public boolean isAlive() { return hp > 0; }

    /** 受到伤害，返回实际受到的伤害值 */
    public int takeDamage(int damage) {
        int actual = Math.min(damage, hp);
        hp -= actual;
        return actual;
    }

    /** 攻击另一个实体 */
    public void attack(Entity target) {
        int dmg = attack + (int)(Math.random() * 3) - 1; // 随机浮动 -1~+1
        if (dmg < 1) dmg = 1;
        System.out.println(this.name + " 攻击 " + target.getName() + "，造成 " + dmg + " 点伤害！");
        target.takeDamage(dmg);
    }
}
