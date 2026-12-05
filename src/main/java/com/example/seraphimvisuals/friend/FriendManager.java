package com.example.seraphimvisuals.friend;

import java.util.List;
import java.util.Set;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * Backward-compatible façade over the restored friends system.
 *
 * <p>The old SeraphimVisuals class kept a plain in-memory set with no persistence and no
 * {@code isFriend(...)} method. All existing callers (FriendCommand, FriendManagerScreen,
 * FriendMarkers) keep working, but now delegate to {@link SystemFriend}.</p>
 */
public final class FriendManager {
    public static final FriendManager INSTANCE = new FriendManager();

    private FriendManager() {
    }

    // --- original API -------------------------------------------------

    public void addFriend(String name) {
        SystemFriend.getInstance().addFriendAndNotify(name);
    }

    public void removeFriend(String name) {
        SystemFriend.getInstance().removeFriend(name);
    }

    public void clearFriends() {
        SystemFriend store = SystemFriend.getInstance();
        store.clear();
        store.save();
    }

    public Set<String> getFriends() {
        return SystemFriend.getInstance().getFriendNames();
    }

    // --- restored friends-system API ----------------------------------

    public boolean isFriend(String name) {
        return SystemFriend.getInstance().isFriend(name);
    }

    public boolean isFriend(PlayerEntity player) {
        return SystemFriend.getInstance().isFriend(player);
    }

    public boolean isFriend(LivingEntity entity) {
        return SystemFriend.getInstance().isFriend(entity);
    }

    public String getAlias(String name) {
        return SystemFriend.getInstance().getAlias(name);
    }

    public String getNicknameOrName(String name) {
        return SystemFriend.getInstance().getNicknameOrName(name);
    }

    public String getAddedAt(String name) {
        return SystemFriend.getInstance().getAddedAt(name);
    }

    public List<String> getSortedFriends() {
        return FriendNames.getInstance().getSortedFriends();
    }

    public void setAlias(String name, String alias) {
        SystemFriend.getInstance().setAliasAndSave(name, alias);
    }

    public void setNickname(String name, String nickname) {
        SystemFriend.getInstance().setNicknameAndSave(name, nickname);
    }

    public void load() {
        SystemFriend.getInstance().load();
    }

    public void save() {
        SystemFriend.getInstance().save();
    }
}
