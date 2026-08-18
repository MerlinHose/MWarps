package de.merlinhose.mwarps.listener;

import de.merlinhose.mwarps.teleport.TeleportManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerQuitListener implements Listener {

    private final TeleportManager teleportManager;

    public PlayerQuitListener(TeleportManager teleportManager) {
        this.teleportManager = teleportManager;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        teleportManager.cancelTeleportSilently(
                event.getPlayer()
        );
    }
}