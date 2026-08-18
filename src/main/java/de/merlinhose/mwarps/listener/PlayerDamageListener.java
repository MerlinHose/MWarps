package de.merlinhose.mwarps.listener;

import de.merlinhose.mwarps.teleport.TeleportManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerDamageListener implements Listener {

    private final JavaPlugin plugin;
    private final TeleportManager teleportManager;

    public PlayerDamageListener(
            JavaPlugin plugin,
            TeleportManager teleportManager
    ) {
        this.plugin = plugin;
        this.teleportManager = teleportManager;
    }

    @EventHandler(
            priority = EventPriority.MONITOR,
            ignoreCancelled = true
    )
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        if (!plugin.getConfig().getBoolean(
                "teleport.cancel-on-damage",
                true
        )) {
            return;
        }

        if (!teleportManager.hasPendingTeleport(player)) {
            return;
        }

        teleportManager.cancelTeleport(
                player,
                "Du hast Schaden erhalten."
        );
    }
}