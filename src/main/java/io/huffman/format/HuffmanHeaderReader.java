package io.huffman.format;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;
import java.util.Objects;

import io.huffman.common.Checks;

public final class HuffmanHeaderReader {

    private static final byte[] HUFF = {72, 85, 70, 70};
    private static final int ENCODED_BIT_SIZE = 8;

    public static HuffmanHeaderReadResult readHeader(byte[] bytes) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);

        requireValidHuff(buffer);
        int version = extractVersion(buffer);
        long originalSize = extractOriginalSize(buffer);
        int symbolCount = extractSymbolCount(buffer);
        long[] frequencies = extractFrequencies(buffer, symbolCount);
        long encodedBitSize = extractEncodedBitSize(buffer);
        HuffmanHeader header = new HuffmanHeader(version, originalSize, frequencies, encodedBitSize);

        HuffmanHeaderReadResult result = new HuffmanHeaderReadResult(header, buffer.position());
        requireValidPayload(bytes, result);
        return result;
    }

    private static void requireValidHuff(ByteBuffer buffer) {
        requireEnoughRemainingBytes(4, buffer);
        byte[] magicNumber = new byte[4];
        buffer.get(magicNumber);
        Checks.require(Arrays.equals(magicNumber, HUFF), "Magic number does not match HUFF.");
    }

    private static int extractVersion(ByteBuffer buffer) {
        requireEnoughRemainingBytes(1, buffer);
        int version = Byte.toUnsignedInt(buffer.get());
        Checks.require(version == HuffmanHeader.CURRENT_VERSION, "Version not supported.");
        return version;
    }

    private static long extractOriginalSize(ByteBuffer buffer) {
        requireEnoughRemainingBytes(8, buffer);
        return buffer.getLong();
    }

    private static int extractSymbolCount(ByteBuffer buffer) {
        requireEnoughRemainingBytes(2, buffer);
        int symbolCount = Short.toUnsignedInt(buffer.getShort());
        Checks.require(symbolCount <= 256, "Symbol count must be within 0..256.");
        return symbolCount;
    }

    private static long[] extractFrequencies(ByteBuffer buffer, int symbolCount) {
        int required = symbolCount * HuffmanHeader.FREQUENCY_ENTRY_SIZE + ENCODED_BIT_SIZE;
        requireEnoughRemainingBytes(required, buffer);
        long[] frequencies = new long[256];

        for (int i = 0; i < symbolCount; i++) {
            int symbol = Byte.toUnsignedInt(buffer.get());
            long frequency = buffer.getLong();

            Checks.require(frequencies[symbol] == 0, "Duplicate symbol found.");
            Checks.require(frequency > 0, "Frequency must be positive.");
            frequencies[symbol] = frequency;
        }
        return frequencies;
    }

    private static long extractEncodedBitSize(ByteBuffer buffer) {
        requireEnoughRemainingBytes(8, buffer);
        long encodedBitSize = buffer.getLong();
        Checks.require(encodedBitSize >= 0, "Encoded bit size cannot be negative.");
        return encodedBitSize;
    }

    private static void requireEnoughRemainingBytes(int requiredBytes, ByteBuffer buffer) {
        Checks.require(requiredBytes >= 1, "At least one byte must be required.");
        Objects.requireNonNull(buffer, "Buffer cannot be null.");
        Checks.require(buffer.remaining() >= requiredBytes, "Not enough data left to extract.");
    }

    private static void requireValidPayload(byte[] bytes, HuffmanHeaderReadResult result) {
        long encodedBitSize = result.header().encodedBitSize();
        long expectedPayloadSize = determinePayloadSize(encodedBitSize);
        long actualPayloadSize = bytes.length - (long) result.dataOffset();

        Checks.require(actualPayloadSize == expectedPayloadSize, "Payload size does not match.");
        requireValidPadding(bytes, result.dataOffset(), encodedBitSize);
    }

    private static long determinePayloadSize(long encodedBitSize) {
        long payloadSize = encodedBitSize / 8;
        return payloadSize + ((encodedBitSize % 8 == 0) ? 0 : 1);
    }

    private static void requireValidPadding(byte[] bytes, long dataOffset, long encodedBitSize) {
        int remainingBits = (int) (encodedBitSize % 8);
        if (remainingBits == 0) {
            return;
        }

        long payloadByteSize = (encodedBitSize >>> 3) + 1;
        int lastPayloadIndex = Math.toIntExact(dataOffset + payloadByteSize - 1);

        int paddingSize = 8 - remainingBits;
        int paddingMask = (1 << paddingSize) - 1;
        int lastByte = Byte.toUnsignedInt(bytes[lastPayloadIndex]);
        Checks.require((lastByte & paddingMask) == 0, "Padding bits must be zero.");
    }

    private HuffmanHeaderReader() {
    }
}
