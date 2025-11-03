package io.nexiii.ctp;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import io.nexiii.ctp.commands.ClanCommand;
import io.nexiii.ctp.listener.PlayerListener;

public class ClanTagPlugin extends JavaPlugin{

	private static ClanTagPlugin instance;
    private TagManager tagManager;

    @Override
    public void onEnable() {
        tagManager = new TagManager(this);

        Bukkit.getPluginManager().registerEvents(new PlayerListener(tagManager), this);

        this.getCommand("clan").setExecutor(new ClanCommand(tagManager));

        getLogger().info("ClanTag + DeathCounter Plugin aktiviert!");
    }

    @Override
    public void onDisable() {
        tagManager.saveSync();
        getLogger().info("ClanTag + DeathCounter Plugin deaktiviert!");
    }

    public static ClanTagPlugin getInstance() {
        return instance;
    }
	
}
