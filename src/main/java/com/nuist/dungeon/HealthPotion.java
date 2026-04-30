package com.nuist.dungeon;

public class HealthPotion extends Item {
    private int healAmount;
    public HealthPotion(int healAmount) {
        super("生命药水", "恢复 " + healAmount + " 点生命值", true);
        this.healAmount = healAmount;
    }
    @Override
    public boolean use(Player player, Game context) {
        if (player.getHp() >= player.getMaxHp()) {
            System.out.println("生命值已满，无需使用。");
            return false;
        }
        player.heal(healAmount);
        System.out.println(player.getName() + " 使用了生命药水，恢复了 " + healAmount + " 点生命值！");
        return true;
    }
}