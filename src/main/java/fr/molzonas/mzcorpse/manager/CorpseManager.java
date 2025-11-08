package fr.molzonas.mzcorpse.manager;


import fr.molzonas.mzcorpse.MZCorpse;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.EntityPoseTrait;
import net.citizensnpcs.trait.SkinTrait;
import net.citizensnpcs.trait.SleepTrait;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CorpseManager {
    private static @Nullable CorpseManager apiInstance;
    private static final Vector VERTICAL_OFFSET = new Vector(0, 0.01, 0);

    private final JavaPlugin plugin;
    private final NPCRegistry registry;
    private final Map<Integer, Long> corpsesByIdExpiry = new ConcurrentHashMap<>();

    public CorpseManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.registry = CitizensAPI.getNPCRegistry();
        startExpiryTask();
    }

    public static @Nullable CorpseManager getAPI() throws IllegalStateException {
        if (apiInstance != null) return apiInstance;
        CorpseManager svc = Bukkit.getServicesManager().load(CorpseManager.class);
        if (svc != null) { apiInstance = svc; return svc; }
        MZCorpse plugin = JavaPlugin.getPlugin(MZCorpse.class);
        apiInstance = plugin.getCorpseManager();
        return apiInstance;
    }

    public static @NotNull CorpseManager api() {
        CorpseManager api = getAPI();
        if (api == null) throw new IllegalStateException("Unavailable MZCorpse API: is the plugin loaded?");
        return api;
    }

    public NPC spawnCorpse(Location base, String skinSpec, long ttlSeconds, PoseMode poseMode, boolean hideNameplate) {
        Location loc = base.clone();

        loc.add(VERTICAL_OFFSET);

        NPC npc = registry.createNPC(EntityType.PLAYER, "");
        npc.setAlwaysUseNameHologram(false);
        npc.setProtected(true);

        if (hideNameplate) {
            try {
                npc.data().setPersistent(NPC.Metadata.NAMEPLATE_VISIBLE, false);
            } catch (Exception ignored) {
                // Not a problem: shown nameplate will appear as nothing
            }
        }
        applySkin(npc, skinSpec);
        npc.spawn(loc);

        if (poseMode == PoseMode.SLEEPING) {
            SleepTrait sleep = npc.getOrAddTrait(SleepTrait.class);
            sleep.setSleeping(loc);
        } else {
            EntityPoseTrait pose = npc.getOrAddTrait(EntityPoseTrait.class);
            pose.setPose(EntityPoseTrait.EntityPose.SWIMMING);
        }
        Entity entity = npc.getEntity();
        if (entity != null) {
            entity.setVelocity(new Vector());
            try {
                entity.setGravity(false);
            } catch (Exception ignored) {
                // Not a problem: NPC still works smoothly at this point
            }
        }
        if (ttlSeconds > 0) {
            corpsesByIdExpiry.put(npc.getId(), Instant.now().plusSeconds(ttlSeconds).toEpochMilli());
        }
        return npc;
    }

    public int clearInRadius(World world, Location center, double radius) {
        int removed = 0;
        for (Entity e : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!e.hasMetadata("NPC")) continue;
            NPC npc = CitizensAPI.getNPCRegistry().getNPC(e);
            if (npc != null && corpsesByIdExpiry.containsKey(npc.getId())) {
                npc.despawn();
                npc.destroy();
                corpsesByIdExpiry.remove(npc.getId());
                removed++;
            }
        }
        return removed;
    }

    public int despawnAll() {
        int removed = 0;
        for (Integer id : new ArrayList<>(corpsesByIdExpiry.keySet())) {
            NPC npc = registry.getById(id);
            if (npc != null) {
                npc.despawn();
                npc.destroy();
                removed++;
            }
            corpsesByIdExpiry.remove(id);
        }
        return removed;
    }

    private void startExpiryTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                long now = System.currentTimeMillis();
                corpsesByIdExpiry.entrySet().removeIf(entry -> {
                    if (entry.getValue() <= now) {
                        NPC npc = registry.getById(entry.getKey());
                        if (npc != null) {
                            npc.despawn();
                            npc.destroy();
                        }
                        return true;
                    }
                    return false;
                });
            }
        }.runTaskTimer(plugin, 20L, 20L);
    }

    private void applySkin(NPC npc, String skinSpec) {
        SkinTrait skin = npc.getOrAddTrait(SkinTrait.class);
        if (skinSpec == null || skinSpec.isBlank()) return;
        if (skinSpec.startsWith("persistent:")) {
            String[] parts = skinSpec.split(":", 4);
            if (parts.length == 4) {
                String key = parts[1];
                String signature = parts[2];
                String texture = parts[3];
                skin.setSkinPersistent(key, signature, texture);
                return;
            }
        }
        skin.setSkinName(skinSpec, true);
    }
    public PoseMode resolveDefaultPose(FileConfiguration cfg) {
        try {
            return PoseMode.valueOf(cfg.getString("default-pose", "SLEEPING").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            return PoseMode.SLEEPING;
        }
    }
    public enum PoseMode {SLEEPING, SWIMMING}
}