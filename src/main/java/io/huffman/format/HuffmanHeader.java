package io.huffman.format;

import io.huffman.common.Checks;

public record HuffmanHeader(
        int version,
        long originalSize,
        long[] frequencies,
        long encodedBitSize
        ) {

    public static final int FREQUENCY_ENTRY_SIZE = 9;
    public static final int CURRENT_VERSION = 1;

    public HuffmanHeader {
        Checks.require(version == CURRENT_VERSION, "Version is not supported.");
        Checks.require(originalSize >= 0, "Original size cannot be negative.");
        Checks.requireLengthOf(frequencies, 256, "Frequencies");

        frequencies = frequencies.clone();

        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
        validateFrequencies(originalSize, frequencies);
    }

    @Override
    public long[] frequencies() {
        return frequencies.clone();
    }

    private static void validateFrequencies(long originalSize, long[] frequencies) {
        long frequenciesSum = 0;
        for (long frequency : frequencies) {
            Checks.require(frequency >= 0, "Frequency cannot be negative.");
            frequenciesSum = Math.addExact(frequenciesSum, frequency);
        }
        Checks.require(frequenciesSum == originalSize, "Frequencies sum must be the original size.");
    }
}
