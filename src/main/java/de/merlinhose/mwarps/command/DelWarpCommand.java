package de.merlinhose.mwarps.command;

import de.merlinhose.mwarps.warp.Warp;
import de.merlinhose.mwarps.warp.WarpManager;
import de.merlinhose.mwarps.util.MessageFormatter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DelWarpCommand implements TabExecutor {

    private final WarpManager warpManager;

    public DelWarpCommand(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission("mwarps.admin.delwarp")) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /delwarp <name>"
                    )
            );
            return true;
        }

        String name = args[0];

        if (!warpManager.deleteWarp(name)) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + name
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        sender.sendMessage(
                MessageFormatter.parse(
                        "<green>Warp <gold>"
                                + name
                                + " <green>wurde gelöscht."
                )
        );

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission("mwarps.admin.delwarp")) {
            return List.of();
        }

        if (args.length != 1) {
            return List.of();
        }

        String input = args[0].toLowerCase();

        return warpManager.getWarps()
                .stream()
                .map(Warp::getName)
                .filter(
                        name -> name.toLowerCase()
                                .startsWith(input)
                )
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}