package io.huffman.codec;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

import io.huffman.common.Checks;
import io.huffman.model.HuffmanNode;

public final class HuffmanDecoder {

    private static final int BIT_SIZE = 8;

    public static byte[] decode(byte[] bytes, long originalSize, HuffmanNode root) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Checks.require(originalSize >= 0, "Original size cannot be negative.");
        Objects.requireNonNull(root, "HuffmanNode cannot be null.");

        return (root.isLeaf())
                ? decodeSingleSymbolTree(bytes, originalSize, root)
                : decodeMultiSymbolTree(bytes, originalSize, root);
    }

    private static byte[] decodeSingleSymbolTree(byte[] bytes, long originalSize, HuffmanNode root) {
        Checks.require((long) bytes.length * BIT_SIZE >= originalSize, "Encoded content is too short.");

        ByteArrayOutputStream decodedBytes = new ByteArrayOutputStream();
        for (long i = 0; i < originalSize; i++) {
            int bit = bytes[(int) (i / BIT_SIZE)] >> (BIT_SIZE - 1 - (i % BIT_SIZE)) & 1;
            Checks.require(bit == 0, "Single Huffman tree only accepts O bits.");
            decodedBytes.write(root.symbol());
        }
        return decodedBytes.toByteArray();
    }

    private static byte[] decodeMultiSymbolTree(byte[] bytes, long originalSize, HuffmanNode root) {
        ByteArrayOutputStream decodedBytes = new ByteArrayOutputStream();
        HuffmanNode current = root;
        long decodedCount = 0;

        for (byte b : bytes) {
            for (int i = 0; i < BIT_SIZE && decodedCount < originalSize; i++) {
                int bit = b >> (BIT_SIZE - 1 - (i % BIT_SIZE)) & 1;
                current = (bit == 0) ? current.left() : current.right();
                Objects.requireNonNull(current, "Current cannot be null.");

                if (current.isLeaf()) {
                    decodedBytes.write(current.symbol());
                    decodedCount++;
                    current = root;
                }
            }
        }

        Checks.require(decodedCount == originalSize, "Invalid content provided.");
        return decodedBytes.toByteArray();
    }

    private HuffmanDecoder() {
    }
}
