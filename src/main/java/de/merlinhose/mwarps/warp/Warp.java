package de.merlinhose.mwarps.warp;

import org.bukkit.Location;
import org.bukkit.Material;

public class Warp {

    private String name;
    private Location location;
    private String displayName;
    private String description;
    private Material icon;
    private String permission;
    private boolean hidden;
    private Integer teleportDelaySeconds;
    private Integer cooldownSeconds;
    private int sortOrder;

    public Warp(
            String name,
            Location location
    ) {
        this.name = name;
        this.location = location.clone();
        this.displayName = name;
        this.description = "";
        this.icon = Material.ENDER_PEARL;
        this.permission = "";
        this.hidden = false;
        this.teleportDelaySeconds = null;
        this.cooldownSeconds = null;
        this.sortOrder = 0;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        String oldName = this.name;

        this.name = name;

        if (displayName == null
                || displayName.isBlank()
                || displayName.equals(oldName)) {
            this.displayName = name;
        }
    }

    public Location getLocation() {
        return location.clone();
    }

    public void setLocation(Location location) {
        this.location = location.clone();
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        if (displayName == null || displayName.isBlank()) {
            this.displayName = name;
            return;
        }

        this.displayName = displayName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description == null
                ? ""
                : description;
    }

    public Material getIcon() {
        return icon;
    }

    public void setIcon(Material icon) {
        this.icon = icon == null
                ? Material.ENDER_PEARL
                : icon;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission == null
                ? ""
                : permission.trim();
    }

    public boolean hasPermissionRequirement() {
        return !permission.isBlank();
    }

    public boolean isHidden() {
        return hidden;
    }

    public void setHidden(boolean hidden) {
        this.hidden = hidden;
    }

    public Integer getTeleportDelaySeconds() {
        return teleportDelaySeconds;
    }

    public void setTeleportDelaySeconds(
            Integer teleportDelaySeconds
    ) {
        this.teleportDelaySeconds = teleportDelaySeconds;
    }

    public Integer getCooldownSeconds() {
        return cooldownSeconds;
    }

    public void setCooldownSeconds(
            Integer cooldownSeconds
    ) {
        this.cooldownSeconds = cooldownSeconds;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}