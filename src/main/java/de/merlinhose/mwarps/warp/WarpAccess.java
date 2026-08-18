package de.merlinhose.mwarps.warp;

import org.bukkit.command.CommandSender;

public final class WarpAccess {

    private WarpAccess() {
    }

    public static boolean canUse(
            CommandSender sender,
            Warp warp
    ) {
        if (!warp.hasPermissionRequirement()) {
            return true;
        }

        return sender.hasPermission(
                warp.getPermission()
        );
    }

    public static boolean canSee(
            CommandSender sender,
            Warp warp
    ) {
        if (!canUse(sender, warp)) {
            return false;
        }

        if (!warp.isHidden()) {
            return true;
        }

        return sender.hasPermission(
                "mwarps.admin.viewhidden"
        );
    }
}