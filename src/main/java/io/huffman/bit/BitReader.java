package io.huffman.bit;

import io.huffman.common.Checks;
import java.nio.ByteBuffer;
import java.util.Objects;

public final class BitReader {

    private int bitPosition = Byte.SIZE - 1;
    private final byte[] bytes;
    private int byteIndex = 0;

    public BitReader(byte[] bytes) {
        this.bytes = Objects.requireNonNull(bytes, "Bytes cannot be null.");
    }

    public int readBit() {
        int bit = (bytes[byteIndex] >>> bitPosition) & 1;
        bitPosition--;

        if (bitPosition < 0) {
            bitPosition = Byte.SIZE - 1;
            byteIndex++;
        }
        return bit;
    }

    public boolean hasNext() {
        return byteIndex < bytes.length;
    }

    public static byte[] readBits(ByteBuffer buffer, long bitsToRead) {
        Objects.requireNonNull(buffer, "Byte buffer cannot be null.");
        Checks.require(bitsToRead >= 0, "Bits to read cannot be negative.");

        BitWriter writer = new BitWriter();
        long bitCount = 0;

        while (bitCount < bitsToRead && buffer.hasRemaining()) {
            int b = buffer.get() & 0xFF;

            if (bitCount + Byte.SIZE <= bitsToRead) {
                writer.writeBits(b, Byte.SIZE - 1);
                bitCount += Byte.SIZE;
                continue;
            }

            int bitsLeft = (int) (bitsToRead - bitCount);
            writer.writeBits(b >>> (Byte.SIZE - bitsLeft), bitsLeft - 1);
            bitCount += bitsLeft;
        }
        return writer.toByteArray();
    }
}
