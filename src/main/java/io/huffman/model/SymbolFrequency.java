package io.huffman.model;

import io.huffman.common.Checks;

public record SymbolFrequency(
        int symbol,
        long frequency
        ) {

    public SymbolFrequency {
        Checks.require(0 <= symbol && symbol <= 255, "Symbol must be within 0..255.");
        Checks.require(frequency > 0, "Frequency must be positive.");
    }
}
