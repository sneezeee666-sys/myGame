package com.nuist.dungeon;

public abstract class Item {
    protected String name;
    protected String description;
    protected boolean consumable; // 是否一次性消耗品

    public Item(String name, String description, boolean consumable) {
        this.name = name;
        this.description = description;
        this.consumable = consumable;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isConsumable() { return consumable; }

    /** 使用物品，返回是否使用成功 */
    public abstract boolean use(Player player, Game context);
}
