package de.merlinhose.mwarps.gui;

import de.merlinhose.mwarps.MWarps;
import de.merlinhose.mwarps.util.MessageFormatter;
import de.merlinhose.mwarps.warp.Warp;
import de.merlinhose.mwarps.warp.WarpAccess;
import de.merlinhose.mwarps.warp.WarpManager;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class WarpGuiManager {

    private static final String ACTION_PREVIOUS = "previous";
    private static final String ACTION_NEXT = "next";
    private static final String ACTION_CLOSE = "close";

    private final MWarps plugin;
    private final WarpManager warpManager;
    private final NamespacedKey warpIdKey;
    private final NamespacedKey actionKey;

    public WarpGuiManager(
            MWarps plugin,
            WarpManager warpManager
    ) {
        this.plugin = plugin;
        this.warpManager = warpManager;
        this.warpIdKey = new NamespacedKey(
                plugin,
                "warp_id"
        );
        this.actionKey = new NamespacedKey(
                plugin,
                "gui_action"
        );
    }

    public void open(Player player) {
        open(player, 0);
    }

    public void open(
            Player player,
            int requestedPage
    ) {
        int rows = Math.max(
                1,
                Math.min(
                        6,
                        plugin.getConfig().getInt(
                                "gui.rows",
                                6
                        )
                )
        );

        int size = rows * 9;

        int previousSlot = getValidSlot(
                "gui.previous.slot",
                size,
                size - 9
        );

        int closeSlot = getValidSlot(
                "gui.close.slot",
                size,
                size - 5
        );

        int nextSlot = getValidSlot(
                "gui.next.slot",
                size,
                size - 1
        );

        List<Integer> warpSlots = getWarpSlots(
                size,
                previousSlot,
                closeSlot,
                nextSlot
        );

        List<Warp> warps = warpManager.getSortedWarps()
                .stream()
                .filter(
                        warp -> WarpAccess.canSee(
                                player,
                                warp
                        )
                )
                .toList();

        int warpsPerPage = warpSlots.size();

        int totalPages = Math.max(
                1,
                (int) Math.ceil(
                        warps.size() / (double) warpsPerPage
                )
        );

        int page = Math.max(
                0,
                Math.min(
                        requestedPage,
                        totalPages - 1
                )
        );

        String titleText = plugin.getConfig().getString(
                "gui.title",
                "<dark_gray>Warps <gray>({page}/{pages})"
        );

        titleText = titleText
                .replace(
                        "{page}",
                        String.valueOf(page + 1)
                )
                .replace(
                        "{pages}",
                        String.valueOf(totalPages)
                );

        Component title = MessageFormatter.parse(
                titleText
        );

        WarpGui gui = new WarpGui(
                title,
                size,
                page
        );

        fillInventory(
                gui,
                size
        );

        int startIndex = page * warpsPerPage;

        for (int index = 0; index < warpsPerPage; index++) {
            int warpIndex = startIndex + index;

            if (warpIndex >= warps.size()) {
                break;
            }

            Warp warp = warps.get(
                    warpIndex
            );

            gui.getInventory().setItem(
                    warpSlots.get(index),
                    createWarpItem(warp)
            );
        }

        if (page > 0) {
            gui.getInventory().setItem(
                    previousSlot,
                    createActionItem(
                            "gui.previous",
                            Material.ARROW,
                            "<yellow>Vorherige Seite",
                            ACTION_PREVIOUS
                    )
            );
        }

        gui.getInventory().setItem(
                closeSlot,
                createActionItem(
                        "gui.close",
                        Material.BARRIER,
                        "<red>Schließen",
                        ACTION_CLOSE
                )
        );

        if (page < totalPages - 1) {
            gui.getInventory().setItem(
                    nextSlot,
                    createActionItem(
                            "gui.next",
                            Material.ARROW,
                            "<yellow>Nächste Seite",
                            ACTION_NEXT
                    )
            );
        }

        player.openInventory(
                gui.getInventory()
        );
    }

    private List<Integer> getWarpSlots(
            int size,
            int previousSlot,
            int closeSlot,
            int nextSlot
    ) {
        List<Integer> configuredSlots =
                plugin.getConfig().getIntegerList(
                        "gui.warp-slots"
                );

        Set<Integer> slots = new LinkedHashSet<>();

        for (int slot : configuredSlots) {
            if (slot < 0 || slot >= size) {
                continue;
            }

            if (slot == previousSlot
                    || slot == closeSlot
                    || slot == nextSlot) {
                continue;
            }

            slots.add(slot);
        }

        if (!slots.isEmpty()) {
            return new ArrayList<>(slots);
        }

        for (int slot = 0; slot < size; slot++) {
            if (slot == previousSlot
                    || slot == closeSlot
                    || slot == nextSlot) {
                continue;
            }

            slots.add(slot);
        }

        return new ArrayList<>(slots);
    }

    private int getValidSlot(
            String path,
            int size,
            int fallback
    ) {
        int slot = plugin.getConfig().getInt(
                path,
                fallback
        );

        if (slot < 0 || slot >= size) {
            return fallback;
        }

        return slot;
    }

    private void fillInventory(
            WarpGui gui,
            int size
    ) {
        if (!plugin.getConfig().getBoolean(
                "gui.filler.enabled",
                true
        )) {
            return;
        }

        Material material = getMaterial(
                "gui.filler.material",
                Material.GRAY_STAINED_GLASS_PANE
        );

        String name = plugin.getConfig().getString(
                "gui.filler.name",
                " "
        );

        ItemStack filler = new ItemStack(
                material
        );

        ItemMeta meta = filler.getItemMeta();

        meta.displayName(
                MessageFormatter.parse(name)
        );

        filler.setItemMeta(meta);

        for (int slot = 0; slot < size; slot++) {
            gui.getInventory().setItem(
                    slot,
                    filler
            );
        }
    }

    private ItemStack createWarpItem(Warp warp) {
        ItemStack item = new ItemStack(
                warp.getIcon()
        );

        ItemMeta meta = item.getItemMeta();

        meta.displayName(
                MessageFormatter.parse(
                        "<gold>" + warp.getDisplayName()
                )
        );

        List<Component> lore = new ArrayList<>();

        if (!warp.getDescription().isBlank()) {
            lore.add(
                    MessageFormatter.parse(
                            "<gray>"
                                    + warp.getDescription()
                    )
            );

            lore.add(
                    Component.empty()
            );
        }

        lore.add(
                MessageFormatter.parse(
                        "<yellow>Klicke zum Teleportieren"
                )
        );

        meta.lore(lore);

        meta.getPersistentDataContainer().set(
                warpIdKey,
                PersistentDataType.STRING,
                warp.getName()
        );

        item.setItemMeta(meta);

        return item;
    }

    private ItemStack createActionItem(
            String path,
            Material defaultMaterial,
            String defaultName,
            String action
    ) {
        Material material = getMaterial(
                path + ".material",
                defaultMaterial
        );

        String name = plugin.getConfig().getString(
                path + ".name",
                defaultName
        );

        ItemStack item = new ItemStack(
                material
        );

        ItemMeta meta = item.getItemMeta();

        meta.displayName(
                MessageFormatter.parse(name)
        );

        meta.getPersistentDataContainer().set(
                actionKey,
                PersistentDataType.STRING,
                action
        );

        item.setItemMeta(meta);

        return item;
    }

    private Material getMaterial(
            String path,
            Material fallback
    ) {
        String materialName =
                plugin.getConfig().getString(
                        path,
                        fallback.name()
                );

        if (materialName == null) {
            return fallback;
        }

        Material material = Material.matchMaterial(
                materialName
        );

        if (material == null || !material.isItem()) {
            return fallback;
        }

        return material;
    }

    public NamespacedKey getWarpIdKey() {
        return warpIdKey;
    }

    public NamespacedKey getActionKey() {
        return actionKey;
    }

    public String getPreviousAction() {
        return ACTION_PREVIOUS;
    }

    public String getNextAction() {
        return ACTION_NEXT;
    }

    public String getCloseAction() {
        return ACTION_CLOSE;
    }
}