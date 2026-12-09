package io.huffman.algorithm;

import java.util.Objects;
import java.util.Optional;

import io.huffman.common.Checks;
import io.huffman.model.HuffmanNode;

public final class HuffmanTree {

    public static Optional<HuffmanNode> build(long[] frequencies) {
        Checks.requireLengthOf(frequencies, 256, "Frequencies");
        BinaryHeap heap = buildHeap(frequencies);
        return buildNode(heap);
    }

    private static BinaryHeap buildHeap(long[] frequencies) {
        BinaryHeap heap = new BinaryHeap();
        for (int symbol = 0; symbol < frequencies.length; symbol++) {
            long frequency = frequencies[symbol];

            Checks.require(frequency >= 0, "Frequency cannot be negative.");
            if (frequency == 0) {
                continue;
            }

            heap.push(new HuffmanNode(symbol, frequency));
        }
        return heap;
    }

    private static Optional<HuffmanNode> buildNode(BinaryHeap heap) {
        Objects.requireNonNull(heap, "Heap cannot be null.");
        while (heap.size() > 1) {
            HuffmanNode x = heap.pop().orElseThrow();
            HuffmanNode y = heap.pop().orElseThrow();
            heap.push(new HuffmanNode(x, y));
        }
        return heap.pop();
    }

    private HuffmanTree() {
    }
}
