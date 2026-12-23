package io.huffman.bit;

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
}
