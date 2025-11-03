package io.nexiii.ctp.listener;

import org.bukkit.event.Listener;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.entity.Player;

import io.nexiii.ctp.TagManager;

public class PlayerListener implements Listener {

    private final TagManager tagManager;

    public PlayerListener(TagManager tagManager) {
        this.tagManager = tagManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        tagManager.updateDisplay(player);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        tagManager.resetName(player);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();

        tagManager.addDeath(player);

        tagManager.updateDisplay(player);
        
        
    }
}