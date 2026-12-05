package com.example.seraphimvisuals.util.network;

import com.example.seraphimvisuals.module.misc.Globals;
import com.example.seraphimvisuals.util.registry.GlobalsRegistry;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.net.http.HttpClient.Version;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.MinecraftClient;

public final class GlobalsConnection {
    static final HttpClient HTTP = HttpClient.newBuilder().version(Version.HTTP_1_1).build();
    final AtomicReference<WebSocket> socketRef = new AtomicReference<>();
    volatile boolean connecting;
    volatile String pendingUrl;
    volatile String pendingName;

    public void connect(String urlString, String displayName) {
        this.pendingUrl = "";
        String name = displayName == null ? "" : displayName.trim();
        this.pendingName = name.isEmpty() ? "User" : name;
        this.connecting = false;
    }

    public void sendHello(String name) {
        String n = name == null ? "" : name.trim();
        this.pendingName = n.isEmpty() ? "User" : n;
    }

    static void sendHello(WebSocket ws, String name) {
    }

    static void handleIncomingJson(String raw) {
        try {
            JsonElement el = JsonParser.parseString(raw);
            if (!el.isJsonObject()) {
                return;
            }

            JsonObject o = el.getAsJsonObject();
            String type = o.has("type") ? o.get("type").getAsString() : "";
            if ("globals_sync".equals(type) || "sync".equals(type)) {
                applySync(o);
            }
        } catch (Exception var4) {
        }
    }

    static void applySync(JsonObject o) {
        List<String> list = new ArrayList<>();
        if (o.has("players") && o.get("players").isJsonArray()) {
            JsonArray arr = o.getAsJsonArray("players");

            for (int i = 0; i < arr.size(); i++) {
                if (arr.get(i).isJsonPrimitive()) {
                    list.add(arr.get(i).getAsString());
                }
            }
        } else if (o.has("names") && o.get("names").isJsonArray()) {
            JsonArray arr = o.getAsJsonArray("names");

            for (int ix = 0; ix < arr.size(); ix++) {
                if (arr.get(ix).isJsonPrimitive()) {
                    list.add(arr.get(ix).getAsString());
                }
            }
        }

        GlobalsRegistry.replaceAll(list);
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null) {
            String current = Globals.getDisplayName(mc);
            GlobalsRegistry.add(current);
        }
    }

    public void disconnect() {
        WebSocket ws = this.socketRef.getAndSet(null);
        if (ws != null) {
            try {
                ws.sendClose(1000, "disconnect");
            } catch (Exception var3) {
            }
        }

        this.connecting = false;
        GlobalsRegistry.clear();
    }

    public void sendPing() {
        WebSocket ws = this.socketRef.get();
        if (ws != null) {
            JsonObject o = new JsonObject();
            o.addProperty("type", "ping");

            try {
                ws.sendText(o.toString(), true);
            } catch (Exception var4) {
            }
        }
    }

    public boolean isConnected() {
        return this.socketRef.get() != null;
    }

    public boolean isConnecting() {
        return this.connecting;
    }
}
