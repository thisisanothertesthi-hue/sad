package com.example.pathmaker;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.*;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public final class ProtocolCaptureListener {

    private ProtocolCaptureListener() {
    }

    public static void register(PathMaker plugin, PathSessionManager sessionManager) {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(
                plugin,
                ListenerPriority.MONITOR,
                PacketType.Play.Server.SYSTEM_CHAT,
                PacketType.Play.Server.CHAT
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                UUID playerId = event.getPlayer().getUniqueId();
                if (!sessionManager.isRecording(playerId)) {
                    return;
                }

                extractPacketPoint(event.getPacket()).ifPresent(point -> sessionManager.appendIfRecording(playerId, point));
            }
        });
    }

    private static Optional<CoordinatePoint> extractPacketPoint(PacketContainer packet) {
        List<WrappedChatComponent> chatComponents = packet.getChatComponents().getValues();
        for (WrappedChatComponent wrapped : chatComponents) {
            if (wrapped == null) {
                continue;
            }
            Optional<CoordinatePoint> point = CoordinateExtractor.fromString(wrapped.getJson());
            if (point.isPresent()) {
                return point;
            }
            try {
                Component component = GsonComponentSerializer.gson().deserialize(wrapped.getJson());
                point = CoordinateExtractor.fromComponent(component);
                if (point.isPresent()) {
                    return point;
                }
            } catch (Exception ignored) {
            }
        }

        List<String> strings = packet.getStrings().getValues();
        for (String value : strings) {
            Optional<CoordinatePoint> point = CoordinateExtractor.fromString(value);
            if (point.isPresent()) {
                return point;
            }
        }

        return Optional.empty();
    }
}
