package com.example.seraphimvisuals.friend;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * In-memory friend list and the single source of truth for "is this player a friend?".
 *
 * <p>Ported from the recovered client class {@code eV}. The original persisted through native
 * bridge actions 90/91; in SeraphimVisuals those calls are replaced by {@link LocalFriendStore}.
 * Logic, JSON fields, key normalisation and the original getter side effects are preserved.</p>
 */
public class SystemFriend {
    private static final SystemFriend INSTANCE = new SystemFriend();

    /** Sentinel written instead of an empty alias ("no alias set"). */
    public static final String NO_ALIAS = "SystemFriend";

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter LEGACY_DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    /** Lower-cased friend names. */
    private final Set<String> friendNames = ConcurrentHashMap.newKeySet();

    /** friend name -> in-game nickname. */
    private final Map<String, String> nicknames = new ConcurrentHashMap<>();

    /** friend name -> user-defined alias. */
    private final Map<String, String> aliases = new ConcurrentHashMap<>();

    /** friend name -> creation date (normalised string). */
    private final Map<String, String> addedAt = new ConcurrentHashMap<>();

    private volatile boolean loaded;

    private SystemFriend() {
    }

    public static SystemFriend getInstance() {
        INSTANCE.ensureLoaded();
        return INSTANCE;
    }

