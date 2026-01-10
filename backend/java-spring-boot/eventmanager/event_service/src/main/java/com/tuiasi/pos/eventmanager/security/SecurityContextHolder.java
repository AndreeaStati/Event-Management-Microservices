package com.tuiasi.pos.eventmanager.security;

public class SecurityContextHolder {
    private static final ThreadLocal<AuthenticatedUser> context = new ThreadLocal<>();

    public static void setUser(AuthenticatedUser user) {
        context.set(user);
    }

    public static AuthenticatedUser getUser() {
        return context.get();
    }

    public static void clear() {
        context.remove();
    }
}