package io.huffman.format;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public final class HuffmanHeaderWriter {

    private static final byte[] HUFF = {72, 85, 70, 70};
    private static final int CONSTANT_HEADER_SIZE = 23;

    public static byte[] writeHeader(HuffmanHeader header) {
        Objects.requireNonNull(header, "HuffmanHeader cannot be null.");

        long[] frequencies = header.frequencies();
        int symbolCount = determineSymbolCount(frequencies);
        int headerSize = CONSTANT_HEADER_SIZE + HuffmanHeader.FREQUENCY_ENTRY_SIZE * symbolCount;

        ByteBuffer buffer = ByteBuffer.allocate(headerSize).order(ByteOrder.BIG_ENDIAN);
        buffer.put(HUFF);
        buffer.put((byte) header.version());
        buffer.putLong(header.originalSize());
        buffer.putShort((short) symbolCount);
        addFrequencies(buffer, frequencies);
        buffer.putLong(header.encodedBitSize());
        return buffer.array();
    }

    private static int determineSymbolCount(long[] frequencies) {
        int symbolCount = 0;
        for (long frequency : frequencies) {
            symbolCount += (frequency > 0) ? 1 : 0;
        }
        return symbolCount;
    }

    private static void addFrequencies(ByteBuffer buffer, long[] frequencies) {
        for (int i = 0; i < frequencies.length; i++) {
            if (frequencies[i] > 0) {
                buffer.put((byte) i);
                buffer.putLong(frequencies[i]);
            }
        }
    }

    private HuffmanHeaderWriter() {
    }
}
