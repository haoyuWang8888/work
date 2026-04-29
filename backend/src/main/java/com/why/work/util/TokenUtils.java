package com.why.work.util;

import java.util.UUID;

public final class TokenUtils {

    private TokenUtils() {
    }

    public static String nextToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
