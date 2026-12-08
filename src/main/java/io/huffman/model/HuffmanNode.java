package io.huffman.model;

import java.util.Objects;

import io.huffman.common.Checks;

public final class HuffmanNode {

    private final long frequency;
    private final HuffmanNode left;
    private final HuffmanNode right;
    private final SymbolFrequency symbolFrequency;

    public HuffmanNode(SymbolFrequency symbolFrequency) {
        this(
                Objects.requireNonNull(symbolFrequency, "SymbolFrequency cannot be null."),
                symbolFrequency.frequency(), null, null
        );
    }

    public HuffmanNode(HuffmanNode left, HuffmanNode right) {
        this(null, Math.addExact(
                Objects.requireNonNull(left, "Left cannot be null.").frequency(),
                Objects.requireNonNull(right, "Right cannot be null.").frequency()),
                left, right
        );
    }

    private HuffmanNode(SymbolFrequency symbolFrequency, long frequency, HuffmanNode left, HuffmanNode right) {
        this.symbolFrequency = symbolFrequency;
        this.frequency = frequency;
        this.right = right;
        this.left = left;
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
        return symbolFrequency.symbol();
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }
}
