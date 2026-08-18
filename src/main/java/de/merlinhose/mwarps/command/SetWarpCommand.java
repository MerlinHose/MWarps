package de.merlinhose.mwarps.command;

import de.merlinhose.mwarps.util.MessageFormatter;
import de.merlinhose.mwarps.warp.Warp;
import de.merlinhose.mwarps.warp.WarpManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

public class SetWarpCommand implements TabExecutor {

    private final WarpManager warpManager;

    public SetWarpCommand(
            WarpManager warpManager
    ) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dieser Command kann nur von Spielern benutzt werden."
                    )
            );
            return true;
        }

        if (!player.hasPermission(
                "mwarps.admin.setwarp"
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /setwarp <name>"
                    )
            );
            return true;
        }

        String name = args[0];

        if (!warpManager.isValidWarpName(
                name
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp-Name darf nur Buchstaben, Zahlen, _ und - enthalten und maximal 32 Zeichen lang sein."
                    )
            );
            return true;
        }

        if (warpManager.isReservedName(
                name
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dieser Warp-Name ist reserviert."
                    )
            );
            return true;
        }

        boolean created =
                warpManager.createWarp(
                        name,
                        player.getLocation()
                );

        if (created) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<green>Warp <gold>"
                                    + name
                                    + " <green>wurde erstellt."
                    )
            );
        } else {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<yellow>Warp <gold>"
                                    + name
                                    + " <yellow>wurde aktualisiert."
                    )
            );
        }

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        if (!sender.hasPermission(
                "mwarps.admin.setwarp"
        )) {
            return List.of();
        }

        if (args.length != 1) {
            return List.of();
        }

        String input =
                args[0].toLowerCase(
                        Locale.ROOT
                );

        return warpManager.getSortedWarps()
                .stream()
                .map(Warp::getName)
                .filter(
                        name -> name
                                .toLowerCase(Locale.ROOT)
                                .startsWith(input)
                )
                .toList();
    }
}