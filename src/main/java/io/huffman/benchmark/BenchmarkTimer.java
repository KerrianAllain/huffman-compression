package io.huffman.benchmark;

public final class BenchmarkTimer {

    private long startTime;
    private long elapsedTime;

    public void start() {
        startTime = System.nanoTime();
    }

    public long stop() {
        elapsedTime = System.nanoTime() - startTime;
        return elapsedTime;
    }

    public long elapsedTime() {
        return elapsedTime;
    }
}
