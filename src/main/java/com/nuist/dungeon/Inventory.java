package com.nuist.dungeon;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private List<Item> items;

    public Inventory() {
        items = new ArrayList<>();
        // 初始为空，由 Game 在 1-1 开局时赠送一次性物品
    }

    /** 仅在游戏最开始时（1-1 层）调用，放入初始消耗品 */
    public void addStarterItems() {
        items.add(new HealthPotion(15));
        items.add(new AttackAmulet());
        items.add(new DefenseAmulet());
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public List<Item> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** 使用指定索引的物品，返回是否成功 */
    public boolean useItem(int index, Player player, Game context) {
        if (index < 0 || index >= items.size()) {
            System.out.println("无效的物品序号。");
            return false;
        }
        Item item = items.get(index);
        boolean success = item.use(player, context);
        if (success && item.isConsumable()) {
            items.remove(index);
        }
        return success;
    }
}