package io.huffman.codec;

import java.io.ByteArrayOutputStream;
import java.util.Objects;

import io.huffman.common.Checks;

public final class HuffmanEncoder {

    private static final int BIT_SIZE = 8;

    private record EncoderState(int currentByte, int bitCount) {

    }

    public static byte[] encode(byte[] bytes, String[] codes) {
        Objects.requireNonNull(bytes, "Bytes cannot be null.");
        Objects.requireNonNull(codes, "Codes cannot be null.");
        Checks.require(codes.length == 256, "Codes length is invalid.");

        ByteArrayOutputStream encodedBytes = new ByteArrayOutputStream();
        EncoderState state = new EncoderState(0, 0);

        for (byte symbol : bytes) {
            String code = codes[symbol & 0xff];
            state = processCode(encodedBytes, code, state);
        }

        padCurrentByte(encodedBytes, state);
        return encodedBytes.toByteArray();
    }

    private static EncoderState processCode(ByteArrayOutputStream encodedBytes, String code, EncoderState state) {
        Objects.requireNonNull(code, "Code cannot be null.");
        Checks.require(!code.isEmpty(), "Code cannot be empty.");

        int currentByte = state.currentByte();
        int bitCount = state.bitCount();

        for (int i = 0; i < code.length(); i++) {
            char c = requireBinaryBit(code.charAt(i));
            int bit = (c == '0') ? 0 : 1;

            currentByte = (currentByte << 1) | bit;
            bitCount++;

            if (bitCount == BIT_SIZE) {
                encodedBytes.write(currentByte);
                currentByte = 0;
                bitCount = 0;
            }
        }
        return new EncoderState(currentByte, bitCount);
    }

    private static char requireBinaryBit(char c) {
        Checks.require(c == '0' || c == '1', "Codes must contain only '0' and '1'.");
        return c;
    }

    private static void padCurrentByte(ByteArrayOutputStream encodedBytes, EncoderState state) {
        if (state.bitCount() == 0) {
            return;
        }

        int paddedByte = state.currentByte() << (BIT_SIZE - state.bitCount());
        encodedBytes.write(paddedByte);
    }

    private HuffmanEncoder() {
    }
}
