package io.huffman.format;

import java.util.Objects;

import io.huffman.common.Checks;

public record HuffmanHeaderReadResult(
        HuffmanHeader header,
        int dataOffset
        ) {

    public HuffmanHeaderReadResult {
        Objects.requireNonNull(header, "HuffmanHeader cannot be null.");
        Checks.require(dataOffset >= 0, "Data offset cannot be negative.");
    }
}
