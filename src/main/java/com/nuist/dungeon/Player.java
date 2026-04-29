package com.nuist.dungeon;


public class Player extends Entity {
    private int exp;
    private int level;
    private int expToNext;

    // 在 Player.java 中新增以下方法
    public void setName(String name) { this.name = name; }
    public void setLevel(int level) { this.level = level; }
    public void setExp(int exp) { this.exp = exp; }
    public void setExpToNext(int expToNext) { this.expToNext = expToNext; }
    public void setAttack(int attack) { this.attack = attack; }
    public void setMaxHp(int maxHp) { this.maxHp = maxHp; }
    public void setHp(int hp) { this.hp = hp; }

    public Player(int x, int y) {
        super(x, y, 20, 3, '@',"Player");
        this.level = 1;
        this.exp = 0;
        this.expToNext = 10;
    }

    public Player(int x, int y,String name) {
        super(x, y, 20, 3, '@',name);
        this.level = 1;
        this.exp = 0;
        this.expToNext = 10;
    }



    public int getLevel() { return level; }
    public int getExp() { return exp; }
    public int getExpToNext() { return expToNext; }

    public void gainExp(int amount) {
        exp += amount;
        System.out.println("获得 " + amount + " 经验值！");
        while (exp >= expToNext) {
            exp -= expToNext;
            levelUp();
        }
    }

    void levelUp() {
        level++;
        maxHp += 5;
        hp = maxHp;   // 升级满血
        attack += 2;
        expToNext = (int)(expToNext * 1.5);
        System.out.println("升级！当前等级 " + level + "，生命上限提升，攻击力提升！");
    }

    /** 返回状态描述字符串 */
    public String getStatus() {
        return name + " Lv." + level + " HP:" + hp + "/" + maxHp
                + " 攻击:" + attack + " 经验:" + exp + "/" + expToNext;
    }

//    卡牌系统添加过后的Player类添加代码
private int bonusAttack = 0;
    private int bonusMaxHp = 0;
    private boolean specialAttackEnabled = false;

    public void addBonusAttack(int val) { bonusAttack += val; }
    public void addBonusMaxHp(int val) {
        bonusMaxHp += val;
        maxHp += val;
    }
    public void heal(int amount) {
        hp = Math.min(hp + amount, maxHp);
    }
    public void enableSpecialAttack(boolean b) { specialAttackEnabled = b; }
    public boolean hasSpecialAttack() { return specialAttackEnabled; }

    // 覆盖 getAttack() 以包含加成
    @Override
    public int getAttack() {
        return attack + bonusAttack;
    }

//    代码结束
}
