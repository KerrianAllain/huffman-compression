package io.huffman.algorithm;

import java.util.Objects;

import io.huffman.model.HuffmanNode;

public final class HuffmanCode {

    public static String[] generateCodes(HuffmanNode node) {
        Objects.requireNonNull(node, "HuffmanNode cannot be null.");
        String[] codes = new String[256];
        determine(node, codes, "");
        return codes;
    }

    private static void determine(HuffmanNode node, String[] codes, String code) {
        if (node == null) {
            return;
        }

        if (node.isLeaf()) {
            codes[node.symbol()] = code.isEmpty() ? "0" : code;
            return;
        }

        determine(node.left(), codes, code + "0");
        determine(node.right(), codes, code + "1");
    }

    private HuffmanCode() {
    }
}
