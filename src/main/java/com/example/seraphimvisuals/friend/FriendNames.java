package com.example.seraphimvisuals.friend;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Readable façade over {@link SystemFriend}, ported unchanged from the recovered client.
 * Note the original argument order in the setters: (value, friend name).
 */
public final class FriendNames {
    private static final FriendNames INSTANCE = new FriendNames();

    private FriendNames() {
    }

    public static FriendNames getInstance() {
        return INSTANCE;
    }

    /** Sets the alias for {@code name}. */
    public void setAlias(String alias, String name) {
        SystemFriend.getInstance().setAliasAndSave(name, alias);
    }

    /** Sets the in-game nickname for {@code name}. */
    public void setNickname(String nickname, String name) {
        SystemFriend.getInstance().setNicknameAndSave(name, nickname);
    }

    public void addFriend(String name) {
        SystemFriend.getInstance().addFriendAndNotify(name);
    }

    public void removeFriend(String name) {
        SystemFriend.getInstance().removeFriend(name);
    }

    public String getAlias(String name) {
        return SystemFriend.getInstance().getAlias(name);
    }

    public String getAddedAt(String name) {
        return SystemFriend.getInstance().getAddedAt(name);
    }

    /** Returns the stored nickname, falling back to the friend name itself. */
    public String getNicknameOrName(String name) {
        return SystemFriend.getInstance().getNicknameOrName(name);
    }

    /** Newest friends first, then alphabetically. */
    public List<String> getSortedFriends() {
        SystemFriend store = SystemFriend.getInstance();
        List<String> names = new ArrayList<>(store.getFriendNames());
        names.sort(
            Comparator.<String, String>comparing(store::getAddedAt).reversed().thenComparing(Comparator.naturalOrder())
        );
        return names;
    }
}
