package io.huffman.codec;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

import io.huffman.common.Checks;
import io.huffman.model.HuffmanNode;

public final class HuffmanDecoder {

    public static byte[] decode(String encoded, HuffmanNode root) {
        Objects.requireNonNull(encoded, "Encoded cannot be null.");
        Objects.requireNonNull(root, "HuffmanNode cannot be null.");

        if (root.isLeaf()) {
            return decodeSingleSymbolTree(encoded, root);
        }
        return decodeMultiSymbolTree(encoded, root);
    }

    private static byte[] decodeSingleSymbolTree(String encoded, HuffmanNode root) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        for (int i = 0; i < encoded.length(); i++) {
            char c = encoded.charAt(i);
            requireZeroBit(c);
            bytes.write(root.symbol());
        }
        return bytes.toByteArray();
    }

    private static byte[] decodeMultiSymbolTree(String encoded, HuffmanNode root) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        HuffmanNode current = root;
        for (int i = 0; i < encoded.length(); i++) {
            char c = encoded.charAt(i);
            requireBinaryBit(c);

            current = (c == '0') ? current.left() : current.right();
            if (current.isLeaf()) {
                bytes.write(current.symbol());
                current = root;
            }
        }
        Checks.require(current == root, "Invalid encoded content provided.");
        return bytes.toByteArray();
    }

    private static void requireZeroBit(char c) {
        Checks.require(c == '0', "Single Huffman tree only accepts 0 bits.");
    }

    private static void requireBinaryBit(char c) {
        Checks.require(c == '0' || c == '1', "Encoded content must contain only '0' and '1'.");
    }

    private HuffmanDecoder() {
    }
}
