package io.huffman.codec;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class HuffmanEncoderTest {

    @Test
    @DisplayName("Should reject null bytes")
    void shouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanEncoder.encode(null, new String[256])
        );
        assertEquals("Bytes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject null codes")
    void shouldRejectNullCodes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanEncoder.encode(new byte[]{}, null)
        );
        assertEquals("Codes cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject invalid codes length")
    void shouldRejectInvalidCodesLength() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanEncoder.encode(new byte[]{}, new String[255])
        );
        assertEquals("Codes array length must be 256 (got 255).", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject missing symbol code")
    void shouldRejectMissingSymbolCode() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanEncoder.encode(new byte[]{65}, new String[256])
        );
        assertEquals("Code cannot be null.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject empty symbol code")
    void shouldRejectEmptySymbolCode() {
        String[] codes = new String[256];
        codes[65] = "";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanEncoder.encode(new byte[]{65}, codes)
        );
        assertEquals("Code cannot be empty.", exception.getMessage());
    }

    @Test
    @DisplayName("Should reject non-binary codes")
    void shouldRejectNonBinaryCodes() {
        String[] codes = new String[256];
        codes[65] = "102";

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> HuffmanEncoder.encode(new byte[]{65}, codes)
        );
        assertEquals("Codes must contain only '0' and '1'.", exception.getMessage());
    }

    @Test
    @DisplayName("Should encode empty bytes")
    void shouldEncodeEmptyBytes() {
        assertArrayEquals(new byte[]{}, HuffmanEncoder.encode(new byte[]{}, new String[256]));
    }

    @ParameterizedTest(name = "[{index}] Should encode {0} bits")
    @MethodSource("encodingCases")
    void shouldEncodeBits(String code, byte[] expected) {
        String[] codes = new String[256];
        codes[65] = code;

        assertArrayEquals(expected, HuffmanEncoder.encode(new byte[]{65}, codes));
    }

    private static Stream<Arguments> encodingCases() {
        return Stream.of(
                Arguments.of("0", new byte[]{0}),
                Arguments.of("1", new byte[]{(byte) 0b10000000}),
                Arguments.of("1001100", new byte[]{(byte) 0b10011000}),
                Arguments.of("10110010", new byte[]{(byte) 0b10110010}),
                Arguments.of("101101001", new byte[]{(byte) 0b10110100, (byte) 0b10000000}),
                Arguments.of("1011010010110100", new byte[]{(byte) 0b10110100, (byte) 0b10110100})
        );
    }

    @Test
    @DisplayName("Should combine codes from multiple symbols")
    void shouldCombineCodesFromMultipleSymbols() {
        byte[] bytes = {64, 65, 66};
        String[] codes = new String[256];
        codes[64] = "10";
        codes[65] = "011";
        codes[66] = "00";

        assertArrayEquals(
                new byte[]{(byte) 0b10011000},
                HuffmanEncoder.encode(bytes, codes)
        );
    }

    @Test
    @DisplayName("Should encode symbols with unsigned byte values")
    void shouldEncodeSymbolsWithUnsignedByteValues() {
        byte[] bytes = {(byte) 128, (byte) 255};
        String[] codes = new String[256];
        codes[128] = "10";
        codes[255] = "01";

        assertArrayEquals(
                new byte[]{(byte) 0b10010000},
                HuffmanEncoder.encode(bytes, codes)
        );
    }
}
