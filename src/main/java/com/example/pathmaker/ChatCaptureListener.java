package com.example.pathmaker;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public final class ChatCaptureListener implements Listener {

    private final PathSessionManager sessionManager;

    public ChatCaptureListener(PathSessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAsyncChat(AsyncChatEvent event) {
        if (!sessionManager.isRecording(event.getPlayer().getUniqueId())) {
            return;
        }

        CoordinateExtractor.fromComponent(event.message())
                .ifPresent(point -> sessionManager.appendIfRecording(event.getPlayer().getUniqueId(), point));
    }
}
