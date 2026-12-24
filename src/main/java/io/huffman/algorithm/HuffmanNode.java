package io.huffman.algorithm;

import io.huffman.common.Checks;
import java.util.Comparator;
import java.util.Objects;

public record HuffmanNode(int symbol, long frequency, HuffmanNode left, HuffmanNode right)
        implements Comparable<HuffmanNode> {

    private static final Comparator<HuffmanNode> COMPARATOR =
            Comparator.comparingLong(HuffmanNode::frequency).thenComparingInt(HuffmanNode::symbol);

    public static HuffmanNode leaf(int symbol, long frequency) {
        Checks.requireValidSymbol(symbol);
        Checks.requireValidFrequency(frequency);
        return new HuffmanNode(symbol, frequency, null, null);
    }

    public static HuffmanNode node(long frequency, HuffmanNode left, HuffmanNode right) {
        Checks.requireValidFrequency(frequency);
        Objects.requireNonNull(left, "Left node cannot be null.");
        Objects.requireNonNull(right, "Right node cannot be null.");
        Checks.require(
                frequency == left.frequency() + right.frequency(),
                "Node frequency must be the sum of both children's frequency.");
        return new HuffmanNode(-1, frequency, left, right);
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    @Override
    public int compareTo(HuffmanNode other) {
        return COMPARATOR.compare(this, other);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }

        HuffmanNode node = (HuffmanNode) obj;
        return (symbol == node.symbol() && frequency == node.frequency());
    }

    @Override
    public int hashCode() {
        return symbol;
    }
}
