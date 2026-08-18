package de.merlinhose.mwarps.warp;

import de.merlinhose.mwarps.util.WarpNameValidator;
import org.bukkit.Location;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class WarpManager {

    private final Map<String, Warp> warps;
    private final WarpStorage storage;

    public WarpManager(JavaPlugin plugin) {
        this.storage = new WarpStorage(plugin);
        this.warps = new HashMap<>();
    }

    public void loadWarps() {
        warps.clear();
        warps.putAll(
                storage.loadWarps()
        );
    }

    public void saveWarps() {
        storage.saveWarps(warps);
    }

    public boolean createWarp(
            String name,
            Location location
    ) {
        if (!isValidWarpName(name)
                || isReservedName(name)) {
            throw new IllegalArgumentException(
                    "Ungültiger Warp-Name: " + name
            );
        }

        String key = normalizeName(name);

        Warp existing = warps.get(key);

        if (existing != null) {
            existing.setLocation(location);
            saveWarps();
            return false;
        }

        Warp warp = new Warp(
                name,
                location
        );

        warps.put(
                key,
                warp
        );

        saveWarps();

        return true;
    }

    public boolean deleteWarp(
            String name
    ) {
        if (name == null) {
            return false;
        }

        Warp removed = warps.remove(
                normalizeName(name)
        );

        if (removed == null) {
            return false;
        }

        saveWarps();

        return true;
    }

    public boolean moveWarp(
            String name,
            Location location
    ) {
        Warp warp = getWarp(name);

        if (warp == null) {
            return false;
        }

        warp.setLocation(location);
        saveWarps();

        return true;
    }

    public boolean renameWarp(
            String oldName,
            String newName
    ) {
        if (!isValidWarpName(newName)
                || isReservedName(newName)) {
            return false;
        }

        String oldKey =
                normalizeName(oldName);

        String newKey =
                normalizeName(newName);

        Warp warp = warps.get(
                oldKey
        );

        if (warp == null) {
            return false;
        }

        if (!oldKey.equals(newKey)
                && warps.containsKey(newKey)) {
            return false;
        }

        warps.remove(oldKey);

        warp.setName(newName);

        warps.put(
                newKey,
                warp
        );

        saveWarps();

        return true;
    }

    public Warp getWarp(
            String name
    ) {
        if (name == null) {
            return null;
        }

        return warps.get(
                normalizeName(name)
        );
    }

    public boolean warpExists(
            String name
    ) {
        return getWarp(name) != null;
    }

    public boolean isValidWarpName(
            String name
    ) {
        return WarpNameValidator.isValid(
                name
        );
    }

    public boolean isReservedName(
            String name
    ) {
        return WarpNameValidator.isReserved(
                name
        );
    }

    public Collection<Warp> getWarps() {
        return List.copyOf(
                warps.values()
        );
    }

    public List<Warp> getSortedWarps() {
        return warps.values()
                .stream()
                .sorted(
                        Comparator
                                .comparingInt(
                                        Warp::getSortOrder
                                )
                                .thenComparing(
                                        Warp::getName,
                                        String.CASE_INSENSITIVE_ORDER
                                )
                )
                .toList();
    }

    private String normalizeName(
            String name
    ) {
        return name.toLowerCase(
                Locale.ROOT
        );
    }
}