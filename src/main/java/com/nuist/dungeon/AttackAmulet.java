package com.nuist.dungeon;

public class AttackAmulet extends Item {
    public AttackAmulet() {
        super("攻击护符", "本回合下一次攻击伤害翻倍（仅限一回合）", true);
    }
    @Override
    public boolean use(Player player, Game context) {
        player.setTempAttackMultiplier(2.0); // 设置临时攻击倍率
        System.out.println(player.getName() + " 使用了攻击护符，本回合攻击伤害翻倍！");
        return true;
    }
}