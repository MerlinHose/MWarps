package de.merlinhose.mwarps.util;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

public final class WarpNameValidator {

    private static final Pattern NAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{1,32}$");

    private static final Set<String> RESERVED_NAMES = Set.of(
            "reload",
            "info",
            "edit",
            "rename",
            "move"
    );

    private WarpNameValidator() {
    }

    public static boolean isValid(String name) {
        return name != null
                && NAME_PATTERN.matcher(name).matches();
    }

    public static boolean isReserved(String name) {
        return name != null
                && RESERVED_NAMES.contains(
                name.toLowerCase(Locale.ROOT)
        );
    }

    public static boolean isAllowed(String name) {
        return isValid(name) && !isReserved(name);
    }
}