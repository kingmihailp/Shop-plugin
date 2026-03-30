package com.example.shop;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.ArrayList;
import java.util.List;

public class ShopConfig {

    private final ShopPlugin plugin;

    private String title;
    private int rows;
    private String openMessage;
    private List<ShopItem> items;

    private boolean fillerEnabled;
    private String fillerMaterial;
    private String fillerName;

    public ShopConfig(ShopPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        plugin.reloadConfig();
        FileConfiguration cfg = plugin.getConfig();

        title = cfg.getString("shop.title", "&6&lServer Shop");
        rows = Math.max(1, Math.min(6, cfg.getInt("shop.rows", 3)));
        openMessage = cfg.getString("shop.open-message", "");

        items = new ArrayList<>();
        List<?> rawItems = cfg.getList("shop.items");
        if (rawItems != null) {
            for (Object obj : rawItems) {
                if (obj instanceof ConfigurationSection section) {
                    parseItem(section);
                }
            }
        }

        // config.yml stores items as a list of maps — handle both representations
        if (items.isEmpty()) {
            ConfigurationSection itemsSection = cfg.getConfigurationSection("shop.items");
            if (itemsSection != null) {
                for (String key : itemsSection.getKeys(false)) {
                    ConfigurationSection section = itemsSection.getConfigurationSection(key);
                    if (section != null) parseItem(section);
                }
            }
        }

        ConfigurationSection filler = cfg.getConfigurationSection("shop.filler");
        if (filler != null) {
            fillerEnabled = filler.getBoolean("enabled", true);
            fillerMaterial = filler.getString("material", "GRAY_STAINED_GLASS_PANE");
            fillerName = filler.getString("name", " ");
        } else {
            fillerEnabled = false;
            fillerMaterial = "GRAY_STAINED_GLASS_PANE";
            fillerName = " ";
        }
    }

    private void parseItem(ConfigurationSection section) {
        String material = section.getString("material", "STONE");
        int slot = section.getInt("slot", 0);
        String name = section.getString("name", "&fItem");
        List<String> lore = section.getStringList("lore");
        String clickMessage = section.getString("click-message", "");
        int amount = Math.max(1, Math.min(64, section.getInt("amount", 1)));
        items.add(new ShopItem(material, slot, name, lore, clickMessage, amount));
    }

    public String getTitle() { return title; }
    public int getRows() { return rows; }
    public String getOpenMessage() { return openMessage; }
    public List<ShopItem> getItems() { return items; }
    public boolean isFillerEnabled() { return fillerEnabled; }
    public String getFillerMaterial() { return fillerMaterial; }
    public String getFillerName() { return fillerName; }
}
