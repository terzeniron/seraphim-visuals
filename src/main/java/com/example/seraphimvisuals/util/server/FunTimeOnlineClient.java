package com.example.seraphimvisuals.util.server;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;

public final class FunTimeOnlineClient {
    public static final String STATS_URL = "https://funtime.su/stats";
    public static final String API_URL = "https://funtime.su/api/backend/api/v1/online/servers";
    private static final String USER_AGENT =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/152.0.0.0 Safari/537.36";
    private static final Pattern ANARCHY_ID = Pattern.compile("(?i)anarchy\\s*[-_#\u2116:]?\\s*(\\d{1,4})");
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .version(HttpClient.Version.HTTP_1_1)
        .followRedirects(HttpClient.Redirect.NORMAL)
        .connectTimeout(Duration.ofSeconds(15L))
        .build();
    private static final ExecutorService ASYNC = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SeraphimVisuals-FunTimeOnline");
        t.setDaemon(true);
        return t;
    });
    private static final AtomicBoolean FETCH_IN_FLIGHT = new AtomicBoolean(false);
    private static volatile AnarchyMinimum cachedMinimum = null;
    private static volatile String lastError = "";

    private FunTimeOnlineClient() {
    }

    public record AnarchyMinimum(int anarchyId, int online, long fetchedAtMs) {
    }

    public static AnarchyMinimum getCachedMinimum() {
        return cachedMinimum;
    }

    public static String getLastError() {
        return lastError;
    }

    public static boolean isFetching() {
        return FETCH_IN_FLIGHT.get();
    }

    public static void refreshAsync(Runnable onDone) {
        if (!FETCH_IN_FLIGHT.compareAndSet(false, true)) {
            finishOnClient(onDone);
            return;
        }

        ASYNC.submit(() -> {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("User-Agent", USER_AGENT)
                    .header("Referer", STATS_URL)
                    .header("Accept", "application/json, text/plain, */*")
                    .header("Accept-Language", "ru")
                    .GET()
                    .timeout(Duration.ofSeconds(20L))
                    .build();
                HttpResponse<String> response = HTTP.send(request, BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (response.statusCode() != 200) {
                    throw new RuntimeException("Онлайн FunTime: HTTP " + response.statusCode());
                }

                AnarchyMinimum parsed = parse(response.body());
                if (parsed == null) {
                    throw new RuntimeException("Анархии не найдены в данных статистики");
                }

                cachedMinimum = parsed;
                lastError = "";
            } catch (Exception e) {
                String message = e.getMessage();
                lastError = message != null && !message.isBlank() ? message : e.getClass().getSimpleName();
            } finally {
                FETCH_IN_FLIGHT.set(false);
                finishOnClient(onDone);
            }
        });
    }

    public static AnarchyMinimum parse(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            JsonArray servers = root.getAsJsonArray("servers");
            if (servers == null) {
                return null;
            }

            AnarchyMinimum best = null;
            for (JsonElement element : servers) {
                if (element == null || !element.isJsonObject()) {
                    continue;
                }

                JsonObject server = element.getAsJsonObject();
                String category = getString(server, "category");
                if (category != null && !"ANARCHY".equalsIgnoreCase(category.trim())) {
                    continue;
                }

                int id = parseAnarchyId(getString(server, "key"));
                if (id <= 0) {
                    id = parseAnarchyId(getString(server, "name"));
                }
                if (id <= 0 || (id >= 10 && id <= 39)) {
                    continue;
                }

                int online = getInt(server, "online", -1);
                if (online < 0) {
                    continue;
                }

                if (best == null || online < best.online() || (online == best.online() && id < best.anarchyId())) {
                    best = new AnarchyMinimum(id, online, System.currentTimeMillis());
                }
            }

            return best;
        } catch (Exception ignored) {
            return null;
        }
    }

    private static int parseAnarchyId(String value) {
        if (value == null || value.isBlank()) {
            return -1;
        }

        Matcher matcher = ANARCHY_ID.matcher(value);
        if (!matcher.find()) {
            return -1;
        }

        try {
            return Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }

    private static String getString(JsonObject object, String key) {
        if (object == null || !object.has(key) || object.get(key).isJsonNull()) {
            return null;
        }

        try {
            return object.get(key).getAsString();
        } catch (Exception ignored) {
            return null;
        }
    }

    private static int getInt(JsonObject object, String key, int fallback) {
        if (object == null || !object.has(key) || object.get(key).isJsonNull()) {
            return fallback;
        }

        try {
            return object.get(key).getAsInt();
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static void finishOnClient(Runnable onDone) {
        if (onDone == null) {
            return;
        }

        MinecraftClient client = MinecraftClient.getInstance();
        if (client != null) {
            client.execute(onDone);
        } else {
            onDone.run();
        }
    }
}
