package com.nuist.dungeon;


public class Card {
    public enum EffectType {
        ATTACK_BONUS, MAXHP_BONUS, HEAL, EXP_BONUS, SPECIAL_ATTACK
    }
    private String name;
    private String description;
    private EffectType type;
    private int value;

    public Card(String name, String description, EffectType type, int value) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.value = value;
    }

    public String getName() { return name; }
    public String getDesc() { return description; }
    public EffectType getType() { return type; }
    public int getValue() { return value; }

    /** 将效果应用到玩家 */
    public void applyTo(Player p) {
        switch (type) {
            case ATTACK_BONUS:
                p.addBonusAttack(value);
                break;
            case MAXHP_BONUS:
                p.addBonusMaxHp(value);
                p.heal(value); // 增加上限时等量恢复
                break;
            case HEAL:
                p.heal(value);
                break;
            case EXP_BONUS:
                p.gainExp(value);
                break;
            case SPECIAL_ATTACK:
                p.enableSpecialAttack(true); // 开启特殊攻击能力
                break;
        }
    }

    /** 随机生成一张卡牌 */
    public static Card randomCard() {
        EffectType[] types = EffectType.values();
        EffectType type = types[(int)(Math.random() * types.length)];
        String name, desc;
        int value;
        switch (type) {
            case ATTACK_BONUS:
                value = 1 + (int)(Math.random() * 3);
                name = "锋利的剑";
                desc = "永久攻击力 +" + value;
                break;
            case MAXHP_BONUS:
                value = 5 + (int)(Math.random() * 10);
                name = "生命护符";
                desc = "永久生命上限 +" + value;
                break;
            case HEAL:
                value = 10 + (int)(Math.random() * 20);
                name = "治疗药水";
                desc = "立即恢复 " + value + " 生命";
                break;
            case EXP_BONUS:
                value = 10 + (int)(Math.random() * 20);
                name = "智慧卷轴";
                desc = "获得 " + value + " 经验值";
                break;
            case SPECIAL_ATTACK:
                value = 1;
                name = "秘技·会心一击";
                desc = "解锁特殊攻击指令（对 Boss 可用）";
                break;
            default:
                value = 0;
                name = "空卡";
                desc = "无效果";
        }
        return new Card(name, desc, type, value);
    }
}