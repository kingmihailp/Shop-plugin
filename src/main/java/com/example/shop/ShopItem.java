package com.example.shop;

import java.util.List;

public class ShopItem {

    private final String material;
    private final int slot;
    private final String name;
    private final List<String> lore;
    private final String clickMessage;
    private final int amount;

    public ShopItem(String material, int slot, String name, List<String> lore,
                    String clickMessage, int amount) {
        this.material = material;
        this.slot = slot;
        this.name = name;
        this.lore = lore;
        this.clickMessage = clickMessage;
        this.amount = amount;
    }

    public String getMaterial() { return material; }
    public int getSlot() { return slot; }
    public String getName() { return name; }
    public List<String> getLore() { return lore; }
    public String getClickMessage() { return clickMessage; }
    public int getAmount() { return amount; }
}
