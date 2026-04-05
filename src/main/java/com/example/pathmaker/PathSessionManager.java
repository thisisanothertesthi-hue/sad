package com.example.pathmaker;

import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class PathSessionManager {

    private static final String SAFE_NAME_REGEX = "[A-Za-z0-9_-]+";

    private final JavaPlugin plugin;
    private final Map<UUID, RecordingSession> sessions = new ConcurrentHashMap<>();

    public PathSessionManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public String start(Player player, String pathName) {
        validatePathName(pathName);
        sessions.put(player.getUniqueId(), new RecordingSession(pathName));
        return "Started recording path '" + pathName + "'. Use /coords to add points.";
    }

    public String stop(Player player) {
        RecordingSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return "You do not have an active path.";
        }
        session.setRecording(false);
        return "Stopped recording '" + session.getPathName() + "'. Use /pathmaker create " + session.getPathName() + " to save it.";
    }

    public String resume(Player player) {
        RecordingSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return "You do not have an active path.";
        }
        session.setRecording(true);
        return "Resumed recording '" + session.getPathName() + "'.";
    }

    public String create(Player player, String requestedName) throws IOException {
        validatePathName(requestedName);
        RecordingSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return "You do not have a path to save.";
        }
        if (!session.getPathName().equalsIgnoreCase(requestedName)) {
            return "Active path is '" + session.getPathName() + "'. Save it with that name or start a new one.";
        }
        if (session.getPoints().isEmpty()) {
            return "No coordinates recorded for '" + session.getPathName() + "'.";
        }

        Path folder = plugin.getDataFolder().toPath().resolve("paths");
        Files.createDirectories(folder);
        Path file = folder.resolve(requestedName + ".txt");
        String content = formatExact(session.getPoints());
        Files.writeString(file, content, StandardCharsets.UTF_8);

        sessions.remove(player.getUniqueId());
        return "Saved '" + requestedName + "' to " + file.getFileName() + ".";
    }

    public String cancel(Player player) {
        RecordingSession removed = sessions.remove(player.getUniqueId());
        if (removed == null) {
            return "You do not have an active path.";
        }
        return "Cancelled '" + removed.getPathName() + "'.";
    }

    public Optional<String> status(Player player) {
        RecordingSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            return Optional.empty();
        }
        return Optional.of("Path '" + session.getPathName() + "' | recording=" + session.isRecording() + " | points=" + session.getPoints().size());
    }

    public boolean isRecording(UUID uuid) {
        RecordingSession session = sessions.get(uuid);
        return session != null && session.isRecording();
    }

    public void appendIfRecording(UUID uuid, CoordinatePoint point) {
        RecordingSession session = sessions.get(uuid);
        if (session == null || !session.isRecording()) {
            return;
        }
        session.getPoints().add(point);
    }

    public void clearAll() {
        sessions.clear();
    }

    private static void validatePathName(String pathName) {
        if (pathName == null || pathName.isBlank()) {
            throw new IllegalArgumentException("Path name cannot be empty.");
        }
        if (!pathName.matches(SAFE_NAME_REGEX)) {
            throw new IllegalArgumentException("Path name must match " + SAFE_NAME_REGEX);
        }
    }

    public static String formatExact(List<CoordinatePoint> points) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < points.size(); i++) {
            if (i > 0) {
                out.append(",");
            }
            out.append(points.get(i));
        }
        return out.toString();
    }

    private static final class RecordingSession {
        private final String pathName;
        private final List<CoordinatePoint> points = Collections.synchronizedList(new ArrayList<>());
        private volatile boolean recording = true;

        private RecordingSession(String pathName) {
            this.pathName = pathName;
        }

        public String getPathName() {
            return pathName;
        }

        public List<CoordinatePoint> getPoints() {
            return points;
        }

        public boolean isRecording() {
            return recording;
        }

        public void setRecording(boolean recording) {
            this.recording = recording;
        }
    }
}
