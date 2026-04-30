package com.nuist.dungeon;

public class SpecialAttackScroll extends Item {
    public SpecialAttackScroll() {
        super("会心一击卷轴", "获得一次特殊攻击能力（可叠加普通特殊攻击）", true);
    }
    @Override
    public boolean use(Player player, Game context) {
        player.enableTempSpecialAttack(true);
        System.out.println(player.getName() + " 使用了会心一击卷轴，下一次攻击可以使用特殊攻击！");
        return true;
    }
}