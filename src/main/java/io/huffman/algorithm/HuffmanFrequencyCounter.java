package io.huffman.algorithm;

import java.util.Objects;

public final class HuffmanFrequencyCounter {

    public static long[] count(byte[] bytes) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");

        long[] frequencies = new long[256];
        for (byte b : bytes) {
            frequencies[b & 0xFF]++;
        }
        return frequencies;
    }

    private HuffmanFrequencyCounter() {
    }
}
