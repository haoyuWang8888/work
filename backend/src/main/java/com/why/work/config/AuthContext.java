package com.why.work.config;

import com.why.work.entity.UserAccount;

public final class AuthContext {

    private static final ThreadLocal<UserAccount> CURRENT_USER = new ThreadLocal<UserAccount>();

    private AuthContext() {
    }

    public static void setCurrentUser(UserAccount user) {
        CURRENT_USER.set(user);
    }

    public static UserAccount getCurrentUser() {
        return CURRENT_USER.get();
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
