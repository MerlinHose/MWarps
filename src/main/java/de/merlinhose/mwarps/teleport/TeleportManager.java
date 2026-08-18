package de.merlinhose.mwarps.teleport;

import de.merlinhose.mwarps.util.MessageFormatter;
import de.merlinhose.mwarps.warp.Warp;
import de.merlinhose.mwarps.warp.WarpManager;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class TeleportManager {

    private final JavaPlugin plugin;
    private final WarpManager warpManager;
    private final Map<UUID, PendingTeleport> pendingTeleports;
    private final Map<UUID, Long> cooldowns;
    private final Set<String> warnedSounds;
    private final Set<String> warnedParticles;

    public TeleportManager(
            JavaPlugin plugin,
            WarpManager warpManager
    ) {
        this.plugin = plugin;
        this.warpManager = warpManager;
        this.pendingTeleports = new HashMap<>();
        this.cooldowns = new HashMap<>();
        this.warnedSounds = new HashSet<>();
        this.warnedParticles = new HashSet<>();
    }

    public void requestTeleport(
            Player player,
            Warp warp
    ) {
        if (hasPendingTeleport(player)) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Du wartest bereits auf einen Teleport."
                    )
            );
            return;
        }

        if (resolveTargetLocation(warp) == null) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Die Welt dieses Warps ist momentan nicht verfügbar."
                    )
            );
            return;
        }

        if (!player.hasPermission(
                "mwarps.bypass.cooldown"
        )) {
            long remainingCooldown =
                    getRemainingCooldown(player);

            if (remainingCooldown > 0) {
                player.sendMessage(
                        MessageFormatter.parse(
                                "<red>Du musst noch <yellow>"
                                        + remainingCooldown
                                        + " Sekunden <red>warten."
                        )
                );
                return;
            }
        }

        int delaySeconds =
                player.hasPermission(
                        "mwarps.bypass.delay"
                )
                        ? 0
                        : getTeleportDelay(warp);

        if (delaySeconds <= 0) {
            performTeleport(
                    player,
                    warp
            );
            return;
        }

        UUID uuid = player.getUniqueId();
        String warpName = warp.getName();

        player.sendMessage(
                MessageFormatter.parse(
                        "<yellow>Teleportation zu <gold>"
                                + warp.getDisplayName()
                                + " <yellow>in <gold>"
                                + delaySeconds
                                + " Sekunden<yellow>."
                )
        );

        playConfiguredSound(
                player,
                "teleport.effects.sounds.start",
                "minecraft:block.note_block.pling"
        );

        spawnConfiguredParticle(
                player.getLocation(),
                "teleport.effects.particles.start",
                Particle.PORTAL
        );

        AtomicInteger remaining =
                new AtomicInteger(delaySeconds);

        BukkitTask countdownTask =
                Bukkit.getScheduler().runTaskTimer(
                        plugin,
                        () -> {
                            int seconds =
                                    remaining.decrementAndGet();

                            if (seconds <= 0
                                    || !player.isOnline()) {
                                return;
                            }

                            playConfiguredSound(
                                    player,
                                    "teleport.effects.sounds.countdown",
                                    "minecraft:block.note_block.hat"
                            );
                        },
                        20L,
                        20L
                );

        BukkitTask teleportTask =
                Bukkit.getScheduler().runTaskLater(
                        plugin,
                        () -> {
                            PendingTeleport pendingTeleport =
                                    pendingTeleports.remove(
                                            uuid
                                    );

                            if (pendingTeleport == null) {
                                return;
                            }

                            pendingTeleport.cancelCountdown();

                            if (!player.isOnline()
                                    || player.isDead()) {
                                return;
                            }

                            Warp currentWarp =
                                    warpManager.getWarp(
                                            pendingTeleport.getWarpName()
                                    );

                            if (currentWarp == null) {
                                player.sendMessage(
                                        MessageFormatter.parse(
                                                "<red>Der Warp existiert nicht mehr."
                                        )
                                );
                                return;
                            }

                            performTeleport(
                                    player,
                                    currentWarp
                            );
                        },
                        delaySeconds * 20L
                );

        pendingTeleports.put(
                uuid,
                new PendingTeleport(
                        player.getLocation(),
                        warpName,
                        teleportTask,
                        countdownTask
                )
        );
    }

    private void performTeleport(
            Player player,
            Warp warp
    ) {
        Location targetLocation =
                resolveTargetLocation(warp);

        if (targetLocation == null) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Die Welt dieses Warps ist momentan nicht verfügbar."
                    )
            );
            return;
        }

        player.teleportAsync(
                targetLocation
        ).thenAccept(
                success -> Bukkit.getScheduler().runTask(
                        plugin,
                        () -> {
                            if (!player.isOnline()) {
                                return;
                            }

                            if (!success) {
                                player.sendMessage(
                                        MessageFormatter.parse(
                                                "<red>Teleportation fehlgeschlagen."
                                        )
                                );
                                return;
                            }

                            if (!player.hasPermission(
                                    "mwarps.bypass.cooldown"
                            )) {
                                startCooldown(
                                        player,
                                        warp
                                );
                            }

                            playConfiguredSound(
                                    player,
                                    "teleport.effects.sounds.success",
                                    "minecraft:entity.enderman.teleport"
                            );

                            spawnConfiguredParticle(
                                    player.getLocation(),
                                    "teleport.effects.particles.success",
                                    Particle.END_ROD
                            );

                            player.sendMessage(
                                    MessageFormatter.parse(
                                            "<green>Du wurdest zu <gold>"
                                                    + warp.getDisplayName()
                                                    + " <green>teleportiert."
                                    )
                            );
                        }
                )
        ).exceptionally(
                throwable -> {
                    Bukkit.getScheduler().runTask(
                            plugin,
                            () -> {
                                if (player.isOnline()) {
                                    player.sendMessage(
                                            MessageFormatter.parse(
                                                    "<red>Teleportation fehlgeschlagen."
                                            )
                                    );
                                }
                            }
                    );

                    plugin.getLogger().warning(
                            "Teleport zu Warp '"
                                    + warp.getName()
                                    + "' ist fehlgeschlagen: "
                                    + throwable.getMessage()
                    );

                    return null;
                }
        );
    }

    private Location resolveTargetLocation(
            Warp warp
    ) {
        Location storedLocation =
                warp.getLocation();

        World storedWorld =
                storedLocation.getWorld();

        if (storedWorld == null) {
            return null;
        }

        World currentWorld =
                Bukkit.getWorld(
                        storedWorld.getName()
                );

        if (currentWorld == null) {
            return null;
        }

        return new Location(
                currentWorld,
                storedLocation.getX(),
                storedLocation.getY(),
                storedLocation.getZ(),
                storedLocation.getYaw(),
                storedLocation.getPitch()
        );
    }

    public void cancelTeleport(
            Player player,
            String reason
    ) {
        PendingTeleport pendingTeleport =
                pendingTeleports.remove(
                        player.getUniqueId()
                );

        if (pendingTeleport == null) {
            return;
        }

        pendingTeleport.cancel();

        player.sendMessage(
                MessageFormatter.parse(
                        "<red>Teleportation abgebrochen: <gray>"
                                + reason
                )
        );
    }

    public void cancelTeleportSilently(
            Player player
    ) {
        PendingTeleport pendingTeleport =
                pendingTeleports.remove(
                        player.getUniqueId()
                );

        if (pendingTeleport == null) {
            return;
        }

        pendingTeleport.cancel();
    }

    public void cancelAllPendingTeleports(
            String reason
    ) {
        Iterator<Map.Entry<UUID, PendingTeleport>>
                iterator =
                pendingTeleports.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingTeleport> entry =
                    iterator.next();

            entry.getValue().cancel();

            Player player =
                    Bukkit.getPlayer(
                            entry.getKey()
                    );

            if (player != null
                    && player.isOnline()
                    && reason != null
                    && !reason.isBlank()) {
                player.sendMessage(
                        MessageFormatter.parse(
                                "<red>Teleportation abgebrochen: <gray>"
                                        + reason
                        )
                );
            }

            iterator.remove();
        }
    }

    public void cancelTeleportsToWorld(
            World world
    ) {
        Iterator<Map.Entry<UUID, PendingTeleport>>
                iterator =
                pendingTeleports.entrySet().iterator();

        while (iterator.hasNext()) {
            Map.Entry<UUID, PendingTeleport> entry =
                    iterator.next();

            PendingTeleport pendingTeleport =
                    entry.getValue();

            Warp warp =
                    warpManager.getWarp(
                            pendingTeleport.getWarpName()
                    );

            if (warp == null) {
                pendingTeleport.cancel();
                iterator.remove();
                continue;
            }

            World targetWorld =
                    warp.getLocation().getWorld();

            if (targetWorld == null
                    || !targetWorld.getName()
                    .equalsIgnoreCase(
                            world.getName()
                    )) {
                continue;
            }

            pendingTeleport.cancel();

            Player player =
                    Bukkit.getPlayer(
                            entry.getKey()
                    );

            if (player != null
                    && player.isOnline()) {
                player.sendMessage(
                        MessageFormatter.parse(
                                "<red>Teleportation abgebrochen: <gray>Die Zielwelt wurde entladen."
                        )
                );
            }

            iterator.remove();
        }
    }

    public boolean hasPendingTeleport(
            Player player
    ) {
        return pendingTeleports.containsKey(
                player.getUniqueId()
        );
    }

    public long getRemainingCooldown(
            Player player
    ) {
        if (player.hasPermission(
                "mwarps.bypass.cooldown"
        )) {
            return 0;
        }

        Long end = cooldowns.get(
                player.getUniqueId()
        );

        if (end == null) {
            return 0;
        }

        long remaining =
                end - System.currentTimeMillis();

        if (remaining <= 0) {
            cooldowns.remove(
                    player.getUniqueId()
            );

            return 0;
        }

        return (long) Math.ceil(
                remaining / 1000.0
        );
    }

    private void startCooldown(
            Player player,
            Warp warp
    ) {
        int cooldownSeconds =
                getCooldown(warp);

        if (cooldownSeconds <= 0) {
            return;
        }

        long end =
                System.currentTimeMillis()
                        + cooldownSeconds * 1000L;

        cooldowns.put(
                player.getUniqueId(),
                end
        );
    }

    private int getTeleportDelay(
            Warp warp
    ) {
        Integer delay =
                warp.getTeleportDelaySeconds();

        if (delay != null) {
            return Math.max(
                    0,
                    delay
            );
        }

        return Math.max(
                0,
                plugin.getConfig().getInt(
                        "teleport.delay-seconds",
                        3
                )
        );
    }

    private int getCooldown(
            Warp warp
    ) {
        Integer cooldown =
                warp.getCooldownSeconds();

        if (cooldown != null) {
            return Math.max(
                    0,
                    cooldown
            );
        }

        return Math.max(
                0,
                plugin.getConfig().getInt(
                        "teleport.cooldown-seconds",
                        10
                )
        );
    }

    private void playConfiguredSound(
            Player player,
            String path,
            String defaultSound
    ) {
        if (!plugin.getConfig().getBoolean(
                "teleport.effects.sounds.enabled",
                true
        )) {
            return;
        }

        String soundName =
                plugin.getConfig().getString(
                        path + ".sound",
                        defaultSound
                );

        if (soundName == null
                || soundName.isBlank()) {
            return;
        }

        float volume =
                (float) Math.max(
                        0.0,
                        plugin.getConfig().getDouble(
                                path + ".volume",
                                1.0
                        )
                );

        float pitch =
                (float) Math.max(
                        0.0,
                        plugin.getConfig().getDouble(
                                path + ".pitch",
                                1.0
                        )
                );

        try {
            player.playSound(
                    Sound.sound(
                            Key.key(soundName),
                            Sound.Source.MASTER,
                            volume,
                            pitch
                    )
            );
        } catch (IllegalArgumentException exception) {
            if (warnedSounds.add(path)) {
                plugin.getLogger().warning(
                        "Ungültiger Sound in "
                                + path
                                + ": "
                                + soundName
                );
            }
        }
    }

    private void spawnConfiguredParticle(
            Location location,
            String path,
            Particle defaultParticle
    ) {
        if (!plugin.getConfig().getBoolean(
                "teleport.effects.particles.enabled",
                true
        )) {
            return;
        }

        String particleName =
                plugin.getConfig().getString(
                        path + ".particle",
                        defaultParticle.name()
                );

        if (particleName == null
                || particleName.isBlank()) {
            return;
        }

        Particle particle;

        try {
            particle = Particle.valueOf(
                    particleName.toUpperCase(
                            Locale.ROOT
                    )
            );
        } catch (IllegalArgumentException exception) {
            if (warnedParticles.add(path)) {
                plugin.getLogger().warning(
                        "Ungültiger Partikel in "
                                + path
                                + ": "
                                + particleName
                );
            }

            return;
        }

        int count = Math.max(
                0,
                plugin.getConfig().getInt(
                        path + ".count",
                        30
                )
        );

        double offsetX =
                plugin.getConfig().getDouble(
                        path + ".offset-x",
                        0.5
                );

        double offsetY =
                plugin.getConfig().getDouble(
                        path + ".offset-y",
                        1.0
                );

        double offsetZ =
                plugin.getConfig().getDouble(
                        path + ".offset-z",
                        0.5
                );

        double extra = Math.max(
                0.0,
                plugin.getConfig().getDouble(
                        path + ".extra",
                        0.05
                )
        );

        World world =
                location.getWorld();

        if (world == null) {
            return;
        }

        try {
            world.spawnParticle(
                    particle,
                    location,
                    count,
                    offsetX,
                    offsetY,
                    offsetZ,
                    extra
            );
        } catch (IllegalArgumentException exception) {
            if (warnedParticles.add(
                    path + ":data"
            )) {
                plugin.getLogger().warning(
                        "Der Partikel "
                                + particleName
                                + " kann mit dieser Konfiguration nicht verwendet werden."
                );
            }
        }
    }

    public void resetForReload() {
        cancelAllPendingTeleports(
                "MWarps wurde neu geladen."
        );

        cooldowns.clear();
        warnedSounds.clear();
        warnedParticles.clear();
    }

    public void shutdown() {
        cancelAllPendingTeleports(
                null
        );

        cooldowns.clear();
        warnedSounds.clear();
        warnedParticles.clear();
    }
}