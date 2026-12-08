package io.huffman.common;

public final class Checks {

    public static void require(boolean condition, String description) {
        if (!condition) {
            throw new IllegalArgumentException(description);
        }
    }

    private Checks() {
    }
}
