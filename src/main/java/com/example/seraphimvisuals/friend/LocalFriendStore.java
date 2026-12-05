package com.example.seraphimvisuals.friend;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraft.client.MinecraftClient;

/**
 * Disk persistence for the restored friends system.
 *
 * <p>Replaces the original {@code ConfigApi} actions 90/91: the original client sent
 * {@code data.friends} / {@code payload} through a native bridge, whose address was not part of
 * the recovered sources. Here the same data is kept in a local file next to the other
 * SeraphimVisuals data: {@code <runDirectory>/SeraphimVisuals/friends.json}.</p>
 */
public final class LocalFriendStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private LocalFriendStore() {
    }

    private static Path file() {
        return MinecraftClient.getInstance().runDirectory.toPath()
                .resolve("SeraphimVisuals")
                .resolve("friends.json");
    }

    /** Reads the friend array. Missing/corrupt files yield an empty array, never an exception. */
    public static JsonArray load() {
        Path path = file();
        if (!Files.isRegularFile(path)) {
            return new JsonArray();
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement parsed = JsonParser.parseReader(reader);
            if (parsed.isJsonArray()) {
                return parsed.getAsJsonArray();
            }
            if (parsed.isJsonObject()) {
                JsonObject object = parsed.getAsJsonObject();
                // Envelope used by the original OfflineFriendStore: data.friends
                if (object.has("data") && object.get("data").isJsonObject()) {
                    JsonObject data = object.getAsJsonObject("data");
                    if (data.has("friends") && data.get("friends").isJsonArray()) {
                        return data.getAsJsonArray("friends");
                    }
                }
                // Legacy ClientConfigData copy: top-level "friends" array
                if (object.has("friends") && object.get("friends").isJsonArray()) {
                    return object.getAsJsonArray("friends");
                }
            }
        } catch (Exception ignored) {
            // The original load path swallowed errors too.
        }
        return new JsonArray();
    }

    /** Atomically writes the friend array, mirroring ConfigManager's save strategy. */
    public static boolean save(JsonArray friends) {
        try {
            Path path = file();
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path tmp = path.resolveSibling(path.getFileName().toString() + ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                GSON.toJson(friends, writer);
            }
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicFailure) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }
}
