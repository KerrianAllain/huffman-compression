package io.huffman.common;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Checks")
class ChecksTest {

    @Test
    @DisplayName("Should accept a valid condition")
    void requireShouldAcceptValidCondition() {
        assertDoesNotThrow(() -> Checks.require(true, "Invalid condition."));
    }

    @Test
    @DisplayName("Should reject an invalid condition")
    void requireShouldRejectInvalidCondition() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> Checks.require(false, "Invalid condition.")
        );
        assertEquals("Invalid condition.", exception.getMessage());
    }
}
