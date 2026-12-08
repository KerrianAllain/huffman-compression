package io.huffman.codec;

import java.util.Objects;

import io.huffman.common.Checks;

public final class HuffmanEncoder {

    public static String encode(byte[] bytes, String[] codes) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Objects.requireNonNull(codes, "Codes cannot be null.");
        Checks.require(codes.length == 256, "Codes length is invalid.");

        StringBuilder encoded = new StringBuilder();
        for (byte b : bytes) {
            String code = codes[b & 0xFF];
            Objects.requireNonNull(code, "Code cannot be null.");

            encoded.append(code);
        }
        return encoded.toString();
    }

    private HuffmanEncoder() {
    }
}
