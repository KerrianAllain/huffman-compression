package io.huffman.bit;

import java.io.ByteArrayOutputStream;

public final class BitWriter {

    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private int currentByte = 0;
    private int bitPosition = 0;

    public void writeBits(int bits, int startPosition) {
        for (int bit = startPosition; bit >= 0; bit--) {
            writeBit((bits >>> bit) & 1);
        }
    }

    public byte[] toByteArray() {
        if (bitPosition > 0) {
            flushByte(currentByte << (Byte.SIZE - bitPosition));
        }
        return output.toByteArray();
    }

    public long bitSize() {
        return (long) output.size() * Byte.SIZE + bitPosition;
    }

    private void writeBit(int bit) {
        currentByte = (currentByte << 1) | bit;
        bitPosition++;

        if (bitPosition == Byte.SIZE) {
            flushByte(currentByte);
        }
    }

    private void flushByte(int b) {
        output.write(b);
        currentByte = 0;
        bitPosition = 0;
    }
}
