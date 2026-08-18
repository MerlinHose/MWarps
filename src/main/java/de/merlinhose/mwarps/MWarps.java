package de.merlinhose.mwarps;

import de.merlinhose.mwarps.command.DelWarpCommand;
import de.merlinhose.mwarps.command.SetWarpCommand;
import de.merlinhose.mwarps.command.WarpCommand;
import de.merlinhose.mwarps.command.WarpsCommand;
import de.merlinhose.mwarps.gui.WarpGuiManager;
import de.merlinhose.mwarps.listener.PlayerDamageListener;
import de.merlinhose.mwarps.listener.PlayerDeathListener;
import de.merlinhose.mwarps.listener.PlayerMoveListener;
import de.merlinhose.mwarps.listener.PlayerQuitListener;
import de.merlinhose.mwarps.listener.WarpGuiListener;
import de.merlinhose.mwarps.listener.WorldUnloadListener;
import de.merlinhose.mwarps.teleport.TeleportManager;
import de.merlinhose.mwarps.util.ConfigValidator;
import de.merlinhose.mwarps.warp.WarpManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.plugin.java.JavaPlugin;

public final class MWarps extends JavaPlugin {

    private WarpManager warpManager;
    private TeleportManager teleportManager;
    private WarpGuiManager warpGuiManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        ConfigValidator.validate(
                this
        );

        warpManager =
                new WarpManager(
                        this
                );

        warpManager.loadWarps();

        teleportManager =
                new TeleportManager(
                        this,
                        warpManager
                );

        warpGuiManager =
                new WarpGuiManager(
                        this,
                        warpManager
                );

        registerCommands();
        registerListeners();

        getLogger().info(
                "MWarps aktiviert. "
                        + warpManager.getWarps().size()
                        + " Warps geladen."
        );
    }

    private void registerCommands() {
        registerCommand(
                "warp",
                new WarpCommand(
                        this,
                        warpManager,
                        teleportManager
                )
        );

        registerCommand(
                "setwarp",
                new SetWarpCommand(
                        warpManager
                )
        );

        registerCommand(
                "delwarp",
                new DelWarpCommand(
                        warpManager
                )
        );

        registerCommand(
                "warps",
                new WarpsCommand(
                        warpGuiManager
                )
        );
    }

    private void registerCommand(
            String name,
            TabExecutor executor
    ) {
        PluginCommand command =
                getCommand(name);

        if (command == null) {
            throw new IllegalStateException(
                    "Command '"
                            + name
                            + "' fehlt in plugin.yml."
            );
        }

        command.setExecutor(
                executor
        );

        command.setTabCompleter(
                executor
        );
    }

    private void registerListeners() {
        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerMoveListener(
                                this,
                                teleportManager
                        ),
                        this
                );

        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerDamageListener(
                                this,
                                teleportManager
                        ),
                        this
                );

        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerDeathListener(
                                teleportManager
                        ),
                        this
                );

        getServer()
                .getPluginManager()
                .registerEvents(
                        new PlayerQuitListener(
                                teleportManager
                        ),
                        this
                );

        getServer()
                .getPluginManager()
                .registerEvents(
                        new WorldUnloadListener(
                                teleportManager
                        ),
                        this
                );

        getServer()
                .getPluginManager()
                .registerEvents(
                        new WarpGuiListener(
                                warpGuiManager,
                                warpManager,
                                teleportManager
                        ),
                        this
                );
    }

    @Override
    public void onDisable() {
        if (teleportManager != null) {
            teleportManager.shutdown();
        }

        if (warpManager != null) {
            warpManager.saveWarps();
        }
    }

    public WarpManager getWarpManager() {
        return warpManager;
    }

    public TeleportManager getTeleportManager() {
        return teleportManager;
    }

    public WarpGuiManager getWarpGuiManager() {
        return warpGuiManager;
    }
}