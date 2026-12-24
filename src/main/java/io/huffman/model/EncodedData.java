package io.huffman.model;

import io.huffman.common.Checks;
import java.util.Objects;

public record EncodedData(long originalByteSize, long encodedBitSize, byte[] encodedBytes) {

    public EncodedData {
        Checks.require(originalByteSize >= 0, "Original byte size cannot be negative.");
        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
        encodedBytes =
                Objects.requireNonNull(encodedBytes, "Encoded bytes cannot be null.").clone();
        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
    }

    public static EncodedData ofEmpty() {
        return new EncodedData(0, 0, new byte[] {});
    }

    @Override
    public byte[] encodedBytes() {
        return encodedBytes.clone();
    }
}
