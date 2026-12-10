package io.huffman.format;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanHeaderReaderTest {

    private static final int CONSTANT_HEADER_SIZE = 23;

    @Test
    @DisplayName("Should reject null bytes")
    void readHeaderShouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanHeaderReader.readHeader(null)
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject insufficient data for magic number")
    void readHeaderShouldRejectInsufficientMagicNumber() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(new byte[3])
        );
        assertEquals("Not enough data left to extract.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject invalid magic number")
    void readHeaderShouldRejectInvalidMagicNumber() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 0);
        bytes[0] = 0;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Magic number does not match HUFF.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject insufficient data for version")
    void readHeaderShouldRejectInsufficientVersion() {
        byte[] bytes = {72, 85, 70, 70};

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Not enough data left to extract.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject unsupported version")
    void readHeaderShouldRejectUnsupportedVersion() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION + 1, 0, new int[0], new long[0], 0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Version not supported.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject insufficient data for original size")
    void readHeaderShouldRejectInsufficientOriginalSize() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 0);
        byte[] copiedBytes = Arrays.copyOf(bytes, 5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(copiedBytes)
        );
        assertEquals("Not enough data left to extract.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject insufficient data for symbol count")
    void readHeaderShouldRejectInsufficientSymbolCount() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 0);
        byte[] copiedBytes = Arrays.copyOf(bytes, 12);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(copiedBytes)
        );
        assertEquals("Not enough data left to extract.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject symbol count greater than 256")
    void readHeaderShouldRejectInvalidSymbolCount() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 0);
        ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN).putShort(13, (short) 257);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Symbol count must be within 0..256.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject insufficient frequency entries")
    void readHeaderShouldRejectInsufficientFrequencies() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 1, new int[]{65}, new long[]{1}, 1);
        byte[] copiedBytes = Arrays.copyOf(bytes, CONSTANT_HEADER_SIZE);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(copiedBytes)
        );
        assertEquals("Not enough data left to extract.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject duplicate symbols")
    void readHeaderShouldRejectDuplicateSymbols() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 2, new int[]{65, 65}, new long[]{1, 1}, 2);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Duplicate symbol found.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject zero frequency")
    void readHeaderShouldRejectZeroFrequency() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 1, new int[]{65}, new long[]{0}, 0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Frequency must be positive.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative frequency")
    void readHeaderShouldRejectNegativeFrequency() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 1, new int[]{65}, new long[]{-1}, 0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Frequency must be positive.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject insufficient data for encoded bit size")
    void readHeaderShouldRejectInsufficientEncodedBitSize() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 0);
        byte[] copiedBytes = Arrays.copyOf(bytes, bytes.length - 1);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(copiedBytes)
        );
        assertEquals("Not enough data left to extract.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject negative encoded bit size")
    void readHeaderShouldRejectNegativeEncodedBitSize() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], -1);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Encoded bit size cannot be negative.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject frequencies inconsistent with original size")
    void readHeaderShouldRejectInconsistentFrequencies() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 2, new int[]{65}, new long[]{1}, 2);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Frequencies sum must be the original size.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject payloads with an incorrect size")
    void readHeaderShouldRejectPayloadSizeMismatch() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 1);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Payload size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject payloads containing additional bytes")
    void readHeaderShouldRejectAdditionalPayloadBytes() {
        byte[] header = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 1, new int[]{65}, new long[]{1}, 1);
        byte[] bytes = appendPayload(header, new byte[]{0x00, 0x00});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Payload size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject payloads with missing bytes")
    void readHeaderShouldRejectMissingPayloadBytes() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 1, new int[]{65}, new long[]{1}, 9);
        byte[] fileBytes = appendPayload(bytes, new byte[]{0x00});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(fileBytes)
        );
        assertEquals("Payload size does not match.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject non-zero padding bits")
    void readHeaderShouldRejectNonZeroPaddingBits() {
        byte[] header = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 1, new int[]{65}, new long[]{1}, 1);
        byte[] bytes = appendPayload(header, new byte[]{0x01});

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanHeaderReader.readHeader(bytes)
        );
        assertEquals("Padding bits must be zero.", exception.getMessage());
    }

    @Test
    @DisplayName("Should read an empty header")
    void readHeaderShouldReadEmptyHeader() {
        byte[] bytes = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 0);
        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(bytes);

        assertEquals(HuffmanHeader.CURRENT_VERSION, result.header().version());
        assertEquals(0, result.header().originalSize());
        assertArrayEquals(new long[256], result.header().frequencies());
        assertEquals(0, result.header().encodedBitSize());
        assertEquals(CONSTANT_HEADER_SIZE, result.dataOffset());
    }

    @Test
    @DisplayName("Should read a header with one symbol")
    void readHeaderShouldReadSingleSymbolHeader() {
        byte[] header = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 5, new int[]{65}, new long[]{5}, 5);
        byte[] bytes = appendPayload(header, new byte[]{0x00});
        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(bytes);

        assertEquals(5, result.header().originalSize());
        assertEquals(5, result.header().frequencies()[65]);
        assertEquals(5, result.header().encodedBitSize());
        assertEquals(header.length, result.dataOffset());
    }

    @Test
    @DisplayName("Should read a header with multiple symbols")
    void readHeaderShouldReadMultipleSymbolsHeader() {
        byte[] header = createHeaderBytes(
                HuffmanHeader.CURRENT_VERSION,
                15,
                new int[]{0, 65, 255},
                new long[]{5, 7, 3},
                23
        );
        byte[] bytes = appendPayload(header, new byte[3]);
        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(bytes);

        assertEquals(15, result.header().originalSize());
        assertEquals(5, result.header().frequencies()[0]);
        assertEquals(7, result.header().frequencies()[65]);
        assertEquals(3, result.header().frequencies()[255]);
        assertEquals(23, result.header().encodedBitSize());
        assertEquals(header.length, result.dataOffset());
    }

    @Test
    @DisplayName("Should leave empty-tree consistency validation to the decompressor")
    void readHeaderShouldNotValidateEmptyTreeConsistency() {
        byte[] header = createHeaderBytes(HuffmanHeader.CURRENT_VERSION, 0, new int[0], new long[0], 1);
        byte[] bytes = appendPayload(header, new byte[]{0x00});
        HuffmanHeaderReadResult result = HuffmanHeaderReader.readHeader(bytes);

        assertEquals(0, result.header().originalSize());
        assertEquals(1, result.header().encodedBitSize());
        assertEquals(header.length, result.dataOffset());
    }

    private static byte[] createHeaderBytes(int version, long originalSize, int[] symbols, long[] frequencies, long encodedBitSize) {
        ByteBuffer buffer = ByteBuffer
                .allocate(CONSTANT_HEADER_SIZE + symbols.length * HuffmanHeader.FREQUENCY_ENTRY_SIZE)
                .order(ByteOrder.BIG_ENDIAN);

        buffer.put(new byte[]{72, 85, 70, 70});
        buffer.put((byte) version);
        buffer.putLong(originalSize);
        buffer.putShort((short) symbols.length);

        for (int i = 0; i < symbols.length; i++) {
            buffer.put((byte) symbols[i]);
            buffer.putLong(frequencies[i]);
        }

        buffer.putLong(encodedBitSize);
        return buffer.array();
    }

    private static byte[] appendPayload(byte[] header, byte[] payload) {
        byte[] bytes = Arrays.copyOf(header, header.length + payload.length);
        System.arraycopy(payload, 0, bytes, header.length, payload.length);
        return bytes;
    }
}
