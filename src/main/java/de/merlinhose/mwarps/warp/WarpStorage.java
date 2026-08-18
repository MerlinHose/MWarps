package de.merlinhose.mwarps.warp;

import de.merlinhose.mwarps.util.WarpNameValidator;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class WarpStorage {

    private final JavaPlugin plugin;
    private final File file;

    public WarpStorage(JavaPlugin plugin) {
        this.plugin = plugin;

        if (!plugin.getDataFolder().exists()
                && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning(
                    "Plugin-Ordner konnte nicht erstellt werden."
            );
        }

        this.file = new File(
                plugin.getDataFolder(),
                "warps.yml"
        );
    }

    public Map<String, Warp> loadWarps() {
        Map<String, Warp> warps =
                new HashMap<>();

        if (!file.exists()) {
            return warps;
        }

        YamlConfiguration config =
                YamlConfiguration.loadConfiguration(
                        file
                );

        ConfigurationSection section =
                config.getConfigurationSection(
                        "warps"
                );

        if (section == null) {
            return warps;
        }

        for (String key
                : section.getKeys(false)) {
            loadWarp(
                    config,
                    warps,
                    key
            );
        }

        return warps;
    }

    private void loadWarp(
            YamlConfiguration config,
            Map<String, Warp> warps,
            String key
    ) {
        String path =
                "warps." + key;

        String name =
                config.getString(
                        path + ".name",
                        key
                );

        if (!WarpNameValidator.isValid(name)
                || WarpNameValidator.isReserved(name)) {
            plugin.getLogger().warning(
                    "Warp '"
                            + key
                            + "' besitzt einen ungültigen oder reservierten Namen und wurde übersprungen."
            );
            return;
        }

        String normalizedName =
                name.toLowerCase(
                        Locale.ROOT
                );

        if (warps.containsKey(
                normalizedName
        )) {
            plugin.getLogger().warning(
                    "Warp '"
                            + name
                            + "' ist doppelt vorhanden und wurde übersprungen."
            );
            return;
        }

        String worldName =
                config.getString(
                        path + ".location.world"
                );

        if (worldName == null
                || worldName.isBlank()) {
            plugin.getLogger().warning(
                    "Warp '"
                            + name
                            + "' besitzt keine gültige Welt."
            );
            return;
        }

        World world =
                Bukkit.getWorld(
                        worldName
                );

        if (world == null) {
            plugin.getLogger().warning(
                    "Welt '"
                            + worldName
                            + "' für Warp '"
                            + name
                            + "' wurde nicht gefunden."
            );
            return;
        }

        String xPath =
                path + ".location.x";
        String yPath =
                path + ".location.y";
        String zPath =
                path + ".location.z";

        if (!config.contains(xPath)
                || !config.contains(yPath)
                || !config.contains(zPath)) {
            plugin.getLogger().warning(
                    "Warp '"
                            + name
                            + "' besitzt keine vollständige Position."
            );
            return;
        }

        double x = config.getDouble(xPath);
        double y = config.getDouble(yPath);
        double z = config.getDouble(zPath);

        if (!Double.isFinite(x)
                || !Double.isFinite(y)
                || !Double.isFinite(z)) {
            plugin.getLogger().warning(
                    "Warp '"
                            + name
                            + "' besitzt ungültige Koordinaten."
            );
            return;
        }

        float yaw =
                (float) config.getDouble(
                        path + ".location.yaw",
                        0.0
                );

        float pitch =
                (float) config.getDouble(
                        path + ".location.pitch",
                        0.0
                );

        if (!Float.isFinite(yaw)) {
            yaw = 0.0F;
        }

        if (!Float.isFinite(pitch)) {
            pitch = 0.0F;
        }

        Warp warp = new Warp(
                name,
                new Location(
                        world,
                        x,
                        y,
                        z,
                        yaw,
                        pitch
                )
        );

        warp.setDisplayName(
                config.getString(
                        path + ".display-name",
                        name
                )
        );

        warp.setDescription(
                config.getString(
                        path + ".description",
                        ""
                )
        );

        String iconName =
                config.getString(
                        path + ".icon",
                        Material.ENDER_PEARL.name()
                );

        Material icon =
                iconName == null
                        ? null
                        : Material.matchMaterial(
                        iconName
                );

        if (icon == null
                || !icon.isItem()) {
            plugin.getLogger().warning(
                    "Ungültiges Icon bei Warp '"
                            + name
                            + "'. ENDER_PEARL wird benutzt."
            );

            icon = Material.ENDER_PEARL;
        }

        warp.setIcon(icon);

        warp.setPermission(
                config.getString(
                        path + ".permission",
                        ""
                )
        );

        Object hiddenValue =
                config.get(
                        path + ".hidden"
                );

        if (hiddenValue == null
                || hiddenValue instanceof Boolean) {
            warp.setHidden(
                    config.getBoolean(
                            path + ".hidden",
                            false
                    )
            );
        } else {
            plugin.getLogger().warning(
                    "Ungültiger hidden-Wert bei Warp '"
                            + name
                            + "'. false wird benutzt."
            );

            warp.setHidden(false);
        }

        warp.setTeleportDelaySeconds(
                readOptionalNonNegativeInteger(
                        config,
                        path + ".teleport-delay",
                        name
                )
        );

        warp.setCooldownSeconds(
                readOptionalNonNegativeInteger(
                        config,
                        path + ".cooldown",
                        name
                )
        );

        Object sortOrder =
                config.get(
                        path + ".sort-order"
                );

        if (sortOrder == null) {
            warp.setSortOrder(0);
        } else if (sortOrder
                instanceof Number number) {
            warp.setSortOrder(
                    number.intValue()
            );
        } else {
            plugin.getLogger().warning(
                    "Ungültige sort-order bei Warp '"
                            + name
                            + "'. 0 wird benutzt."
            );

            warp.setSortOrder(0);
        }

        warps.put(
                normalizedName,
                warp
        );
    }

    private Integer readOptionalNonNegativeInteger(
            YamlConfiguration config,
            String path,
            String warpName
    ) {
        if (!config.contains(path)) {
            return null;
        }

        Object value =
                config.get(path);

        if (value instanceof Number number) {
            int result =
                    number.intValue();

            if (result >= 0) {
                return result;
            }
        }

        plugin.getLogger().warning(
                "Ungültiger Wert in "
                        + path
                        + " bei Warp '"
                        + warpName
                        + "'. Der globale Wert wird benutzt."
        );

        return null;
    }

    public void saveWarps(
            Map<String, Warp> warps
    ) {
        YamlConfiguration config =
                new YamlConfiguration();

        for (Map.Entry<String, Warp> entry
                : warps.entrySet()) {
            Warp warp =
                    entry.getValue();

            Location location =
                    warp.getLocation();

            World world =
                    location.getWorld();

            if (world == null) {
                plugin.getLogger().warning(
                        "Warp '"
                                + warp.getName()
                                + "' konnte nicht gespeichert werden, da seine Welt fehlt."
                );
                continue;
            }

            String key =
                    warp.getName()
                            .toLowerCase(
                                    Locale.ROOT
                            );

            String path =
                    "warps." + key;

            config.set(
                    path + ".name",
                    warp.getName()
            );

            config.set(
                    path + ".location.world",
                    world.getName()
            );

            config.set(
                    path + ".location.x",
                    location.getX()
            );

            config.set(
                    path + ".location.y",
                    location.getY()
            );

            config.set(
                    path + ".location.z",
                    location.getZ()
            );

            config.set(
                    path + ".location.yaw",
                    location.getYaw()
            );

            config.set(
                    path + ".location.pitch",
                    location.getPitch()
            );

            config.set(
                    path + ".display-name",
                    warp.getDisplayName()
            );

            config.set(
                    path + ".description",
                    warp.getDescription()
            );

            config.set(
                    path + ".icon",
                    warp.getIcon().name()
            );

            config.set(
                    path + ".permission",
                    warp.getPermission()
            );

            config.set(
                    path + ".hidden",
                    warp.isHidden()
            );

            config.set(
                    path + ".teleport-delay",
                    warp.getTeleportDelaySeconds()
            );

            config.set(
                    path + ".cooldown",
                    warp.getCooldownSeconds()
            );

            config.set(
                    path + ".sort-order",
                    warp.getSortOrder()
            );
        }

        try {
            config.save(file);
        } catch (IOException exception) {
            plugin.getLogger().severe(
                    "warps.yml konnte nicht gespeichert werden."
            );

            plugin.getLogger().severe(
                    exception.getMessage()
            );
        }
    }
}