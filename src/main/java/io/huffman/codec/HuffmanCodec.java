package io.huffman.codec;

import io.huffman.algorithm.HuffmanNode;
import io.huffman.bit.BitReader;
import io.huffman.bit.BitWriter;
import io.huffman.common.Checks;
import io.huffman.model.EncodedData;
import java.util.Objects;

public final class HuffmanCodec {

    public static EncodedData encode(byte[] bytes, int[] codes) {
        Checks.requireValidArraySize(codes.length, "Codes");
        if (bytes.length == 0) {
            return EncodedData.ofEmpty();
        }

        BitWriter writer = new BitWriter();
        for (byte b : bytes) {
            int code = codes[b & 0xFF];
            int leadingZeros = Integer.numberOfLeadingZeros(code);
            writer.writeBits(code, Integer.SIZE - 2 - leadingZeros);
        }

        long encodedBitSize = writer.bitSize();
        return new EncodedData(writer.toByteArray(), encodedBitSize);
    }

    public static byte[] decode(EncodedData data, HuffmanNode root) {
        Objects.requireNonNull(data, "Encoded data cannot be null.");
        Objects.requireNonNull(root, "Root cannot be null.");

        BitReader reader = new BitReader(data.encodedBytes());
        BitWriter writer = new BitWriter();
        HuffmanNode node = root;

        for (long bitIndex = 0; bitIndex < data.encodedBitSize(); bitIndex++) {
            if (!node.isLeaf()) {
                node = (reader.readBit() == 0) ? node.left() : node.right();
            }

            if (node.isLeaf()) {
                writer.writeBits(node.symbol(), Byte.SIZE - 1);
                node = root;
            }
        }
        return writer.toByteArray();
    }

    private HuffmanCodec() {}
}
