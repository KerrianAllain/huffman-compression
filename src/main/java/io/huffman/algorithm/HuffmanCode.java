package io.huffman.algorithm;

import java.util.Objects;

import io.huffman.model.HuffmanNode;

public final class HuffmanCode {

    public static String[] generateCodes(HuffmanNode root) {
        Objects.requireNonNull(root, "HuffmanNode cannot be null.");
        String[] codes = new String[256];
        determine(root, codes, "");
        return codes;
    }

    private static void determine(HuffmanNode root, String[] codes, String code) {
        if (root.isLeaf()) {
            codes[root.symbol()] = code.isEmpty() ? "0" : code;
            return;
        }

        determine(root.left(), codes, code + "0");
        determine(root.right(), codes, code + "1");
    }

    private HuffmanCode() {
    }
}
