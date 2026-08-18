package de.merlinhose.mwarps.listener;

import de.merlinhose.mwarps.gui.WarpGui;
import de.merlinhose.mwarps.gui.WarpGuiManager;
import de.merlinhose.mwarps.teleport.TeleportManager;
import de.merlinhose.mwarps.util.MessageFormatter;
import de.merlinhose.mwarps.warp.Warp;
import de.merlinhose.mwarps.warp.WarpAccess;
import de.merlinhose.mwarps.warp.WarpManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

public class WarpGuiListener implements Listener {

    private final WarpGuiManager warpGuiManager;
    private final WarpManager warpManager;
    private final TeleportManager teleportManager;

    public WarpGuiListener(
            WarpGuiManager warpGuiManager,
            WarpManager warpManager,
            TeleportManager teleportManager
    ) {
        this.warpGuiManager = warpGuiManager;
        this.warpManager = warpManager;
        this.teleportManager = teleportManager;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof WarpGui gui)) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack item = event.getCurrentItem();

        if (item == null || item.getType().isAir()) {
            return;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null) {
            return;
        }

        String action = meta.getPersistentDataContainer().get(
                warpGuiManager.getActionKey(),
                PersistentDataType.STRING
        );

        if (action != null) {
            handleAction(
                    player,
                    gui,
                    action
            );
            return;
        }

        String warpId = meta.getPersistentDataContainer().get(
                warpGuiManager.getWarpIdKey(),
                PersistentDataType.STRING
        );

        if (warpId == null) {
            return;
        }

        Warp warp = warpManager.getWarp(warpId);

        if (warp == null) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dieser Warp existiert nicht mehr."
                    )
            );

            player.closeInventory();
            return;
        }

        if (!WarpAccess.canUse(player, warp)) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Du hast keine Berechtigung für diesen Warp."
                    )
            );

            player.closeInventory();
            return;
        }

        player.closeInventory();

        teleportManager.requestTeleport(
                player,
                warp
        );
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!(event.getInventory().getHolder() instanceof WarpGui)) {
            return;
        }

        event.setCancelled(true);
    }

    private void handleAction(
            Player player,
            WarpGui gui,
            String action
    ) {
        if (action.equals(
                warpGuiManager.getPreviousAction()
        )) {
            warpGuiManager.open(
                    player,
                    gui.getPage() - 1
            );
            return;
        }

        if (action.equals(
                warpGuiManager.getNextAction()
        )) {
            warpGuiManager.open(
                    player,
                    gui.getPage() + 1
            );
            return;
        }

        if (action.equals(
                warpGuiManager.getCloseAction()
        )) {
            player.closeInventory();
        }
    }
}