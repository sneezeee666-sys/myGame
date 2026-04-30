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

    private Inventory inventory;
    private double tempAttackMultiplier = 1.0; // 临时攻击倍率
    private boolean tempDefense = false;       // 临时伤害减半
    private boolean tempSpecialAttack = false; // 临时特殊攻击能力




    public Inventory getInventory() { return inventory; }

    public void setTempAttackMultiplier(double mult) { this.tempAttackMultiplier = mult; }
    public double getTempAttackMultiplier() { return tempAttackMultiplier; }

    public void setTempDefense(boolean def) { this.tempDefense = def; }
    public boolean hasTempDefense() { return tempDefense; }

    public void enableTempSpecialAttack(boolean enable) { this.tempSpecialAttack = enable; }
    public boolean hasTempSpecialAttack() { return tempSpecialAttack; }

    // 回合结束后清除临时效果
    public void clearTempEffects() {
        tempAttackMultiplier = 1.0;
        tempDefense = false;
        tempSpecialAttack = false;
    }

    // 覆写 getAttack() 以应用临时倍率
    @Override
    public int getAttack() {
        double base = attack + bonusAttack;
        return (int)(base * tempAttackMultiplier);
    }

    // 在 takeDamage 时考虑临时防御
    @Override
    public int takeDamage(int damage) {
        int actualDamage = tempDefense ? damage / 2 : damage;
        return super.takeDamage(actualDamage); // 调用 Entity 的 takeDamage
    }


    // 带名字的构造函数（WorldBuilder 里用的）
    public Player(int x, int y, String name) {
        super(x, y, 20, 3, '@', name);
        this.level = 1;
        this.exp = 0;
        this.expToNext = 10;
        this.inventory = new Inventory();
    }

    // 无名字的构造函数（备用）
    public Player(int x, int y) {
        super(x, y, 20, 3, '@', "勇者");
        this.level = 1;
        this.exp = 0;
        this.expToNext = 10;
        this.inventory = new Inventory();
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
        // 原：hp = maxHp;   // 删除这一行
        // 新：恢复最大生命的 40%，不超上限
        hp = Math.min(hp + (int)(maxHp * 0.4), maxHp);
        attack += 2;
        expToNext = (int)(expToNext * 1.5);
        System.out.println("升级！当前等级 " + level + "，生命上限提升，攻击力提升！"
                + "（恢复 " + (int)(maxHp * 0.4) + " 点生命）");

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



//    代码结束

    // 新增方法，将旧背包的物品全部转移到当前玩家背包
    public void transferInventory(Inventory oldInv) {
        for (Item item : oldInv.getItems()) {
            this.inventory.addItem(item);
        }
    }

    public void setInventory(Inventory inv) {
        this.inventory = inv;
    }
}
