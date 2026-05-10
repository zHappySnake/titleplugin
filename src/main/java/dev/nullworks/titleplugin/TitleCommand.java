package dev.nullworks.titleplugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TitleCommand implements CommandExecutor, TabCompleter {

    private final TitlePlugin plugin;
    private final TitleManager titleManager;

    private static final List<String> COLORS = List.of(
            "black", "dark_blue", "dark_green", "dark_aqua", "dark_red",
            "dark_purple", "gold", "gray", "dark_gray", "blue", "green",
            "aqua", "red", "light_purple", "yellow", "white"
    );

    public TitleCommand(TitlePlugin plugin, TitleManager titleManager) {
        this.plugin = plugin;
        this.titleManager = titleManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        String first = args[0];

        if (first.equalsIgnoreCase("clear") && args.length == 1) {
            if (!requirePlayer(sender)) return true;
            if (!requirePermission(sender, "title.use")) return true;

            Player self = (Player) sender;
            titleManager.clearTitle(self);
            self.sendMessage(Component.text("✔ Your title has been cleared.", NamedTextColor.GREEN));
            return true;
        }

        TextColor ownColor = titleManager.parseColor(first);
        if (ownColor != null) {
            if (!requirePlayer(sender)) return true;
            if (!requirePermission(sender, "title.use")) return true;

            Player self = (Player) sender;

            if (args.length < 2) {
                self.sendMessage(Component.text("Usage: /title <color> <title>", NamedTextColor.YELLOW));
                return true;
            }

            String title = joinFrom(args, 1);
            titleManager.setTitle(self, first, title);
            self.sendMessage(
                    Component.text("✔ Your title has been set to ", NamedTextColor.GREEN)
                            .append(Component.text("[" + title + "]", ownColor))
                            .append(Component.text(".", NamedTextColor.GREEN))
            );
            return true;
        }

        Player target = Bukkit.getPlayerExact(first);
        if (target != null) {
            if (!requirePermission(sender, "title.others")) return true;

            // /title <player> clear
            if (args.length == 2 && args[1].equalsIgnoreCase("clear")) {
                titleManager.clearTitle(target);
                sender.sendMessage(Component.text("✔ Cleared " + target.getName() + "'s title.", NamedTextColor.GREEN));
                target.sendMessage(Component.text("Your title was cleared by " + sender.getName() + ".", NamedTextColor.YELLOW));
                return true;
            }

            // /title <player> <color> <title…>
            if (args.length >= 3) {
                TextColor targetColor = titleManager.parseColor(args[1]);
                if (targetColor == null) {
                    sender.sendMessage(Component.text("✘ Unknown color: " + args[1] + ". See /title for the list.", NamedTextColor.RED));
                    return true;
                }

                String title = joinFrom(args, 2);
                titleManager.setTitle(target, args[1], title);

                sender.sendMessage(
                        Component.text("✔ Set " + target.getName() + "'s title to ", NamedTextColor.GREEN)
                                .append(Component.text("[" + title + "]", targetColor))
                                .append(Component.text(".", NamedTextColor.GREEN))
                );
                target.sendMessage(
                        Component.text("Your title was set to ", NamedTextColor.GREEN)
                                .append(Component.text("[" + title + "]", targetColor))
                                .append(Component.text(" by " + sender.getName() + ".", NamedTextColor.YELLOW))
                );
                return true;
            }

            // /title <player>  (no sub-arg)
            sender.sendMessage(Component.text("Usage: /title <player> <color|clear> [title]", NamedTextColor.YELLOW));
            return true;
        }

        sender.sendMessage(Component.text(
                "✘ \"" + first + "\" is not a valid color or online player name.", NamedTextColor.RED
        ));
        sendUsage(sender);
        return true;
    }


    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            // Offer: clear, all colors, and (if permitted) online player names
            List<String> options = new java.util.ArrayList<>();
            options.add("clear");
            options.addAll(COLORS);
            if (sender.hasPermission("title.others")) {
                Bukkit.getOnlinePlayers().stream()
                        .map(Player::getName)
                        .forEach(options::add);
            }
            return filterPrefix(options, args[0]);
        }

        if (args.length == 2) {
            Player target = Bukkit.getPlayerExact(args[0]);
            if (target != null && sender.hasPermission("title.others")) {
                // /title <player> → offer clear + colors
                List<String> options = new java.util.ArrayList<>();
                options.add("clear");
                options.addAll(COLORS);
                return filterPrefix(options, args[1]);
            }
            // /title <color> <title> → no suggestions for free-text title
        }

        // args.length == 3 → /title <player> <color> <title…> — no suggestions
        return List.of();
    }


    private boolean requirePlayer(CommandSender sender) {
        if (sender instanceof Player) return true;
        sender.sendMessage(Component.text("Only players can use this command.", NamedTextColor.RED));
        return false;
    }

    private boolean requirePermission(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) return true;
        sender.sendMessage(Component.text("✘ You don't have permission to do that.", NamedTextColor.RED));
        return false;
    }

    private String joinFrom(String[] args, int startIndex) {
        return String.join(" ", Arrays.copyOfRange(args, startIndex, args.length));
    }

    private List<String> filterPrefix(List<String> list, String prefix) {
        return list.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(Component.text("━━━ TitlePlugin ━━━", NamedTextColor.GOLD));
        sender.sendMessage(
                Component.text("/title <color> <title>", NamedTextColor.YELLOW)
                        .append(Component.text(" — set your title", NamedTextColor.GRAY)));
        sender.sendMessage(
                Component.text("/title clear", NamedTextColor.YELLOW)
                        .append(Component.text(" — clear your title", NamedTextColor.GRAY)));
        if (sender.hasPermission("title.others")) {
            sender.sendMessage(
                    Component.text("/title <player> <color> <title>", NamedTextColor.YELLOW)
                            .append(Component.text(" — set another player's title", NamedTextColor.GRAY)));
            sender.sendMessage(
                    Component.text("/title <player> clear", NamedTextColor.YELLOW)
                            .append(Component.text(" — clear another player's title", NamedTextColor.GRAY)));
        }
        sender.sendMessage(Component.text(
                "Colors: " + String.join(", ", COLORS) + ", #RRGGBB", NamedTextColor.GRAY));
    }
}
