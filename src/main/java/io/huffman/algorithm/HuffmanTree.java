package io.huffman.algorithm;

import io.huffman.common.Checks;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Queue;

public final class HuffmanTree {

    public static Optional<HuffmanNode> buildTree(long[] frequencies) {
        Checks.requireValidFrequenciesArray(frequencies);
        Queue<HuffmanNode> queue = initializeQueue(frequencies);

        processNodeMerges(queue);
        return Optional.of(queue.poll());
    }

    public static int[] getCodes(Optional<HuffmanNode> root) {
        int[] codes = new int[256];

        if (root.isPresent()) {
            processNodeMatches(root.get(), codes, 1);
        }
        return codes;
    }

    private static Queue<HuffmanNode> initializeQueue(long[] frequencies) {
        Queue<HuffmanNode> queue = new PriorityQueue<>();
        for (int symbol = 0; symbol < frequencies.length; symbol++) {
            long frequency = frequencies[symbol];
            if (frequency != 0) {
                Checks.requireValidFrequency(frequency);
                boolean offered = queue.offer(HuffmanNode.leaf(symbol, frequency));
                Checks.require(offered, "Queue could not be offered a node.");
            }
        }
        return queue;
    }

    private static void processNodeMerges(Queue<HuffmanNode> queue) {
        while (queue.size() > 1) {
            HuffmanNode first = queue.poll();
            HuffmanNode second = queue.poll();
            long frequency = first.frequency() + second.frequency();
            boolean offered = queue.offer(HuffmanNode.node(frequency, first, second));
            Checks.require(offered, "Queue could not be offered a node.");
        }
    }

    private static void processNodeMatches(HuffmanNode root, int[] codes, int path) {
        if (root.isLeaf()) {
            codes[root.symbol()] = path;
            return;
        }

        processNodeMatches(root.left(), codes, (path << 1));
        processNodeMatches(root.right(), codes, (path << 1) | 1);
    }

    private HuffmanTree() {}
}
