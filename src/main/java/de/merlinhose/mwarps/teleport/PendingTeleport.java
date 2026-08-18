package de.merlinhose.mwarps.teleport;

import org.bukkit.Location;
import org.bukkit.scheduler.BukkitTask;

public class PendingTeleport {

    private final Location startLocation;
    private final String warpName;
    private final BukkitTask teleportTask;
    private final BukkitTask countdownTask;

    public PendingTeleport(
            Location startLocation,
            String warpName,
            BukkitTask teleportTask,
            BukkitTask countdownTask
    ) {
        this.startLocation = startLocation.clone();
        this.warpName = warpName;
        this.teleportTask = teleportTask;
        this.countdownTask = countdownTask;
    }

    public Location getStartLocation() {
        return startLocation.clone();
    }

    public String getWarpName() {
        return warpName;
    }

    public BukkitTask getTeleportTask() {
        return teleportTask;
    }

    public BukkitTask getCountdownTask() {
        return countdownTask;
    }

    public void cancel() {
        teleportTask.cancel();

        if (countdownTask != null) {
            countdownTask.cancel();
        }
    }

    public void cancelCountdown() {
        if (countdownTask != null) {
            countdownTask.cancel();
        }
    }
}