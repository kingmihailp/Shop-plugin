package com.example.shop;

import org.bukkit.plugin.java.JavaPlugin;

public class ShopPlugin extends JavaPlugin {

    private ShopConfig shopConfig;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        shopConfig = new ShopConfig(this);

        ShopCommand command = new ShopCommand(this);
        getCommand("shop").setExecutor(command);
        getCommand("shop").setTabCompleter(command);

        getServer().getPluginManager().registerEvents(new ShopListener(this), this);

        getLogger().info("ShopPlugin enabled successfully.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ShopPlugin disabled.");
    }

    public ShopConfig getShopConfig() {
        return shopConfig;
    }
}
