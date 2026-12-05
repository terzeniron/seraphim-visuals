package com.example.seraphimvisuals.module.misc;

import com.example.seraphimvisuals.util.ClientProfile;
import com.example.seraphimvisuals.util.network.GlobalsConnection;
import com.example.seraphimvisuals.util.registry.GlobalsRegistry;
import net.minecraft.client.MinecraftClient;

public final class Globals {
    public static final String[] SERVER_URLS = new String[0];
    private static int urlIndex = 0;
    private static final long RECONNECT_MS = 10000L;
    private static final long PING_MS = 25000L;
    private static final GlobalsConnection connection = new GlobalsConnection();
    private static long lastReconnectAttemptMs;
    private static long lastPingMs;
    private static boolean initialized = false;
    private static String lastSentName = "";

    private Globals() {
    }

    public static boolean shouldShowIcon() {
        return true;
    }

    public static String getDisplayName(MinecraftClient mc) {
        String profileName = ClientProfile.getUsername();
        if (profileName != null && !profileName.isBlank() && !profileName.equalsIgnoreCase("User")) {
            return profileName.trim();
        }

        if (mc != null && mc.player != null) {
            String playerName;
            if (mc.player.getGameProfile() != null && mc.player.getGameProfile().name() != null && !(playerName = mc.player.getGameProfile().name()).isBlank()) {
                return playerName.trim();
            }

            if (mc.player.getName() != null && !(playerName = mc.player.getName().getString()).isBlank()) {
                return playerName.trim();
            }
        }

        String sessionName;
        return mc != null && mc.getSession() != null && (sessionName = mc.getSession().getUsername()) != null && !sessionName.isBlank()
            ? sessionName.trim()
            : "User";
    }

    public static void init() {
        if (!initialized) {
            initialized = true;
            MinecraftClient mc = MinecraftClient.getInstance();
            String displayName = getDisplayName(mc);
            lastSentName = displayName;
            GlobalsRegistry.clear();
            GlobalsRegistry.add(displayName);
        }
    }

    public static void rotateUrl() {
    }

    public static void onAccountChanged(String newName) {
        if (newName != null && !newName.isBlank()) {
            String name = newName.trim();
            lastSentName = name;
            GlobalsRegistry.add(name);
        }
    }

    public static void tick() {
        MinecraftClient mc = MinecraftClient.getInstance();
        String displayName = getDisplayName(mc);
        GlobalsRegistry.add(displayName);
    }
}
