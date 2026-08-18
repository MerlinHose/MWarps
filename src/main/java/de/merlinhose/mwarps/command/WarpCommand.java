package de.merlinhose.mwarps.command;

import de.merlinhose.mwarps.MWarps;
import de.merlinhose.mwarps.teleport.TeleportManager;
import de.merlinhose.mwarps.util.ConfigValidator;
import de.merlinhose.mwarps.util.MessageFormatter;
import de.merlinhose.mwarps.warp.Warp;
import de.merlinhose.mwarps.warp.WarpAccess;
import de.merlinhose.mwarps.warp.WarpManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class WarpCommand implements TabExecutor {

    private final MWarps plugin;
    private final WarpManager warpManager;
    private final TeleportManager teleportManager;

    public WarpCommand(
            MWarps plugin,
            WarpManager warpManager,
            TeleportManager teleportManager
    ) {
        this.plugin = plugin;
        this.warpManager = warpManager;
        this.teleportManager = teleportManager;
    }

    @Override
    public boolean onCommand(
            @NotNull CommandSender sender,
            @NotNull Command command,
            @NotNull String label,
            @NotNull String[] args
    ) {
        if (args.length == 0) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /warp <name> [player]"
                    )
            );
            return true;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            return handleReload(
                    sender,
                    args
            );
        }

        if (args[0].equalsIgnoreCase("info")) {
            return handleInfo(
                    sender,
                    args
            );
        }

        if (args[0].equalsIgnoreCase("edit")) {
            return handleEdit(
                    sender,
                    args
            );
        }

        if (args[0].equalsIgnoreCase("rename")) {
            return handleRename(
                    sender,
                    args
            );
        }

        if (args[0].equalsIgnoreCase("move")) {
            return handleMove(
                    sender,
                    args
            );
        }

        if (args.length == 1) {
            return handleSelfTeleport(
                    sender,
                    args[0]
            );
        }

        if (args.length == 2) {
            return handleOtherTeleport(
                    sender,
                    args[0],
                    args[1]
            );
        }

        sender.sendMessage(
                MessageFormatter.parse(
                        "<red>Benutzung: /warp <name> [player]"
                )
        );

        return true;
    }

    private boolean handleReload(
            CommandSender sender,
            String[] args
    ) {
        if (!sender.hasPermission(
                "mwarps.admin.reload"
        )) {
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
                            "<red>Benutzung: /warp reload"
                    )
            );
            return true;
        }

        teleportManager.resetForReload();

        plugin.reloadConfig();

        ConfigValidator.validate(
                plugin
        );

        warpManager.loadWarps();

        sender.sendMessage(
                MessageFormatter.parse(
                        "<green>MWarps wurde neu geladen."
                )
        );

        return true;
    }

    private boolean handleInfo(
            CommandSender sender,
            String[] args
    ) {
        if (!sender.hasPermission(
                "mwarps.admin.info"
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length != 2) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /warp info <name>"
                    )
            );
            return true;
        }

        Warp warp =
                warpManager.getWarp(
                        args[1]
                );

        if (warp == null) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + args[1]
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        String delay =
                warp.getTeleportDelaySeconds() == null
                        ? "global"
                        : warp.getTeleportDelaySeconds()
                          + "s";

        String cooldown =
                warp.getCooldownSeconds() == null
                        ? "global"
                        : warp.getCooldownSeconds()
                          + "s";

        String permission =
                warp.hasPermissionRequirement()
                        ? warp.getPermission()
                        : "keine";

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gold><bold>Warp: <yellow>"
                                + warp.getName()
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Displayname: <white>"
                                + warp.getDisplayName()
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Beschreibung: <white>"
                                + (
                                warp.getDescription().isBlank()
                                        ? "-"
                                        : warp.getDescription()
                        )
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Icon: <white>"
                                + warp.getIcon().name()
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Permission: <white>"
                                + permission
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Hidden: <white>"
                                + warp.isHidden()
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Delay: <white>"
                                + delay
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Cooldown: <white>"
                                + cooldown
                )
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<gray>Sortierung: <white>"
                                + warp.getSortOrder()
                )
        );

        return true;
    }

    private boolean handleEdit(
            CommandSender sender,
            String[] args
    ) {
        if (!sender.hasPermission(
                "mwarps.admin.edit"
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length < 4) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /warp edit <warp> <setting> <value>"
                    )
            );
            return true;
        }

        Warp warp =
                warpManager.getWarp(
                        args[1]
                );

        if (warp == null) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Warp <gold>"
                                    + args[1]
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        String setting =
                args[2].toLowerCase(
                        Locale.ROOT
                );

        switch (setting) {
            case "permission" -> {
                String value = args[3];

                if (value.equalsIgnoreCase("none")
                        || value.equalsIgnoreCase("default")) {
                    warp.setPermission("");

                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<green>Warp-Permission entfernt."
                            )
                    );
                } else {
                    warp.setPermission(value);

                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<green>Warp-Permission: <yellow>"
                                            + value
                            )
                    );
                }
            }

            case "delay" -> {
                if (args[3].equalsIgnoreCase("default")) {
                    warp.setTeleportDelaySeconds(
                            null
                    );

                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<green>Warp benutzt jetzt den globalen Delay."
                            )
                    );

                    break;
                }

                Integer value =
                        parseNonNegativeInteger(
                                args[3]
                        );

                if (value == null) {
                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<red>Der Delay muss eine Zahl >= 0 oder 'default' sein."
                            )
                    );
                    return true;
                }

                warp.setTeleportDelaySeconds(
                        value
                );

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Warp-Delay: <yellow>"
                                        + value
                                        + " Sekunden"
                        )
                );
            }

            case "cooldown" -> {
                if (args[3].equalsIgnoreCase("default")) {
                    warp.setCooldownSeconds(
                            null
                    );

                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<green>Warp benutzt jetzt den globalen Cooldown."
                            )
                    );

                    break;
                }

                Integer value =
                        parseNonNegativeInteger(
                                args[3]
                        );

                if (value == null) {
                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<red>Der Cooldown muss eine Zahl >= 0 oder 'default' sein."
                            )
                    );
                    return true;
                }

                warp.setCooldownSeconds(
                        value
                );

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Warp-Cooldown: <yellow>"
                                        + value
                                        + " Sekunden"
                        )
                );
            }

            case "hidden" -> {
                if (!args[3].equalsIgnoreCase("true")
                        && !args[3].equalsIgnoreCase("false")) {
                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<red>Benutze true oder false."
                            )
                    );
                    return true;
                }

                boolean hidden =
                        Boolean.parseBoolean(
                                args[3]
                        );

                warp.setHidden(hidden);

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Hidden: <yellow>"
                                        + hidden
                        )
                );
            }

            case "icon" -> {
                Material material =
                        Material.matchMaterial(
                                args[3]
                        );

                if (material == null
                        || !material.isItem()) {
                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<red>Dieses Material kann nicht als Icon benutzt werden."
                            )
                    );
                    return true;
                }

                warp.setIcon(material);

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Warp-Icon: <yellow>"
                                        + material.name()
                        )
                );
            }

            case "displayname" -> {
                String value =
                        joinArguments(
                                args,
                                3
                        );

                if (value.equalsIgnoreCase("default")) {
                    warp.setDisplayName(
                            warp.getName()
                    );
                } else {
                    warp.setDisplayName(
                            value
                    );
                }

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Displayname: <yellow>"
                                        + warp.getDisplayName()
                        )
                );
            }

            case "description" -> {
                String value =
                        joinArguments(
                                args,
                                3
                        );

                if (value.equalsIgnoreCase("none")) {
                    value = "";
                }

                warp.setDescription(
                        value
                );

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Beschreibung aktualisiert."
                        )
                );
            }

            case "sort" -> {
                Integer value =
                        parseInteger(
                                args[3]
                        );

                if (value == null) {
                    sender.sendMessage(
                            MessageFormatter.parse(
                                    "<red>Die Sortierung muss eine ganze Zahl sein."
                            )
                    );
                    return true;
                }

                warp.setSortOrder(
                        value
                );

                sender.sendMessage(
                        MessageFormatter.parse(
                                "<green>Sortierung: <yellow>"
                                        + value
                        )
                );
            }

            default -> {
                sender.sendMessage(
                        MessageFormatter.parse(
                                "<red>Unbekannte Einstellung."
                        )
                );

                return true;
            }
        }

        warpManager.saveWarps();

        return true;
    }

    private boolean handleRename(
            CommandSender sender,
            String[] args
    ) {
        if (!sender.hasPermission(
                "mwarps.admin.rename"
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length != 3) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /warp rename <alt> <neu>"
                    )
            );
            return true;
        }

        String oldName = args[1];
        String newName = args[2];

        if (!warpManager.warpExists(
                oldName
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + oldName
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        if (!warpManager.isValidWarpName(
                newName
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp-Name darf nur Buchstaben, Zahlen, _ und - enthalten und maximal 32 Zeichen lang sein."
                    )
            );
            return true;
        }

        if (warpManager.isReservedName(
                newName
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dieser Warp-Name ist reserviert."
                    )
            );
            return true;
        }

        if (!oldName.equalsIgnoreCase(newName)
                && warpManager.warpExists(newName)) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + newName
                                    + " <red>existiert bereits."
                    )
            );
            return true;
        }

        if (!warpManager.renameWarp(
                oldName,
                newName
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp konnte nicht umbenannt werden."
                    )
            );
            return true;
        }

        sender.sendMessage(
                MessageFormatter.parse(
                        "<green>Warp <gold>"
                                + oldName
                                + " <green>wurde zu <gold>"
                                + newName
                                + " <green>umbenannt."
                )
        );

        return true;
    }

    private boolean handleMove(
            CommandSender sender,
            String[] args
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
                "mwarps.admin.move"
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        if (args.length != 2) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Benutzung: /warp move <name>"
                    )
            );
            return true;
        }

        String name = args[1];

        if (!warpManager.moveWarp(
                name,
                player.getLocation()
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + name
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        player.sendMessage(
                MessageFormatter.parse(
                        "<green>Die Position von <gold>"
                                + name
                                + " <green>wurde aktualisiert."
                )
        );

        return true;
    }

    private boolean handleSelfTeleport(
            CommandSender sender,
            String warpName
    ) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Von der Konsole musst du einen Spieler angeben."
                    )
            );
            return true;
        }

        if (!player.hasPermission(
                "mwarps.warp"
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        Warp warp =
                warpManager.getWarp(
                        warpName
                );

        if (warp == null) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + warpName
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        if (!WarpAccess.canUse(
                player,
                warp
        )) {
            player.sendMessage(
                    MessageFormatter.parse(
                            "<red>Du hast keine Berechtigung für diesen Warp."
                    )
            );
            return true;
        }

        teleportManager.requestTeleport(
                player,
                warp
        );

        return true;
    }

    private boolean handleOtherTeleport(
            CommandSender sender,
            String warpName,
            String playerName
    ) {
        if (!sender.hasPermission(
                "mwarps.warp.others"
        )) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Dafür hast du keine Berechtigung."
                    )
            );
            return true;
        }

        Warp warp =
                warpManager.getWarp(
                        warpName
                );

        if (warp == null) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Warp <gold>"
                                    + warpName
                                    + " <red>existiert nicht."
                    )
            );
            return true;
        }

        Player target =
                Bukkit.getPlayerExact(
                        playerName
                );

        if (target == null) {
            sender.sendMessage(
                    MessageFormatter.parse(
                            "<red>Der Spieler <gold>"
                                    + playerName
                                    + " <red>ist nicht online."
                    )
            );
            return true;
        }

        teleportManager.requestTeleport(
                target,
                warp
        );

        sender.sendMessage(
                MessageFormatter.parse(
                        "<green>Teleport für <gold>"
                                + target.getName()
                                + " <green>zu <gold>"
                                + warp.getName()
                                + " <green>gestartet."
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
        List<String> suggestions =
                new ArrayList<>();

        if (args.length == 1) {
            if (sender.hasPermission(
                    "mwarps.warp"
            )) {
                warpManager.getSortedWarps()
                        .stream()
                        .filter(
                                warp -> WarpAccess.canSee(
                                        sender,
                                        warp
                                )
                        )
                        .map(Warp::getName)
                        .forEach(
                                suggestions::add
                        );
            }

            if (sender.hasPermission(
                    "mwarps.admin.info"
            )) {
                suggestions.add("info");
            }

            if (sender.hasPermission(
                    "mwarps.admin.edit"
            )) {
                suggestions.add("edit");
            }

            if (sender.hasPermission(
                    "mwarps.admin.reload"
            )) {
                suggestions.add("reload");
            }

            if (sender.hasPermission(
                    "mwarps.admin.rename"
            )) {
                suggestions.add("rename");
            }

            if (sender.hasPermission(
                    "mwarps.admin.move"
            )) {
                suggestions.add("move");
            }

            return filterSuggestions(
                    suggestions,
                    args[0]
            );
        }

        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("info")) {
                if (!sender.hasPermission(
                        "mwarps.admin.info"
                )) {
                    return List.of();
                }

                return filterSuggestions(
                        getWarpNames(),
                        args[1]
                );
            }

            if (args[0].equalsIgnoreCase("edit")) {
                if (!sender.hasPermission(
                        "mwarps.admin.edit"
                )) {
                    return List.of();
                }

                return filterSuggestions(
                        getWarpNames(),
                        args[1]
                );
            }

            if (args[0].equalsIgnoreCase("rename")) {
                if (!sender.hasPermission(
                        "mwarps.admin.rename"
                )) {
                    return List.of();
                }

                return filterSuggestions(
                        getWarpNames(),
                        args[1]
                );
            }

            if (args[0].equalsIgnoreCase("move")) {
                if (!sender.hasPermission(
                        "mwarps.admin.move"
                )) {
                    return List.of();
                }

                return filterSuggestions(
                        getWarpNames(),
                        args[1]
                );
            }

            if (args[0].equalsIgnoreCase("reload")) {
                return List.of();
            }

            if (!sender.hasPermission(
                    "mwarps.warp.others"
            )) {
                return List.of();
            }

            if (!warpManager.warpExists(
                    args[0]
            )) {
                return List.of();
            }

            Bukkit.getOnlinePlayers()
                    .stream()
                    .map(Player::getName)
                    .forEach(
                            suggestions::add
                    );

            return filterSuggestions(
                    suggestions,
                    args[1]
            );
        }

        if (args.length == 3
                && args[0].equalsIgnoreCase("edit")
                && sender.hasPermission(
                "mwarps.admin.edit"
        )) {
            return filterSuggestions(
                    List.of(
                            "permission",
                            "delay",
                            "cooldown",
                            "hidden",
                            "icon",
                            "displayname",
                            "description",
                            "sort"
                    ),
                    args[2]
            );
        }

        if (args.length == 4
                && args[0].equalsIgnoreCase("edit")
                && sender.hasPermission(
                "mwarps.admin.edit"
        )) {
            String setting =
                    args[2].toLowerCase(
                            Locale.ROOT
                    );

            return switch (setting) {
                case "hidden" ->
                        filterSuggestions(
                                List.of(
                                        "true",
                                        "false"
                                ),
                                args[3]
                        );

                case "delay", "cooldown" ->
                        filterSuggestions(
                                List.of(
                                        "default",
                                        "0",
                                        "1",
                                        "3",
                                        "5",
                                        "10",
                                        "30"
                                ),
                                args[3]
                        );

                case "permission" ->
                        filterSuggestions(
                                List.of("none"),
                                args[3]
                        );

                case "icon" ->
                        filterSuggestions(
                                Arrays.stream(
                                                Material.values()
                                        )
                                        .filter(
                                                Material::isItem
                                        )
                                        .map(
                                                Material::name
                                        )
                                        .toList(),
                                args[3]
                        );

                case "displayname" ->
                        filterSuggestions(
                                List.of("default"),
                                args[3]
                        );

                case "description" ->
                        filterSuggestions(
                                List.of("none"),
                                args[3]
                        );

                case "sort" ->
                        filterSuggestions(
                                List.of(
                                        "0",
                                        "10",
                                        "20",
                                        "30",
                                        "40",
                                        "50"
                                ),
                                args[3]
                        );

                default -> List.of();
            };
        }

        return List.of();
    }

    private List<String> getWarpNames() {
        return warpManager.getSortedWarps()
                .stream()
                .map(Warp::getName)
                .toList();
    }

    private Integer parseNonNegativeInteger(
            String input
    ) {
        try {
            int value =
                    Integer.parseInt(input);

            return value < 0
                    ? null
                    : value;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Integer parseInteger(
            String input
    ) {
        try {
            return Integer.parseInt(
                    input
            );
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String joinArguments(
            String[] args,
            int start
    ) {
        StringBuilder builder =
                new StringBuilder();

        for (int i = start;
             i < args.length;
             i++) {
            if (i > start) {
                builder.append(" ");
            }

            builder.append(
                    args[i]
            );
        }

        return builder.toString();
    }

    private List<String> filterSuggestions(
            List<String> suggestions,
            String input
    ) {
        String lowerInput =
                input.toLowerCase(
                        Locale.ROOT
                );

        return suggestions.stream()
                .filter(
                        suggestion -> suggestion
                                .toLowerCase(
                                        Locale.ROOT
                                )
                                .startsWith(
                                        lowerInput
                                )
                )
                .distinct()
                .toList();
    }
}