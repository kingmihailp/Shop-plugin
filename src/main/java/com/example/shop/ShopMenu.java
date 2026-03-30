package com.example.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class ShopMenu {

    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacyAmpersand();

    private final ShopPlugin plugin;

    public ShopMenu(ShopPlugin plugin) {
        this.plugin = plugin;
    }

    public void open(Player player) {
        ShopConfig cfg = plugin.getShopConfig();

        int size = cfg.getRows() * 9;
        Component title = LEGACY.deserialize(cfg.getTitle());
        Inventory inv = Bukkit.createInventory(null, size, title);

        // Place filler items in all slots first
        if (cfg.isFillerEnabled()) {
            Material fillerMat = parseMaterial(cfg.getFillerMaterial(), Material.GRAY_STAINED_GLASS_PANE);
            if (fillerMat != Material.AIR) {
                ItemStack filler = buildItem(fillerMat, cfg.getFillerName(), null, 1);
                for (int i = 0; i < size; i++) {
                    inv.setItem(i, filler);
                }
            }
        }

        // Place shop items
        for (ShopItem shopItem : cfg.getItems()) {
            int slot = shopItem.getSlot();
            if (slot < 0 || slot >= size) continue;

            Material mat = parseMaterial(shopItem.getMaterial(), Material.STONE);
            ItemStack stack = buildItem(mat, shopItem.getName(), shopItem.getLore(), shopItem.getAmount());
            inv.setItem(slot, stack);
        }

        player.openInventory(inv);

        if (!cfg.getOpenMessage().isEmpty()) {
            player.sendMessage(LEGACY.deserialize(cfg.getOpenMessage()));
        }
    }

    private ItemStack buildItem(Material material, String name, List<String> lore, int amount) {
        ItemStack stack = new ItemStack(material, amount);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack;

        meta.displayName(LEGACY.deserialize(name));

        if (lore != null && !lore.isEmpty()) {
            List<Component> loreComponents = new ArrayList<>();
            for (String line : lore) {
                loreComponents.add(LEGACY.deserialize(line));
            }
            meta.lore(loreComponents);
        }

        stack.setItemMeta(meta);
        return stack;
    }

    private Material parseMaterial(String name, Material fallback) {
        try {
            return Material.valueOf(name.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Unknown material '" + name + "', using " + fallback.name());
            return fallback;
        }
    }
}
