package io.huffman.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SymbolFrequencyTest {

    @ParameterizedTest
    @ValueSource(ints = {-1, 256})
    @DisplayName("Should reject symbol outside 0..255 range")
    void shouldRejectSymbolOutOfRange(int invalidSymbol) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SymbolFrequency(invalidSymbol, 1L)
        );
        assertEquals("Symbol must be within 0..255.", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -1L})
    @DisplayName("Should reject non positive frequency")
    void shouldRejectNonPositiveFrequency(long invalidFrequency) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new SymbolFrequency(65, invalidFrequency)
        );
        assertEquals("Frequency must be positive.", exception.getMessage());
    }

    @Test
    @DisplayName("Should store the symbol and frequency including boundary values")
    void shouldStoreSymbolAndFrequency() {
        SymbolFrequency minSymbol = new SymbolFrequency(0, 1L);
        assertEquals(0, minSymbol.symbol());
        assertEquals(1L, minSymbol.frequency());

        SymbolFrequency maxSymbol = new SymbolFrequency(255, 5L);
        assertEquals(255, maxSymbol.symbol());
        assertEquals(5L, maxSymbol.frequency());
    }

    @Test
    @DisplayName("Should consider instances with identical values equal")
    void shouldConsiderIdenticalInstancesEqual() {
        SymbolFrequency first = new SymbolFrequency(65, 5L);
        SymbolFrequency second = new SymbolFrequency(65, 5L);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    @DisplayName("Should consider instances with different symbols unequal")
    void shouldConsiderDifferentSymbolsUnequal() {
        SymbolFrequency first = new SymbolFrequency(65, 5L);
        SymbolFrequency second = new SymbolFrequency(66, 5L);
        assertNotEquals(first, second);
    }

    @Test
    @DisplayName("Should consider instances with different frequencies unequal")
    void shouldConsiderDifferentFrequenciesUnequal() {
        SymbolFrequency first = new SymbolFrequency(65, 5L);
        SymbolFrequency second = new SymbolFrequency(65, 10L);
        assertNotEquals(first, second);
    }
}
