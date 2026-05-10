package dev.nullworks.titleplugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TitleManager {

    private final TitlePlugin plugin;
    private final File dataFile;
    private final Map<UUID, TitleData> titles = new HashMap<>();

    public TitleManager(TitlePlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "titles.yml");
        loadData();
    }

    public void setTitle(Player player, String colorStr, String title) {
        titles.put(player.getUniqueId(), new TitleData(title, colorStr.toLowerCase()));
        updatePlayerDisplay(player);
        saveData();
    }

    public void clearTitle(Player player) {
        titles.remove(player.getUniqueId());
        updatePlayerDisplay(player);
        saveData();
    }

    public boolean hasTitle(UUID uuid) {
        return titles.containsKey(uuid);
    }

    /**
     * Returns the coloured [Title] prefix component, or null if the player has no title.
     */
    public Component getPrefix(Player player) {
        TitleData data = titles.get(player.getUniqueId());
        if (data == null) return null;
        TextColor color = parseColor(data.colorStr());
        if (color == null) return null;
        return Component.text("[" + data.title() + "]", color);
    }

    /**
     * Updates a player's display name, tab-list name, and nametag (via scoreboard
     * team prefix) to include their title. Uses Component.empty() as the root so
     * child components don't inherit the title color.
     */
    public void updatePlayerDisplay(Player player) {
        Component prefix = getPrefix(player);
        // Explicitly white so it is never tinted by a sibling/parent color.
        Component rawName = Component.text(player.getName(), NamedTextColor.WHITE);

        if (prefix != null) {
            Component full = Component.empty()
                    .append(prefix)
                    .append(Component.text(" ", NamedTextColor.WHITE))
                    .append(rawName);
            player.displayName(full);
            player.playerListName(full);
        } else {
            player.displayName(rawName);
            player.playerListName(rawName);
        }

        updateScoreboardTeam(player);
    }

    /**
     * Sets or clears the scoreboard team prefix for the player's nametag above
     * their head. Works through Geyser for Bedrock clients.
     * Note: hex colors fall back to white on Bedrock — use named colors for
     * cross-platform consistency.
     */
    private void updateScoreboardTeam(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        // Team name: "tp" + first 14 chars of UUID (no dashes) = 16 chars max (safe for all MC versions)
        String teamName = "tp" + player.getUniqueId().toString().replace("-", "").substring(0, 14);

        // Remove player from any existing plugin-managed team first
        Team existing = scoreboard.getTeam(teamName);
        if (existing != null) {
            existing.unregister();
        }

        TitleData data = titles.get(player.getUniqueId());
        if (data == null) return;

        TextColor color = parseColor(data.colorStr());
        if (color == null) return;

        Team team = scoreboard.registerNewTeam(teamName);
        // Trailing space keeps the nametag readable: [Title] PlayerName
        team.prefix(Component.text("[" + data.title() + "] ", color));
        team.addEntry(player.getName());
    }

    /**
     * Parses a color string. Accepts:
     *  - Minecraft named colors (red, gold, dark_blue, …)
     *  - CSS-style hex codes (#FF0000, #f00)
     *
     * Returns null if the string is not a recognised color.
     */
    public TextColor parseColor(String colorStr) {
        if (colorStr == null || colorStr.isBlank()) return null;

        // Named color via Adventure's registry
        NamedTextColor named = NamedTextColor.NAMES.value(colorStr.toLowerCase());
        if (named != null) return named;

        // Hex color (#RRGGBB)
        if (colorStr.startsWith("#")) {
            try {
                return TextColor.fromHexString(colorStr);
            } catch (Exception ignored) {
                return null;
            }
        }

        return null;
    }

    public void loadData() {
        if (!dataFile.exists()) return;

        FileConfiguration config = YamlConfiguration.loadConfiguration(dataFile);
        if (!config.isConfigurationSection("titles")) return;

        //noinspection DataFlowIssue
        for (String uuidStr : config.getConfigurationSection("titles").getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(uuidStr);
                String title = config.getString("titles." + uuidStr + ".title");
                String color = config.getString("titles." + uuidStr + ".color");
                if (title != null && color != null) {
                    titles.put(uuid, new TitleData(title, color));
                }
            } catch (IllegalArgumentException ignored) {
                plugin.getLogger().warning("Skipping invalid UUID in titles.yml: " + uuidStr);
            }
        }

        plugin.getLogger().info("Loaded " + titles.size() + " title(s).");
    }

    public void saveData() {
        FileConfiguration config = new YamlConfiguration();
        for (Map.Entry<UUID, TitleData> entry : titles.entrySet()) {
            String path = "titles." + entry.getKey();
            config.set(path + ".title", entry.getValue().title());
            config.set(path + ".color", entry.getValue().colorStr());
        }
        try {
            config.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save titles.yml: " + e.getMessage());
        }
    }

    public record TitleData(String title, String colorStr) {}
}