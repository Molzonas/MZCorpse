package fr.molzonas.mzcorpse.listener;

import fr.molzonas.mzcorpse.MZCorpse;
import fr.molzonas.mzcorpse.manager.CorpseManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DeathListener implements Listener {
    private final MZCorpse plugin;
    private final CorpseManager corpses;

    public DeathListener(MZCorpse plugin, CorpseManager corpses) {
        this.plugin = plugin;
        this.corpses = corpses;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        if (!plugin.getConfig().getBoolean("spawn-on-death", true)) return;
        if (!e.getPlayer().hasPermission("mzcorpse.ondeath")) return;
        var p = e.getEntity();
        long ttl = plugin.getConfig().getLong("corpse-ttl-seconds", 300);
        boolean hide = plugin.getConfig().getBoolean("hide-nameplate", true);
        var pose = corpses.resolveDefaultPose(plugin.getConfig());
        corpses.spawnCorpse(p.getLocation(), p.getName(), ttl, pose, hide);
    }
}