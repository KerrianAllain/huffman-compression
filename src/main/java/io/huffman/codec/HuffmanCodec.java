package io.huffman.codec;

import io.huffman.algorithm.HuffmanNode;
import io.huffman.bit.BitReader;
import io.huffman.bit.BitWriter;
import io.huffman.common.Checks;
import io.huffman.model.EncodedData;
import java.util.Objects;

public final class HuffmanCodec {

    public static EncodedData encode(byte[] bytes, int[] codes) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Objects.requireNonNull(codes, "Codes cannot be null.");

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
        return new EncodedData(bytes.length, writer.bitSize(), writer.toByteArray());
    }

    public static byte[] decode(EncodedData encodedData, HuffmanNode root) {
        Objects.requireNonNull(encodedData, "Encoded data cannot be null.");
        Objects.requireNonNull(root, "Root cannot be null.");

        BitReader reader = new BitReader(encodedData.encodedBytes());
        BitWriter writer = new BitWriter();
        HuffmanNode node = root;

        for (long bitIndex = 0; bitIndex < encodedData.encodedBitSize(); bitIndex++) {
            if (!node.isLeaf()) {
                node = (reader.readBit() == 0) ? node.left() : node.right();
            }

            if (node.isLeaf()) {
                writer.writeBits(node.symbol(), Byte.SIZE - 1);
                node = root;
            }
        }

        byte[] decodedBytes = writer.toByteArray();
        Checks.require(
                decodedBytes.length == encodedData.originalByteSize(),
                "Decoded data byte size does not match with original byte size.");
        return decodedBytes;
    }

    private HuffmanCodec() {}
}