    /** Loads once on first access; the original client did this from its config manager. */
    private void ensureLoaded() {
        if (!loaded) {
            synchronized (this) {
                if (!loaded) {
                    loadFromServer();
                    loaded = true;
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Lookup
    // ------------------------------------------------------------------

    public boolean isFriend(String name) {
        return name != null && !name.trim().isEmpty() && friendNames.contains(normalise(name));
    }

    public boolean isFriend(PlayerEntity player) {
        return player != null && isFriend(player.getName().getString());
    }

    public boolean isFriend(LivingEntity entity) {
        return entity instanceof PlayerEntity player && isFriend(player);
    }

    /** Returns the alias, or {@link #NO_ALIAS} when none is set. */
    public String getAlias(String name) {
        if (name == null) {
            return NO_ALIAS;
        }
        String alias = aliases.get(normalise(name));
        return alias == null ? NO_ALIAS : alias;
    }

    /** Returns the raw in-game nickname, or {@code null} if unknown. */
    public String getNickname(String name) {
        return name == null ? null : nicknames.get(normalise(name));
    }

    public String getNicknameOrName(String name) {
        String nickname = getNickname(name);
        return nickname == null ? name : nickname;
    }

    /**
     * Returns the (normalised) creation date. While reading it the stored value is repaired and,
     * if it changed, a save is triggered. This is a getter with a side effect in the original
     * code - kept intentionally for behavioural compatibility.
     */
    public String getAddedAt(String name) {
        if (name == null || name.trim().isEmpty()) {
            return currentDate();
        }
        String key = normalise(name);
        String stored = addedAt.get(key);
        String normalised = normaliseDate(stored);
        if (!normalised.equals(stored)) {
            addedAt.put(key, normalised);
            markDirty();
        }
        return normalised;
    }

    public Set<String> getFriendNames() {
        return new HashSet<>(friendNames);
    }

    public Map<String, String> getAliases() {
        return new HashMap<>(aliases);
    }

    public Map<String, String> getNicknames() {
        return new HashMap<>(nicknames);
    }

    public Map<String, String> getAddedAtMap() {
        return new HashMap<>(addedAt);
    }

    // ------------------------------------------------------------------
    // Mutations
    // ------------------------------------------------------------------

    /** Adds a name without a save (used by the legacy loader). */
    public void addFriend(String name) {
        if (isBlank(name)) {
            return;
        }
        String key = normalise(name);
        friendNames.add(key);
        addedAt.putIfAbsent(key, currentDate());
    }

    /** Adds a friend and saves. The original also played a sound; SeraphimVisuals has no such event. */
    public void addFriendAndNotify(String name) {
        if (isBlank(name)) {
            return;
        }
        String key = normalise(name);
        if (friendNames.add(key)) {
            addedAt.put(key, currentDate());
            markDirty();
        }
    }

    /** Removes a friend and saves. */
    public void removeFriend(String name) {
        removeFriendInternal(name, true);
    }

    /** Removes a friend without a save (used by some UI paths). */
    public void removeFriendSilently(String name) {
        removeFriendInternal(name, false);
    }

    private void removeFriendInternal(String name, boolean save) {
        if (isBlank(name)) {
            return;
        }
        String key = normalise(name);
        boolean removed = friendNames.remove(key);
        nicknames.remove(key);
        aliases.remove(key);
        addedAt.remove(key);
        if (removed && save) {
            markDirty();
        }
    }

    /** Adds the friend if absent, removes it otherwise. */
    public void toggleFriend(String name) {
        if (isFriend(name)) {
            removeFriend(name);
        } else {
            addFriendAndNotify(name);
        }
    }

    public void setAlias(String name, String alias) {
        if (isBlank(name)) {
            return;
        }
        String key = normalise(name);
        if (!isBlank(alias) && !NO_ALIAS.equals(alias.trim())) {
            aliases.put(key, alias.trim());
        } else {
            aliases.remove(key);
        }
    }

    public void setAliasAndSave(String name, String alias) {
        if (isBlank(name)) {
            return;
        }
        setAlias(name, alias);
        markDirty();
    }

    public void setNickname(String name, String nickname) {
        if (isBlank(name)) {
            return;
        }
        String key = normalise(name);
        if (!isBlank(nickname)) {
            nicknames.put(key, nickname.trim());
        } else {
            nicknames.remove(key);
        }
    }

    public void setNicknameAndSave(String name, String nickname) {
        if (isBlank(name)) {
            return;
        }
        setNickname(name, nickname);
        markDirty();
    }

    public void setAddedAt(String name, String date) {
        if (!isBlank(name)) {
            addedAt.put(normalise(name), normaliseDate(date));
        }
    }

    /** Wipes every collection. Called before a full reload. */
    public void clear() {
        friendNames.clear();
        nicknames.clear();
        aliases.clear();
        addedAt.clear();
    }

    // ------------------------------------------------------------------
    // Persistence / sync
    // ------------------------------------------------------------------

    /** Loads the authoritative list from the local store (was: backend action 90). */
    public void loadFromServer() {
        try {
            JsonArray friends = LocalFriendStore.load();
            clear();
            for (JsonElement element : friends) {
                if (!element.isJsonObject()) {
                    continue;
                }
                JsonObject entry = element.getAsJsonObject();
                String name = readString(entry, "name");
                if (isBlank(name)) {
                    continue;
                }
                String key = normalise(name);
                friendNames.add(key);

                String nickname = readString(entry, "nickname");
                if (!isBlank(nickname)) {
                    nicknames.put(key, nickname);
                }

                String alias = readString(entry, "alias");
                if (!isBlank(alias) && !NO_ALIAS.equals(alias)) {
                    aliases.put(key, alias);
                }

                addedAt.put(key, normaliseDate(readString(entry, "created_at")));
            }
        } catch (Exception ignored) {
            // The original build silently swallowed every load error.
        }
    }

    /** Serialises the whole list (was: upload payload for action 91). */
    public String toJson() {
        JsonArray array = new JsonArray();
        for (String name : friendNames) {
            JsonObject entry = new JsonObject();
            entry.addProperty("name", name);

            String nickname = nicknames.get(name);
            if (nickname != null) {
                entry.addProperty("nickname", nickname);
            }
            String alias = aliases.get(name);
            if (alias != null) {
                entry.addProperty("alias", alias);
            }
            String date = addedAt.get(name);
            if (date != null) {
                entry.addProperty("created_at", date);
            }
            array.add(entry);
        }
        return new Gson().toJson(array);
    }

    /** Writes the current list to disk (was: backend action 91). */
    public boolean saveToServer() {
        try {
            JsonArray array = JsonParser.parseString(toJson()).getAsJsonArray();
            return LocalFriendStore.save(array);
        } catch (Exception ignored) {
            return false;
        }
    }

    /** Alias kept for readability at call sites. */
    public boolean save() {
        return saveToServer();
    }

    /** Alias kept for readability at call sites. */
    public void load() {
        loadFromServer();
        loaded = true;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Original: mark config dirty via HashUtil.update5(). Here: persist immediately. */
    private void markDirty() {
        saveToServer();
    }

    private static String readString(JsonObject object, String key) {
        return object.has(key) && !object.get(key).isJsonNull() ? object.get(key).getAsString() : null;
    }

    private static String currentDate() {
        return LocalDate.now().format(DATE_FORMAT);
    }

    /** Original: DateUtil.getStringByString(raw) with a fallback to DateUtil.getString(). */
    private static String normaliseDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return currentDate();
        }
        String value = raw.trim();
        try {
            return LocalDate.parse(value, DATE_FORMAT).format(DATE_FORMAT);
        } catch (Exception ignored) {
        }
        try {
            return LocalDate.parse(value, LEGACY_DATE_FORMAT).format(DATE_FORMAT);
        } catch (Exception ignored) {
        }
        return currentDate();
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static String normalise(String value) {
        return value.trim().toLowerCase();
    }
}
