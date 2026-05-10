package dev.nullworks.titleplugin;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class TitlePlugin extends JavaPlugin {

    private TitleManager titleManager;

    @Override
    public void onEnable() {
        titleManager = new TitleManager(this);

        TitleCommand titleCommand = new TitleCommand(this, titleManager);
        getCommand("title").setExecutor(titleCommand);
        getCommand("title").setTabCompleter(titleCommand);

        getServer().getPluginManager().registerEvents(new TitleListener(titleManager), this);

        // Refresh displays for all online players (handles /reload gracefully)
        for (Player player : getServer().getOnlinePlayers()) {
            titleManager.updatePlayerDisplay(player);
        }

        getLogger().info("TitlePlugin enabled!");
    }

    @Override
    public void onDisable() {
        if (titleManager != null) {
            titleManager.saveData();
        }
        getLogger().info("TitlePlugin disabled!");
    }

    public TitleManager getTitleManager() {
        return titleManager;
    }
}
