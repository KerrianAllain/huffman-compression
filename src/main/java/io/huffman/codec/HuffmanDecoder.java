package io.huffman.codec;

import java.util.Objects;

import io.huffman.common.Checks;
import io.huffman.model.HuffmanNode;

public final class HuffmanDecoder {

    private static final int BIT_SIZE = 8;

    public static byte[] decode(byte[] bytes, long originalSize, long encodedBitSize, HuffmanNode root) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Objects.requireNonNull(root, "HuffmanNode cannot be null.");

        Checks.require(originalSize >= 0, "Original size cannot be negative.");
        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
        Checks.require(originalSize <= Integer.MAX_VALUE, "Original size exceeds the maximum array size.");

        long expectedByteSize = encodedBitSize / BIT_SIZE + ((encodedBitSize % BIT_SIZE == 0) ? 0 : 1);
        Checks.require(expectedByteSize == bytes.length, "Encoded content size does not match.");

        return (root.isLeaf())
                ? decodeSingleSymbolTree(bytes, (int) originalSize, encodedBitSize, root)
                : decodeMultiSymbolTree(bytes, (int) originalSize, encodedBitSize, root);
    }

    private static byte[] decodeSingleSymbolTree(byte[] bytes, int originalSize, long encodedBitSize, HuffmanNode root) {
        Checks.require(encodedBitSize == originalSize, "Single-symbol encoded bit size does not match original size.");

        byte[] decodedBytes = new byte[originalSize];
        for (int i = 0; i < originalSize; i++) {
            int bit = (bytes[i / BIT_SIZE] >>> (BIT_SIZE - 1 - (i % BIT_SIZE))) & 1;
            Checks.require(bit == 0, "Single-symbol tree only accepts zero bits.");
            decodedBytes[i] = (byte) root.symbol();
        }
        return decodedBytes;
    }

    private static byte[] decodeMultiSymbolTree(byte[] bytes, int originalSize, long encodedBitSize, HuffmanNode root) {
        byte[] decodedBytes = new byte[originalSize];
        HuffmanNode current = root;
        int decodedCount = 0;

        for (long bitIndex = 0; bitIndex < encodedBitSize; bitIndex++) {
            int byteIndex = (int) (bitIndex / BIT_SIZE);
            int bitOffset = (int) (bitIndex % BIT_SIZE);
            int bit = (bytes[byteIndex] >>> (BIT_SIZE - 1 - bitOffset)) & 1;

            current = (bit == 0) ? current.left() : current.right();
            Objects.requireNonNull(current, "Invalid Huffman path.");

            if (current.isLeaf()) {
                Checks.require(decodedCount < originalSize, "Decoded content exceeds original size.");
                decodedBytes[decodedCount++] = (byte) current.symbol();
                current = root;
            }
        }

        Checks.require(decodedCount == originalSize, "Decoded size does not match original size.");
        Checks.require(current == root, "Encoded content ends inside a Huffman code.");
        return decodedBytes;
    }

    private HuffmanDecoder() {
    }
}
