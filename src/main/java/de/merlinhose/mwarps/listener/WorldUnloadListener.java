package de.merlinhose.mwarps.listener;

import de.merlinhose.mwarps.teleport.TeleportManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.WorldUnloadEvent;

public class WorldUnloadListener implements Listener {

    private final TeleportManager teleportManager;

    public WorldUnloadListener(
            TeleportManager teleportManager
    ) {
        this.teleportManager = teleportManager;
    }

    @EventHandler(
            priority = EventPriority.MONITOR,
            ignoreCancelled = true
    )
    public void onWorldUnload(
            WorldUnloadEvent event
    ) {
        teleportManager.cancelTeleportsToWorld(
                event.getWorld()
        );
    }
}