package io.nexiii.ctp;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.Statistic;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Team;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TagManager {

    private final JavaPlugin plugin;
    private final File dataFile;
    public final FileConfiguration dataConfig;

    public final Map<UUID, String> tags = new HashMap<>();
    public final Map<UUID, ChatColor> colors = new HashMap<>();
    public final Map<UUID, Integer> deaths = new HashMap<>();

    public TagManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
        if (!plugin.getDataFolder().exists()) plugin.getDataFolder().mkdirs();
        if (!dataFile.exists()) {
            try { dataFile.createNewFile(); } 
            catch (IOException e) { e.printStackTrace(); }
        }
        this.dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        loadTags();
    }

    /* ---------- Public API ---------- */

    public void setTag(Player player, String tag) {
        UUID id = player.getUniqueId();
        tags.put(id, tag);
        dataConfig.set(id + ".tag", tag);
        updateDisplay(player);
        saveAsync();
    }

    public void setColor(Player player, ChatColor color) {
        UUID id = player.getUniqueId();
        colors.put(id, color);
        dataConfig.set(id + ".color", color.name());
        updateDisplay(player);
        saveAsync();
    }

    public void addDeath(Player player) {
        UUID id = player.getUniqueId();
        int deathCount = deaths.getOrDefault(id, 0) + 1;
        deaths.put(id, deathCount);
        dataConfig.set(id + ".deaths", deathCount);
        updateDisplay(player);
        saveAsync();
    }

    public int getDeaths(Player player) {
        return deaths.getOrDefault(player.getUniqueId(), 0);
    }

    public String getTag(Player player) {
        return tags.getOrDefault(player.getUniqueId(), "");
    }

    public ChatColor getColor(Player player) {
        return colors.getOrDefault(player.getUniqueId(), ChatColor.WHITE);
    }

    public void removeTag(Player player) {
        UUID id = player.getUniqueId();
        tags.remove(id);
        colors.remove(id);
        dataConfig.set(id + ".tag", null);
        dataConfig.set(id + ".color", null);
        resetName(player);
        saveAsync();
    }

    public void saveSync() {
        try { dataConfig.save(dataFile); } 
        catch (IOException e) { e.printStackTrace(); }
    }

    public void saveAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::saveSync);
    }

    /* ---------- Load / initialize ---------- */

    private void loadTags() {
        for (String key : dataConfig.getKeys(false)) {
            try {
                UUID id = UUID.fromString(key);
                String tag = dataConfig.getString(key + ".tag", "");
                String colorName = dataConfig.getString(key + ".color", "WHITE");
                int deathCount = dataConfig.getInt(key + ".deaths", -1);

                ChatColor color;
                try { color = ChatColor.valueOf(colorName); } catch (Exception ex) { color = ChatColor.WHITE; }

                if (!tag.isEmpty()) tags.put(id, tag);
                colors.put(id, color);

                if (deathCount == -1) {
                    OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(id);
                    deathCount = offlinePlayer.getStatistic(Statistic.DEATHS);
                }
                deaths.put(id, deathCount);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    /* ---------- Display helpers ---------- */

    public void updateDisplay(Player player) {
        UUID id = player.getUniqueId();
        String tag = tags.getOrDefault(id, "");
        ChatColor color = colors.getOrDefault(id, ChatColor.WHITE);
        int deathCount = deaths.getOrDefault(id, 0);

        String displayName = tag.isEmpty() ? player.getName() : color + tag + ChatColor.RESET + " " + player.getName();
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(plugin, () -> player.setDisplayName(displayName));
        } else {
            player.setDisplayName(displayName);
        }

        String tabName = (tag.isEmpty() ? "" : color + tag + ChatColor.RESET + " ") + player.getName() + " ☠" + deathCount;
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(plugin, () -> player.setPlayerListName(tabName));
        } else {
            player.setPlayerListName(tabName);
        }

        String teamName = "clan_" + id.toString().substring(0, 16);
        Team team = Bukkit.getScoreboardManager().getMainScoreboard().getTeam(teamName);
        if (team == null) team = Bukkit.getScoreboardManager().getMainScoreboard().registerNewTeam(teamName);

        team.setPrefix(tag.isEmpty() ? "" : color + tag + ChatColor.RESET + " ");
        if (!team.hasEntry(player.getName())) team.addEntry(player.getName());
    }

    public void resetName(Player player) {
        if (!Bukkit.isPrimaryThread()) {
            Bukkit.getScheduler().runTask(plugin, () -> {
                player.setDisplayName(player.getName());
                player.setPlayerListName(player.getName());
                unregisterTeam(player);
            });
        } else {
            player.setDisplayName(player.getName());
            player.setPlayerListName(player.getName());
            unregisterTeam(player);
        }
    }

    private void unregisterTeam(Player player) {
        Team team = Bukkit.getScoreboardManager().getMainScoreboard().getTeam("clan_" + player.getUniqueId().toString().substring(0, 16));
        if (team != null) {
            if (team.hasEntry(player.getName())) team.removeEntry(player.getName());
            try { team.unregister(); } catch (IllegalStateException ignored) {}
        }
    }
}
