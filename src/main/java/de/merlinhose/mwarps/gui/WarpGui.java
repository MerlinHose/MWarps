package de.merlinhose.mwarps.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public class WarpGui implements InventoryHolder {

    private final Inventory inventory;
    private final int page;

    public WarpGui(Component title, int size, int page) {
        this.page = page;
        this.inventory = Bukkit.createInventory(this, size, title);
    }

    public int getPage() {
        return page;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}