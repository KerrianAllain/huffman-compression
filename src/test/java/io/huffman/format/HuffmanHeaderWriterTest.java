package io.huffman.format;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanHeaderWriterTest {

    @Test
    @DisplayName("Should reject null header")
    void writeHeaderShouldRejectNullHeader() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanHeaderWriter.writeHeader(null)
        );
        assertEquals("HuffmanHeader cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should write an empty header")
    void writeHeaderShouldWriteEmptyHeader() {
        HuffmanHeader header = new HuffmanHeader(1, 0, new long[256], 0);
        byte[] bytes = HuffmanHeaderWriter.writeHeader(header);
        assertEquals(23, bytes.length);
        assertArrayEquals(new byte[]{72, 85, 70, 70}, Arrays.copyOf(bytes, 4));

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        assertEquals(1, Byte.toUnsignedInt(buffer.get(4)));
        assertEquals(0, buffer.getLong(5));
        assertEquals(0, Short.toUnsignedInt(buffer.getShort(13)));
        assertEquals(0, buffer.getLong(15));
    }

    @Test
    @DisplayName("Should write a header with one symbol")
    void writeHeaderShouldWriteSingleSymbolHeader() {
        long[] frequencies = new long[256];
        frequencies[65] = 5;

        HuffmanHeader header = new HuffmanHeader(1, 5, frequencies, 5);
        byte[] bytes = HuffmanHeaderWriter.writeHeader(header);
        assertEquals(32, bytes.length);

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        assertEquals(1, Short.toUnsignedInt(buffer.getShort(13)));
        assertEquals(65, Byte.toUnsignedInt(buffer.get(15)));
        assertEquals(5, buffer.getLong(16));
        assertEquals(5, buffer.getLong(24));
    }

    @Test
    @DisplayName("Should write a header with multiple symbols")
    void writeHeaderShouldWriteMultipleSymbolsHeader() {
        long[] frequencies = new long[256];
        frequencies[0] = 5;
        frequencies[65] = 7;
        frequencies[255] = 3;

        HuffmanHeader header = new HuffmanHeader(1, 15, frequencies, 23);
        byte[] bytes = HuffmanHeaderWriter.writeHeader(header);
        assertEquals(50, bytes.length);

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        assertEquals(3, Short.toUnsignedInt(buffer.getShort(13)));
        assertEquals(0, Byte.toUnsignedInt(buffer.get(15)));
        assertEquals(5, buffer.getLong(16));
        assertEquals(65, Byte.toUnsignedInt(buffer.get(24)));
        assertEquals(7, buffer.getLong(25));
        assertEquals(255, Byte.toUnsignedInt(buffer.get(33)));
        assertEquals(3, buffer.getLong(34));
        assertEquals(23, buffer.getLong(42));
    }

    @Test
    @DisplayName("Should write symbols in ascending order")
    void writeHeaderShouldWriteSymbolsInAscendingOrder() {
        long[] frequencies = new long[256];
        frequencies[255] = 1;
        frequencies[0] = 1;
        frequencies[65] = 1;

        HuffmanHeader header = new HuffmanHeader(1, 3, frequencies, 5);
        byte[] bytes = HuffmanHeaderWriter.writeHeader(header);

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        assertEquals(0, Byte.toUnsignedInt(buffer.get(15)));
        assertEquals(65, Byte.toUnsignedInt(buffer.get(24)));
        assertEquals(255, Byte.toUnsignedInt(buffer.get(33)));
    }

    @Test
    @DisplayName("Should write all 256 symbols")
    void writeHeaderShouldWriteAllSymbols() {
        long[] frequencies = new long[256];
        Arrays.fill(frequencies, 1);

        HuffmanHeader header = new HuffmanHeader(1, 256, frequencies, 2048);
        byte[] bytes = HuffmanHeaderWriter.writeHeader(header);
        assertEquals(23 + 256 * 9, bytes.length);

        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
        assertEquals(256, Short.toUnsignedInt(buffer.getShort(13)));

        for (int symbol = 0; symbol < 256; symbol++) {
            int offset = 15 + symbol * 9;
            assertEquals(symbol, Byte.toUnsignedInt(buffer.get(offset)));
            assertEquals(1, buffer.getLong(offset + 1));
        }
        assertEquals(2048, buffer.getLong(bytes.length - 8));
    }

    @Test
    @DisplayName("Should produce a header compatible with the reader")
    void writeHeaderShouldBeCompatibleWithReader() {
        long[] frequencies = new long[256];
        frequencies[12] = 10;
        frequencies[65] = 20;
        frequencies[255] = 30;

        HuffmanHeader header = new HuffmanHeader(1, 60, frequencies, 90);
        byte[] headerBytes = HuffmanHeaderWriter.writeHeader(header);
        byte[] fileBytes = Arrays.copyOf(headerBytes, headerBytes.length + 12);

        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(fileBytes);
        assertEquals(header.version(), result.header().version());
        assertEquals(header.originalSize(), result.header().originalSize());
        assertArrayEquals(header.frequencies(), result.header().frequencies());
        assertEquals(header.encodedBitSize(), result.header().encodedBitSize());
        assertEquals(headerBytes.length, result.dataOffset());
    }
}
