package com.example.seraphimvisuals.cosmetics;

import com.example.seraphimvisuals.emotions.EmotionWheelManager;
import com.example.seraphimvisuals.module.ModuleManager;
import com.example.seraphimvisuals.module.render.JumpCircle;
import com.example.seraphimvisuals.util.ClientProfile;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

public final class CosmeticsNetworkClient {
    public static final CosmeticsNetworkClient INSTANCE = new CosmeticsNetworkClient();

    // Configure these for your deployment.
    public static final String COSMETICS_CDN_URL =
        "https://cdn.jsdelivr.net/gh/terzeniron/seraphim-cosmetics-db@main/cosmetics.json";
    public static final String COSMETICS_WORKER_URL =
        "https://seraphim-cosmetics.terzenikbobas.workers.dev/set-cosmetic";

    private static final long FETCH_INTERVAL_MS = 4L * 60L * 1000L;
    private static final long RETRY_INTERVAL_MS = 30L * 1000L;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(10))
        .followRedirects(HttpClient.Redirect.NORMAL)
        .build();

    private final AtomicBoolean fetchInFlight = new AtomicBoolean(false);
    private final AtomicBoolean postInFlight = new AtomicBoolean(false);
    private final Map<String, String> pendingEquips = new ConcurrentHashMap<>();
    private volatile String secretKey = "";
    private volatile long lastFetchMs = 0L;
    private volatile long lastPostMs = 0L;
    private volatile boolean dirty = false;

    private CosmeticsNetworkClient() {
    }

    public void init() {
        ensureIdentityLoaded();
        queueCurrentEquipped();
        fetchRemoteAsync(true);
        postEquippedAsync();
    }

    public void tick() {
        ensureIdentityLoaded();
        long now = System.currentTimeMillis();
        if (now - lastFetchMs >= FETCH_INTERVAL_MS) {
            fetchRemoteAsync(false);
        }
        if (dirty && !pendingEquips.isEmpty() && now - lastPostMs >= RETRY_INTERVAL_MS) {
            postEquippedAsync();
        }
    }

    public synchronized void connect() {
        fetchRemoteAsync(true);
    }

    public void sendHello() {
        ensureIdentityLoaded();
        fetchRemoteAsync(true);
        queueCurrentEquipped();
        postEquippedAsync();
    }

    public void requestSync() {
        fetchRemoteAsync(true);
    }

    public void sendEmotion(String emotionId) {
        // Remote emotion sync is unavailable in the CDN/Worker cosmetics backend.
        // Local emotion playback is handled by EmotionWheelManager.
    }

    public void sendEquip(String category, String cosmeticId) {
        if (category == null || category.isEmpty()) {
            return;
        }
        String normalizedCategory = normalizeCategory(category);
        if (normalizedCategory.isEmpty()) {
            return;
        }
        pendingEquips.put(normalizedCategory, cosmeticId == null ? "" : cosmeticId.trim());
        dirty = true;
        postEquippedAsync();
    }

    public void sendJumpCircle(Vec3d position, JsonObject style) {
        // Remote jump circle sync is unavailable in the CDN/Worker cosmetics backend.
    }

    public String getPlayerName() {
        String profileName = ClientProfile.getUsername();
        if (profileName != null && !profileName.isBlank() && !"User".equalsIgnoreCase(profileName)) {
            return profileName.trim();
        }

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null) {
            if (mc.player.getGameProfile() != null && mc.player.getGameProfile().name() != null) {
                String name = mc.player.getGameProfile().name();
                if (!name.isBlank()) {
                    return name.trim();
                }
            }
            if (mc.player.getName() != null) {
                String name = mc.player.getName().getString();
                if (!name.isBlank()) {
                    return name.trim();
                }
            }
        }

        if (mc != null && mc.getSession() != null && mc.getSession().getUsername() != null
            && !mc.getSession().getUsername().isBlank()) {
            return mc.getSession().getUsername().trim();
        }
        return "User";
    }

    private void queueCurrentEquipped() {
        for (Map.Entry<String, CosmeticItem> entry : CosmeticsManager.INSTANCE.getEquippedMap().entrySet()) {
            String category = normalizeCategory(entry.getKey());
            if (category.isEmpty()) {
                continue;
            }
            CosmeticItem item = entry.getValue();
            pendingEquips.put(category, item == null ? "" : item.getId());
        }
        if (!pendingEquips.isEmpty()) {
            dirty = true;
        }
    }

    private void fetchRemoteAsync(boolean force) {
        long now = System.currentTimeMillis();
        if (!force && now - lastFetchMs < RETRY_INTERVAL_MS) {
            return;
        }
        if (isBlank(COSMETICS_CDN_URL) || COSMETICS_CDN_URL.contains("REPLACE_OWNER")) {
            return;
        }
        if (!fetchInFlight.compareAndSet(false, true)) {
            return;
        }
        lastFetchMs = now;

        CompletableFuture.runAsync(() -> {
            try {
                String url = withCacheBust(COSMETICS_CDN_URL);
                HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .GET()
                    .build();
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    return;
                }
                Map<String, Map<String, String>> parsed = parseCosmeticsJson(response.body());
                if (parsed != null) {
                    MinecraftClient mc = MinecraftClient.getInstance();
                    if (mc != null) {
                        mc.execute(() -> CosmeticsManager.INSTANCE.setAllPlayerCosmetics(parsed));
                    } else {
                        CosmeticsManager.INSTANCE.setAllPlayerCosmetics(parsed);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                fetchInFlight.set(false);
            }
        });
    }

    private void postEquippedAsync() {
        if (isBlank(COSMETICS_WORKER_URL) || COSMETICS_WORKER_URL.contains("REPLACE_WORKER")) {
            return;
        }
        String name = getPlayerName();
        if (isBlank(name) || "User".equalsIgnoreCase(name)) {
            return;
        }
        ensureIdentityLoaded();
        if (isBlank(secretKey)) {
            return;
        }
        if (!postInFlight.compareAndSet(false, true)) {
            return;
        }
        lastPostMs = System.currentTimeMillis();

        Map<String, String> snapshot = new HashMap<>(pendingEquips);
        CompletableFuture.runAsync(() -> {
            try {
                JsonObject payload = new JsonObject();
                payload.addProperty("nick", name);
                payload.addProperty("secret", secretKey);
                payload.addProperty("name", name); // compatibility
                payload.addProperty("secret_key", secretKey); // compatibility

                for (Map.Entry<String, String> entry : snapshot.entrySet()) {
                    String category = normalizeCategory(entry.getKey());
                    String value = entry.getValue() == null ? "" : entry.getValue().trim();
                    if (category.isEmpty()) {
                        continue;
                    }
                    String wireKey = wireKey(category);
                    payload.addProperty(wireKey, value);
                    if ("hats".equals(category)) {
                        payload.addProperty("hat", value);
                    }
                }

                HttpRequest request = HttpRequest.newBuilder(URI.create(COSMETICS_WORKER_URL))
                    .timeout(Duration.ofSeconds(15))
                    .header("Content-Type", "application/json; charset=utf-8")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload), StandardCharsets.UTF_8))
                    .build();
                HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    for (String key : snapshot.keySet()) {
                        String sent = snapshot.get(key);
                        String current = pendingEquips.get(key);
                        if (current != null && current.equals(sent)) {
                            pendingEquips.remove(key, sent);
                        }
                    }
                    dirty = !pendingEquips.isEmpty();
                }
            } catch (Exception ignored) {
            } finally {
                postInFlight.set(false);
            }
        });
    }

    private Map<String, Map<String, String>> parseCosmeticsJson(String body) {
        if (isBlank(body)) {
            return null;
        }
        try {
            JsonElement root = JsonParser.parseString(body);
            if (!root.isJsonObject()) {
                return null;
            }
            JsonObject obj = root.getAsJsonObject();
            JsonObject usersObj = null;
            if (obj.has("users") && obj.get("users").isJsonObject()) {
                usersObj = obj.getAsJsonObject("users");
            } else if (obj.has("players") && obj.get("players").isJsonObject()) {
                usersObj = obj.getAsJsonObject("players");
            } else {
                // Also support direct map format: {"Nick": {"hat":"..."}}
                boolean looksLikeDirectMap = true;
                for (String key : obj.keySet()) {
                    JsonElement el = obj.get(key);
                    if (el == null || !el.isJsonObject()) {
                        looksLikeDirectMap = false;
                        break;
                    }
                }
                if (looksLikeDirectMap) {
                    usersObj = obj;
                }
            }
            if (usersObj == null) {
                return null;
            }

            Map<String, Map<String, String>> result = new HashMap<>();
            for (String user : usersObj.keySet()) {
                JsonElement userEl = usersObj.get(user);
                if (userEl == null || !userEl.isJsonObject()) {
                    continue;
                }
                JsonObject entry = userEl.getAsJsonObject();
                Map<String, String> cosmetics = new HashMap<>();
                readCategory(cosmetics, entry, "hat", "hats");
                readCategory(cosmetics, entry, "hats", "hats");
                readCategory(cosmetics, entry, "wings", "wings");
                readCategory(cosmetics, entry, "back", "back");
                readCategory(cosmetics, entry, "pets", "pets");
                readCategory(cosmetics, entry, "pet", "pets");
                readCategory(cosmetics, entry, "cape", "cape");
                readCategory(cosmetics, entry, "color", "color");
                if (!cosmetics.isEmpty()) {
                    result.put(user.toLowerCase(Locale.ROOT), cosmetics);
                }
            }
            return result;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static void readCategory(Map<String, String> out, JsonObject entry, String key, String normalizedCategory) {
        if (entry.has(key) && entry.get(key).isJsonPrimitive()) {
            String value = entry.get(key).getAsString();
            if (value != null) {
                value = value.trim();
                if (!value.isEmpty() && !"none".equalsIgnoreCase(value) && !"null".equalsIgnoreCase(value)) {
                    out.put(normalizedCategory, value);
                } else {
                    out.put(normalizedCategory, "");
                }
            }
        }
    }

    private void ensureIdentityLoaded() {
        if (!isBlank(secretKey)) {
            return;
        }
        synchronized (this) {
            if (!isBlank(secretKey)) {
                return;
            }
            Path file = getIdentityFile();
            if (file == null) {
                secretKey = UUID.randomUUID().toString();
                return;
            }
            try {
                if (Files.exists(file)) {
                    String text = Files.readString(file, StandardCharsets.UTF_8);
                    JsonObject obj = JsonParser.parseString(text).getAsJsonObject();
                    String loaded = getString(obj, "secret", "secret_key", "secretKey");
                    if (!isBlank(loaded)) {
                        secretKey = loaded.trim();
                        return;
                    }
                }
            } catch (Exception ignored) {
            }

            String generated = UUID.randomUUID().toString();
            try {
                Files.createDirectories(file.getParent());
                JsonObject obj = new JsonObject();
                obj.addProperty("secret", generated);
                obj.addProperty("createdAt", System.currentTimeMillis());
                Path tmp = file.resolveSibling(file.getFileName().toString() + ".tmp");
                Files.writeString(tmp, GSON.toJson(obj), StandardCharsets.UTF_8);
                try {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                } catch (IOException e) {
                    Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (Exception ignored) {
            }
            secretKey = generated;
        }
    }

    private static Path getIdentityFile() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.runDirectory == null) {
            return null;
        }
        return mc.runDirectory.toPath().resolve("SeraphimVisuals").resolve("cosmetics_identity.json");
    }

    private static String wireKey(String category) {
        return switch (category) {
            case "hats" -> "hat";
            case "pets" -> "pet";
            default -> category;
        };
    }

    private static String normalizeCategory(String category) {
        if (category == null) {
            return "";
        }
        String c = category.trim().toLowerCase(Locale.ROOT);
        return switch (c) {
            case "hat", "hats" -> "hats";
            case "wing", "wings" -> "wings";
            case "back" -> "back";
            case "pet", "pets" -> "pets";
            case "cape", "capes" -> "cape";
            case "color", "colour" -> "color";
            default -> c;
        };
    }

    private static String withCacheBust(String url) {
        String sep = url.contains("?") ? "&" : "?";
        return url + sep + "t=" + (System.currentTimeMillis() / 60000L);
    }

    private static String getString(JsonObject obj, String... keys) {
        for (String key : keys) {
            if (obj.has(key) && obj.get(key).isJsonPrimitive()) {
                String value = obj.get(key).getAsString();
                if (!isBlank(value)) {
                    return value;
                }
            }
        }
        return "";
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    // Utility for worker-side debugging / compatibility if needed locally.
    static String sha256Hex(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(Character.forDigit((b >> 4) & 0xF, 16));
                sb.append(Character.forDigit(b & 0xF, 16));
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}