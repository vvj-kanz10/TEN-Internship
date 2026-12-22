package com.catalogue.util;

/** Tiny timer for the timing report. */
public final class Stopwatch {
    private final long start = System.nanoTime();

    public static Stopwatch start() { return new Stopwatch(); }

    public double elapsedMillis() { return (System.nanoTime() - start) / 1_000_000.0; }
}
