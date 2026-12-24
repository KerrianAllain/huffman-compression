package io.huffman.model;

import io.huffman.common.Checks;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

public record FrequenciesData(int symbolCount, long[] frequencies) {

    private static final int HEADER_BYTES = Byte.BYTES;
    private static final int FREQUENCY_BYTES = Byte.BYTES + Long.BYTES;

    public FrequenciesData {
        ensureValidFrequencies(symbolCount, frequencies);
        frequencies = frequencies.clone();
    }

    public byte[] formatToBytes() {
        int requiredBytes = HEADER_BYTES + symbolCount * FREQUENCY_BYTES;
        ByteBuffer buffer = ByteBuffer.allocate(requiredBytes).order(ByteOrder.BIG_ENDIAN);

        buffer.put((byte) symbolCount);
        for (int symbol = 0; symbol < frequencies.length; symbol++) {
            long frequency = frequencies[symbol];
            if (frequency > 0) {
                buffer.put((byte) symbol);
                buffer.putLong(frequency);
            }
        }
        return buffer.array();
    }

    public static FrequenciesData fromRawBytes(ByteBuffer buffer) {
        Objects.requireNonNull(buffer, "Byte buffer cannot be null.");
        Checks.requireEnoughBytesRemaining(
                buffer.remaining(), HEADER_BYTES, "frequencies data header");

        int expectedSymbolCount = buffer.get();
        Checks.requireValidSymbol(expectedSymbolCount);

        int dataBytes = expectedSymbolCount * FREQUENCY_BYTES;
        Checks.requireEnoughBytesRemaining(buffer.remaining(), dataBytes, "frequencies data bytes");

        long[] frequencies = new long[256];
        for (int index = 0; index < expectedSymbolCount; index++) {
            int symbol = Checks.requireValidSymbol(Byte.toUnsignedInt(buffer.get()));
            long frequency = Checks.requireValidFrequency(buffer.getLong());
            Checks.require(frequencies[symbol] == 0, "Duplicate symbol found.");
            frequencies[symbol] = frequency;
        }
        return new FrequenciesData(expectedSymbolCount, frequencies);
    }

    private static long[] ensureValidFrequencies(int symbolCount, long[] frequencies) {
        Checks.require(symbolCount >= 0, "Symbol count cannot be negative.");
        Objects.requireNonNull(frequencies, "Frequencies cannot be null.");
        Checks.requireValidArraySize(frequencies.length, "Frequencies");

        int symbolsEncountered = 0;
        for (long frequency : frequencies) {
            Checks.requireValidFrequency(frequency);
            symbolsEncountered += (frequency > 0) ? 1 : 0;
        }

        Checks.require(symbolsEncountered == symbolCount, "Symbols frequency does not match.");
        return frequencies;
    }

    @Override
    public long[] frequencies() {
        return frequencies.clone();
    }
}
