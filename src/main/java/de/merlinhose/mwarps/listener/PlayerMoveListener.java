package de.merlinhose.mwarps.listener;

import de.merlinhose.mwarps.teleport.TeleportManager;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerMoveListener implements Listener {

    private final JavaPlugin plugin;
    private final TeleportManager teleportManager;

    public PlayerMoveListener(
            JavaPlugin plugin,
            TeleportManager teleportManager
    ) {
        this.plugin = plugin;
        this.teleportManager = teleportManager;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!plugin.getConfig().getBoolean(
                "teleport.cancel-on-move",
                true
        )) {
            return;
        }

        if (!teleportManager.hasPendingTeleport(event.getPlayer())) {
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();

        if (to == null) {
            return;
        }

        boolean moved = from.getX() != to.getX()
                || from.getY() != to.getY()
                || from.getZ() != to.getZ();

        if (!moved) {
            return;
        }

        teleportManager.cancelTeleport(
                event.getPlayer(),
                "Du hast dich bewegt."
        );
    }
}