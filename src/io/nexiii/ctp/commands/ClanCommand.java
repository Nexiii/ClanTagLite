package io.nexiii.ctp.commands;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import io.nexiii.ctp.TagManager;

public class ClanCommand implements CommandExecutor {

    private final TagManager tagManager;

    public ClanCommand(TagManager tagManager) {
        this.tagManager = tagManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ChatColor.RED + "Nur Spieler können das benutzen!");
            return true;
        }

        Player player = (Player) sender;

        if (args.length == 0) {
            player.sendMessage(ChatColor.GOLD + "══════ Clan-Tag Befehle ══════");
            player.sendMessage(ChatColor.AQUA + "/clan set <tag>" + ChatColor.WHITE + " - Setzt deinen Clan-Tag (max. 8 Zeichen sichtbar)");
            player.sendMessage(ChatColor.AQUA + "/clan color <farbe>" + ChatColor.WHITE + " - Ändert die Farbe deines Tags");
            player.sendMessage(ChatColor.AQUA + "/clan clear" + ChatColor.WHITE + " - Löscht deinen Clan-Tag");
            player.sendMessage(ChatColor.GOLD + "═══════ by Nexiii ═══════");
            return true;
        }

        switch (args[0].toLowerCase()) {
        	case "clear":
        		UUID id = player.getUniqueId();
        		tagManager.tags.remove(id);
        		tagManager.colors.remove(id);

        		tagManager.updateDisplay(player);

        		player.sendMessage(ChatColor.GREEN + "✅ Dein Clan-Tag wurde gelöscht!");
            return true;case "set":
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Verwendung: /clan set <tag>");
                    return true;
                }

                String rawTag = args[1];
                String visibleTag = rawTag.replaceAll("&[0-9a-fk-or]", "");
                if (visibleTag.length() > 8) {
                    player.sendMessage(ChatColor.RED + "Clan-Tag darf maximal 8 sichtbare Zeichen lang sein!");
                    return true;
                }

                String coloredTag = rawTag.replace('&', '§');

                tagManager.setTag(player, "[" + coloredTag + "]");
                player.sendMessage(ChatColor.GREEN + "✅ Dein Clan-Tag wurde gesetzt auf " +
                        ChatColor.YELLOW + "[" + coloredTag + "]");
                return true;

            case "color":
                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Verwendung: /clan color <farbe>");
                    player.sendMessage(ChatColor.GRAY + "Beispiele: red, blue, gold, green, aqua ...");
                    return true;
                }

                try {
                    ChatColor color = ChatColor.valueOf(args[1].toUpperCase());
                    tagManager.setColor(player, color);
                    player.sendMessage(ChatColor.GREEN + "✅ Deine Clan-Tag-Farbe wurde geändert zu " + color + color.name());
                } catch (IllegalArgumentException e) {
                    player.sendMessage(ChatColor.RED + "❌ Ungültige Farbe! Gültige Farben:");
                    StringBuilder valid = new StringBuilder();
                    for (ChatColor c : ChatColor.values()) {
                        if (c.isColor()) valid.append(c).append(c.name().toLowerCase()).append(" ");
                    }
                    player.sendMessage(valid.toString());
                }
                return true;
            case "resetdeaths":
                if (!player.isOp()) {
                    player.sendMessage(ChatColor.RED + "❌ Du musst OP sein, um Deaths zurückzusetzen!");
                    return true;
                }

                if (args.length < 2) {
                    player.sendMessage(ChatColor.RED + "Verwendung: /clan resetdeaths <Spieler>");
                    return true;
                }

                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) {
                    player.sendMessage(ChatColor.RED + "Spieler nicht gefunden oder offline!");
                    return true;
                }

                tagManager.deaths.put(target.getUniqueId(), 0);
                tagManager.dataConfig.set(target.getUniqueId().toString() + ".deaths", 0);
                tagManager.saveAsync();
                tagManager.updateDisplay(target);
                player.sendMessage(ChatColor.GREEN + "✅ Deathcounter von " + target.getName() + " wurde zurückgesetzt!");
                target.sendMessage(ChatColor.YELLOW + "Dein Deathcounter wurde von einem Admin zurückgesetzt!");
                return true;
            default:
                player.sendMessage(ChatColor.RED + "Unbekannter Befehl. Benutze /clan set, /clan color oder /clan clear");
                return true;
        }
    }
}