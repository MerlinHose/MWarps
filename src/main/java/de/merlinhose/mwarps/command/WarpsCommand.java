package de.merlinhose.mwarps.command;

import de.merlinhose.mwarps.gui.WarpGuiManager;
import de.merlinhose.mwarps.util.MessageFormatter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class WarpsCommand implements TabExecutor {

    private final WarpGuiManager warpGuiManager;

    public WarpsCommand(
            WarpGuiManager warpGuiManager
    ) {
        this.warpGuiManager = warpGuiManager;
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

        if (!player.hasPermission("mwarps.list")) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length != 0) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /warps"
                    )
            );
            return true;
        }

        warpGuiManager.open(player);

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String alias,
            @NotNull String[] args
    ) {
        return List.of();
    }
}