package de.merlinhose.mwarps.util;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ConfigValidator {

    private ConfigValidator() {
    }

    public static void validate(JavaPlugin plugin) {
        FileConfiguration config = plugin.getConfig();

        normalizeNonNegativeInteger(
                plugin,
                config,
                "teleport.delay-seconds",
                3
        );

        normalizeNonNegativeInteger(
                plugin,
                config,
                "teleport.cooldown-seconds",
                10
        );

        int rows = config.getInt(
                "gui.rows",
                6
        );

        if (rows < 1 || rows > 6) {
            plugin.getLogger().warning(
                    "gui.rows muss zwischen 1 und 6 liegen. Der Wert wurde auf 6 gesetzt."
            );

            rows = 6;
            config.set("gui.rows", rows);
        }

        int size = rows * 9;

        Set<Integer> controlSlots = new HashSet<>();

        int previousSlot = normalizeButtonSlot(
                plugin,
                config,
                "gui.previous.slot",
                size,
                size - 9,
                controlSlots
        );

        int closeSlot = normalizeButtonSlot(
                plugin,
                config,
                "gui.close.slot",
                size,
                size - 5,
                controlSlots
        );

        int nextSlot = normalizeButtonSlot(
                plugin,
                config,
                "gui.next.slot",
                size,
                size - 1,
                controlSlots
        );

        config.set(
                "gui.previous.slot",
                previousSlot
        );

        config.set(
                "gui.close.slot",
                closeSlot
        );

        config.set(
                "gui.next.slot",
                nextSlot
        );

        normalizeWarpSlots(
                plugin,
                config,
                size,
                controlSlots
        );

        normalizeMaterial(
                plugin,
                config,
                "gui.previous.material",
                Material.ARROW
        );

        normalizeMaterial(
                plugin,
                config,
                "gui.close.material",
                Material.BARRIER
        );

        normalizeMaterial(
                plugin,
                config,
                "gui.next.material",
                Material.ARROW
        );

        normalizeMaterial(
                plugin,
                config,
                "gui.filler.material",
                Material.GRAY_STAINED_GLASS_PANE
        );

        normalizeParticle(
                plugin,
                config,
                "teleport.effects.particles.start.particle",
                Particle.PORTAL
        );

        normalizeParticle(
                plugin,
                config,
                "teleport.effects.particles.success.particle",
                Particle.END_ROD
        );

        normalizeNonNegativeInteger(
                plugin,
                config,
                "teleport.effects.particles.start.count",
                40
        );

        normalizeNonNegativeInteger(
                plugin,
                config,
                "teleport.effects.particles.success.count",
                30
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.particles.start.extra",
                0.05
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.particles.success.extra",
                0.05
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.sounds.start.volume",
                1.0
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.sounds.countdown.volume",
                1.0
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.sounds.success.volume",
                1.0
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.sounds.start.pitch",
                1.0
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.sounds.countdown.pitch",
                1.2
        );

        normalizeNonNegativeDouble(
                plugin,
                config,
                "teleport.effects.sounds.success.pitch",
                1.0
        );
    }

    private static int normalizeButtonSlot(
            JavaPlugin plugin,
            FileConfiguration config,
            String path,
            int size,
            int preferredSlot,
            Set<Integer> usedSlots
    ) {
        int configuredSlot = config.getInt(
                path,
                preferredSlot
        );

        if (configuredSlot >= 0
                && configuredSlot < size
                && !usedSlots.contains(configuredSlot)) {
            usedSlots.add(configuredSlot);
            return configuredSlot;
        }

        int fallback = findFreeSlot(
                size,
                preferredSlot,
                usedSlots
        );

        plugin.getLogger().warning(
                path
                        + " ist ungültig oder bereits belegt. Der Slot wurde auf "
                        + fallback
                        + " gesetzt."
        );

        usedSlots.add(fallback);

        return fallback;
    }

    private static int findFreeSlot(
            int size,
            int preferredSlot,
            Set<Integer> usedSlots
    ) {
        if (preferredSlot >= 0
                && preferredSlot < size
                && !usedSlots.contains(preferredSlot)) {
            return preferredSlot;
        }

        for (int slot = size - 1; slot >= 0; slot--) {
            if (!usedSlots.contains(slot)) {
                return slot;
            }
        }

        throw new IllegalStateException(
                "Kein freier GUI-Slot verfügbar."
        );
    }

    private static void normalizeWarpSlots(
            JavaPlugin plugin,
            FileConfiguration config,
            int size,
            Set<Integer> controlSlots
    ) {
        List<Integer> configuredSlots =
                config.getIntegerList(
                        "gui.warp-slots"
                );

        Set<Integer> validSlots =
                new LinkedHashSet<>();

        for (int slot : configuredSlots) {
            if (slot < 0 || slot >= size) {
                plugin.getLogger().warning(
                        "Ungültiger Warp-GUI-Slot: "
                                + slot
                );
                continue;
            }

            if (controlSlots.contains(slot)) {
                plugin.getLogger().warning(
                        "Warp-GUI-Slot "
                                + slot
                                + " kollidiert mit einem Steuerungsbutton."
                );
                continue;
            }

            validSlots.add(slot);
        }

        if (validSlots.isEmpty()) {
            for (int slot = 0; slot < size; slot++) {
                if (!controlSlots.contains(slot)) {
                    validSlots.add(slot);
                }
            }
        }

        config.set(
                "gui.warp-slots",
                new ArrayList<>(validSlots)
        );
    }

    private static void normalizeMaterial(
            JavaPlugin plugin,
            FileConfiguration config,
            String path,
            Material fallback
    ) {
        String materialName = config.getString(
                path,
                fallback.name()
        );

        Material material = materialName == null
                ? null
                : Material.matchMaterial(materialName);

        if (material != null && material.isItem()) {
            return;
        }

        plugin.getLogger().warning(
                "Ungültiges Material in "
                        + path
                        + ". "
                        + fallback.name()
                        + " wird benutzt."
        );

        config.set(
                path,
                fallback.name()
        );
    }

    private static void normalizeParticle(
            JavaPlugin plugin,
            FileConfiguration config,
            String path,
            Particle fallback
    ) {
        String particleName = config.getString(
                path,
                fallback.name()
        );

        if (particleName != null) {
            try {
                Particle.valueOf(
                        particleName.toUpperCase(
                                Locale.ROOT
                        )
                );
                return;
            } catch (IllegalArgumentException ignored) {
            }
        }

        plugin.getLogger().warning(
                "Ungültiger Partikel in "
                        + path
                        + ". "
                        + fallback.name()
                        + " wird benutzt."
        );

        config.set(
                path,
                fallback.name()
        );
    }

    private static void normalizeNonNegativeInteger(
            JavaPlugin plugin,
            FileConfiguration config,
            String path,
            int fallback
    ) {
        Object value = config.get(path);

        if (value instanceof Number number
                && number.intValue() >= 0) {
            return;
        }

        plugin.getLogger().warning(
                path
                        + " muss eine nichtnegative Zahl sein. Der Wert wurde auf "
                        + fallback
                        + " gesetzt."
        );

        config.set(
                path,
                fallback
        );
    }

    private static void normalizeNonNegativeDouble(
            JavaPlugin plugin,
            FileConfiguration config,
            String path,
            double fallback
    ) {
        Object value = config.get(path);

        if (value instanceof Number number
                && Double.isFinite(number.doubleValue())
                && number.doubleValue() >= 0.0) {
            return;
        }

        plugin.getLogger().warning(
                path
                        + " muss eine nichtnegative Zahl sein. Der Wert wurde auf "
                        + fallback
                        + " gesetzt."
        );

        config.set(
                path,
                fallback
        );
    }
}