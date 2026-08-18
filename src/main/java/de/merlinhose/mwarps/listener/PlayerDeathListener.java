package de.merlinhose.mwarps.listener;

import de.merlinhose.mwarps.teleport.TeleportManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeathListener implements Listener {

    private final TeleportManager teleportManager;

    public PlayerDeathListener(
            TeleportManager teleportManager
    ) {
        this.teleportManager = teleportManager;
    }

    @EventHandler
    public void onPlayerDeath(
            PlayerDeathEvent event
    ) {
        teleportManager.cancelTeleport(
                event.getEntity(),
                "Du bist gestorben."
        );
    }
}