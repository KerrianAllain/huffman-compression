package io.huffman.model;

import io.huffman.common.Checks;
import java.util.Objects;

public record EncodedData(byte[] encodedBytes, long encodedBitSize) {

    public EncodedData {
        encodedBytes =
                Objects.requireNonNull(encodedBytes, "Encoded bytes cannot be null.").clone();
        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
    }

    public static EncodedData ofEmpty() {
        return new EncodedData(new byte[] {}, 0);
    }

    @Override
    public byte[] encodedBytes() {
        return encodedBytes.clone();
    }
}
