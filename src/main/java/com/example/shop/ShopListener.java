package com.example.shop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ShopListener implements Listener {

    private static final LegacyComponentSerializer LEGACY =
            LegacyComponentSerializer.legacyAmpersand();

    private final ShopPlugin plugin;

    public ShopListener(ShopPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        // Check if this inventory has a title that matches our shop
        Component inventoryTitle = event.getView().title();
        String rawTitle = PlainTextComponentSerializer.plainText().serialize(inventoryTitle);
        String expectedTitle = PlainTextComponentSerializer.plainText().serialize(
                LEGACY.deserialize(plugin.getShopConfig().getTitle())
        );

        if (!rawTitle.equals(expectedTitle)) return;

        // Always cancel clicks inside the shop inventory
        event.setCancelled(true);

        int clickedSlot = event.getRawSlot();
        int inventorySize = event.getView().getTopInventory().getSize();

        // Only react to clicks in the top (shop) inventory
        if (clickedSlot < 0 || clickedSlot >= inventorySize) return;

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;

        // Find the matching shop item by slot and send its click message
        for (ShopItem shopItem : plugin.getShopConfig().getItems()) {
            if (shopItem.getSlot() == clickedSlot) {
                String msg = shopItem.getClickMessage();
                if (msg != null && !msg.isEmpty()) {
                    player.sendMessage(LEGACY.deserialize(msg));
                }
                return;
            }
        }

        // Clicked a filler or unnamed slot — do nothing (click already cancelled)
    }
}
