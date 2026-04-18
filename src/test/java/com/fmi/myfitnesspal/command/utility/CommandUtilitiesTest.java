package com.fmi.myfitnesspal.command.utility;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommandUtilitiesTest {

    @Test
    void testFormatTimeDurationUnderOneHour() {
        assertEquals("0 min", CommandUtilities.formatTimeDuration(0));
        assertEquals("45 min", CommandUtilities.formatTimeDuration(45));
        assertEquals("59 min", CommandUtilities.formatTimeDuration(59));
    }

    @Test
    void testFormatTimeDurationOverOneHour() {
        assertEquals("1h 0min", CommandUtilities.formatTimeDuration(60));
        assertEquals("1h 30min", CommandUtilities.formatTimeDuration(90));
        assertEquals("2h 5min", CommandUtilities.formatTimeDuration(125));
    }
}
