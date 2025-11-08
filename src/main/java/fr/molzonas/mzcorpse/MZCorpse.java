package fr.molzonas.mzcorpse;

import fr.molzonas.mzcorpse.command.CorpseCommand;
import fr.molzonas.mzcorpse.listener.DeathListener;
import fr.molzonas.mzcorpse.manager.CorpseManager;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class MZCorpse extends JavaPlugin {
    private CorpseManager corpseManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        if (Bukkit.getPluginManager().getPlugin("Citizens") == null) {
            getSLF4JLogger().error("Citizens is required for MZCorpse to works. Disabling MZCorpse.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        initCommands();
        initListener();

        getSLF4JLogger().info("MZCorpse enabled.");
    }

    private void initCommands() {
        this.corpseManager = new CorpseManager(this);
        CorpseCommand command = new CorpseCommand(this, corpseManager);
        PluginCommand pluginCommand = getCommand("corpse");
        assert pluginCommand != null;
        pluginCommand.setExecutor(command);
        pluginCommand.setTabCompleter(command);
    }

    private void initListener() {
        if (getConfig().getBoolean("spawn-on-death", true)) {
            getServer().getPluginManager().registerEvents(new DeathListener(this, corpseManager), this);
        }
    }

    @Override
    public void onDisable() {
        if (corpseManager != null) corpseManager.despawnAll();
    }

    public CorpseManager getCorpseManager() {
        return this.corpseManager;
    }
}
