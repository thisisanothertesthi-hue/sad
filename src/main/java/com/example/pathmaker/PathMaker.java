package com.example.pathmaker;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class PathMaker extends JavaPlugin {

    private static PathMaker instance;
    private PathSessionManager sessionManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        this.sessionManager = new PathSessionManager(this);

        PluginCommand command = getCommand("pathmaker");
        if (command == null) {
            throw new IllegalStateException("Command 'pathmaker' is missing from plugin.yml");
        }

        PathCommand executor = new PathCommand(sessionManager);
        command.setExecutor(executor);
        command.setTabCompleter(executor);

        getServer().getPluginManager().registerEvents(new ChatCaptureListener(sessionManager), this);
        ProtocolCaptureListener.register(this, sessionManager);

        getLogger().info("PathMaker enabled.");
    }

    @Override
    public void onDisable() {
        if (sessionManager != null) {
            sessionManager.clearAll();
        }
    }

    public static PathMaker getInstance() {
        return instance;
    }
}
