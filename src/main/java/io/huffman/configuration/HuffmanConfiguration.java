package io.huffman.configuration;

import io.huffman.bit.BitReader;
import io.huffman.common.Checks;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Objects;

public final class HuffmanConfiguration {

    private static final byte[] HUFFMAN = {72, 85, 70, 70, 77, 65, 78};
    private static final byte CURRENT_VERSION = 1;

    private static final int REQUIRED_BYTES = Byte.BYTES * HUFFMAN.length + Byte.BYTES;

    public static byte[] formatToBytes() {
        ByteBuffer buffer = ByteBuffer.allocate(REQUIRED_BYTES).order(ByteOrder.BIG_ENDIAN);
        buffer.put(HUFFMAN).put(CURRENT_VERSION);
        return buffer.array();
    }

    public static void ensureValidConfiguration(ByteBuffer buffer) {
        Objects.requireNonNull(buffer, "Byte buffer cannot be null.");
        Checks.requireEnoughBytesRemaining(buffer.remaining(), REQUIRED_BYTES, "configuration");

        byte[] huffmanBytes = BitReader.readBits(buffer, (long) HUFFMAN.length * Byte.SIZE);
        Checks.require(Arrays.equals(HUFFMAN, huffmanBytes), "Huffman ascii code does not match.");

        int version = buffer.get();
        Checks.require(version == CURRENT_VERSION, "Version does not match.");
    }

    private HuffmanConfiguration() {}
}
