package io.huffman.model;

import java.util.Objects;

import io.huffman.common.Checks;

public final class HuffmanNode {

    private static final int INTERNAL_SYMBOL = -1;

    private final int symbol;
    private final long frequency;
    private final int minimumSymbol;

    private final HuffmanNode left;
    private final HuffmanNode right;

    public HuffmanNode(int symbol, long frequency) {
        Checks.require(0 <= symbol && symbol <= 255, "Symbol must be within 0..255.");
        Checks.require(frequency > 0, "Frequency must be positive.");

        this.minimumSymbol = symbol;
        this.frequency = frequency;
        this.symbol = symbol;
        this.right = null;
        this.left = null;
    }

    public HuffmanNode(HuffmanNode left, HuffmanNode right) {
        this.right = Objects.requireNonNull(right, "Right cannot be null.");
        this.left = Objects.requireNonNull(left, "Left cannot be null.");

        this.symbol = INTERNAL_SYMBOL;
        this.frequency = Math.addExact(left.frequency, right.frequency);
        this.minimumSymbol = Math.min(left.minimumSymbol, right.minimumSymbol);
    }

    public long frequency() {
        return frequency;
    }

    public HuffmanNode left() {
        return left;
    }

    public HuffmanNode right() {
        return right;
    }

    public int symbol() {
        Checks.require(isLeaf(), "Symbol is undefined.");
        return symbol;
    }

    public int minimumSymbol() {
        return minimumSymbol;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }
}
