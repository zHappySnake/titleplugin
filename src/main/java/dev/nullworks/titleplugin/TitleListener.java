package dev.nullworks.titleplugin;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class TitleListener implements Listener {

    private final TitleManager titleManager;

    public TitleListener(TitleManager titleManager) {
        this.titleManager = titleManager;
    }

    /**
     * Format chat using the player's already-prefixed display name.
     * We wrap everything in Component.empty() so the title color doesn't
     * bleed into the colon separator or the message text.
     */
    @EventHandler(priority = EventPriority.LOW)
    public void onChat(AsyncChatEvent event) {
        event.renderer((source, sourceDisplayName, message, viewer) ->
                Component.empty()
                        .append(sourceDisplayName)               // [Title] PlayerName — or just PlayerName
                        .append(Component.text(": ", NamedTextColor.WHITE))
                        .append(message)
        );
    }

    /**
     * Apply the stored title as soon as the player joins so the tab list
     * is correct from the very first moment they appear.
     */
    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        titleManager.updatePlayerDisplay(event.getPlayer());
    }

    /**
     * Clean up the scoreboard team when the player disconnects so we don't
     * accumulate stale entries on the main scoreboard.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String teamName = "tp" + player.getUniqueId().toString().replace("-", "").substring(0, 14);
        org.bukkit.scoreboard.Team team =
                Bukkit.getScoreboardManager().getMainScoreboard().getTeam(teamName);
        if (team != null) team.unregister();
    }
}