package io.huffman.codec;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HuffmanEncoderTest {

    @Test
    @DisplayName("Should reject null bytes")
    void shouldRejectNullBytes() {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> HuffmanEncoder.encode(null, new String[]{})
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
    @DisplayName("Should encode bytes")
    void shouldEncodeBytes() {
        byte[] bytes = {64, 65, 66};
        String[] codes = new String[256];
        codes[64] = "10";
        codes[65] = "011";
        codes[66] = "00";

        String encoded = HuffmanEncoder.encode(bytes, codes);
        assertEquals("1001100", encoded);
    }
}
