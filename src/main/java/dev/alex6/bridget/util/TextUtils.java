package dev.alex6.bridget.util;

import org.jetbrains.annotations.NotNull;

public class TextUtils {
    public static @NotNull String capitalize(@NotNull String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }

    public static String limitSize(@NotNull String s, int n) {
        return s.length() > n ? s.substring(0, n) : s;
    }
}
