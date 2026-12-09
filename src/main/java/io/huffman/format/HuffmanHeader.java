package io.huffman.format;

import java.util.Objects;
import java.util.Optional;

import io.huffman.algorithm.HuffmanCode;
import io.huffman.algorithm.HuffmanTree;
import io.huffman.common.Checks;
import io.huffman.model.HuffmanNode;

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
        validateEncodedBitSize(frequencies, encodedBitSize);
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

    private static void validateEncodedBitSize(long[] frequencies, long encodedBitSize) {
        Optional<HuffmanNode> root = HuffmanTree.build(frequencies);

        if (root.isEmpty()) {
            Checks.require(encodedBitSize == 0, "Encoded bit size must be zero.");
            return;
        }

        long encodedTreeBitSize = getEncodedTreeBitSize(frequencies, root.get());
        Checks.require(encodedTreeBitSize == encodedBitSize, "Encoded bit size does not match.");
    }

    private static long getEncodedTreeBitSize(long[] frequencies, HuffmanNode root) {
        String[] codes = HuffmanCode.generateCodes(root);
        long encodedTreeBitSize = 0;

        for (int i = 0; i < frequencies.length; i++) {
            if (frequencies[i] == 0) {
                continue;
            }

            String code = Objects.requireNonNull(codes[i], "Missing Huffman code.");
            long bits = Math.multiplyExact(frequencies[i], code.length());
            encodedTreeBitSize = Math.addExact(encodedTreeBitSize, bits);
        }
        return encodedTreeBitSize;
    }
}
