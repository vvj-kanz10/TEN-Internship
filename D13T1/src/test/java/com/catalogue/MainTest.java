package com.catalogue;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class MainTest {
    @Test void helpExitsZero() { assertEquals(0, Main.run(new String[]{"--help"})); }

    @Test void badCountGivesExitCode1() {
        assertEquals(1, Main.run(new String[]{"--count", "abc"}));
        assertEquals(1, Main.run(new String[]{"--count", "0"}));
    }

    @Test void unknownArgGivesExitCode1() { assertEquals(1, Main.run(new String[]{"--wat"})); }
}
