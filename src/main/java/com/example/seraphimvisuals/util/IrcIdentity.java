package com.example.seraphimvisuals.util;

public final class IrcIdentity {
    private IrcIdentity() {
    }

    public static String getLogin() {
        return ClientProfile.getUsername();
    }
}
