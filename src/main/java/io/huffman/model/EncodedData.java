package io.huffman.model;

import io.huffman.bit.BitReader;
import io.huffman.common.Checks;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public record EncodedData(long originalByteSize, long encodedBitSize, byte[] encodedBytes) {

    private static final int HEADER_BYTES = Long.BYTES * 2;

    public EncodedData {
        Checks.require(originalByteSize >= 0, "Original byte size cannot be negative.");
        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
        encodedBytes =
                Objects.requireNonNull(encodedBytes, "Encoded bytes cannot be null.").clone();
    }

    public byte[] formatToBytes() {
        int requiredBytes = HEADER_BYTES + encodedBytes.length;
        ByteBuffer buffer = ByteBuffer.allocate(requiredBytes).order(ByteOrder.BIG_ENDIAN);
        buffer.putLong(originalByteSize).putLong(encodedBitSize).put(encodedBytes);
        return buffer.array();
    }

    public static EncodedData fromRawBytes(ByteBuffer buffer) {
        Objects.requireNonNull(buffer, "Byte buffer cannot be null.");
        Checks.requireEnoughBytesRemaining(buffer.remaining(), HEADER_BYTES, "encoded data header");

        long originalByteSize = buffer.getLong();
        long encodedBitSize = buffer.getLong();

        int dataBytes = (int) ((encodedBitSize + Byte.SIZE - 1) / Byte.SIZE);
        Checks.requireEnoughBytesRemaining(buffer.remaining(), dataBytes, "encoded data bytes");

        byte[] encodedBytes = BitReader.readBits(buffer, encodedBitSize);
        return new EncodedData(originalByteSize, encodedBitSize, encodedBytes);
    }

    public static EncodedData ofEmpty() {
        return new EncodedData(0, 0, new byte[] {});
    }

    @Override
    public byte[] encodedBytes() {
        return encodedBytes.clone();
    }
}
