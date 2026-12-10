package io.huffman.benchmark;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BenchmarkTimerTest {

    @Test
    @DisplayName("Should have zero elapsed time before starting")
    void elapsedTimeShouldInitiallyBeZero() {
        BenchmarkTimer timer = new BenchmarkTimer();
        assertEquals(0, timer.elapsedTime());
    }

    @Test
    @DisplayName("Should record elapsed time when stopped")
    void stopShouldRecordElapsedTime() {
        BenchmarkTimer timer = new BenchmarkTimer();

        timer.start();
        long elapsedTime = timer.stop();

        assertTrue(elapsedTime >= 0);
        assertEquals(elapsedTime, timer.elapsedTime());
    }

    @Test
    @DisplayName("Should reset the measurement when started again")
    void startShouldResetPreviousMeasurement() {
        BenchmarkTimer timer = new BenchmarkTimer();

        timer.start();
        timer.stop();

        timer.start();
        long elapsedTime = timer.stop();

        assertTrue(elapsedTime >= 0);
        assertEquals(elapsedTime, timer.elapsedTime());
    }
}
