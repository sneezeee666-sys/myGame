package com.nuist.dungeon;

public class DefenseAmulet extends Item {
    public DefenseAmulet() {
        super("防御护符", "本回合受到的伤害减半（仅限一回合）", true);
    }
    @Override
    public boolean use(Player player, Game context) {
        player.setTempDefense(true);
        System.out.println(player.getName() + " 使用了防御护符，本回合防御力提升！");
        return true;
    }
}
