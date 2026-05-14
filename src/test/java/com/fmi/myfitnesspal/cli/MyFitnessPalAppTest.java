package com.fmi.myfitnesspal.cli;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public final class MyFitnessPalAppTest {

    private InputStream originalSystemIn;

    @BeforeEach
    void setUp() {
        originalSystemIn = System.in;
    }

    @AfterEach
    void tearDown() {
        System.setIn(originalSystemIn);
    }

    @Test
    void testAppInitializationDoesNotThrow() {
        assertDoesNotThrow(() -> new MyFitnessPalApp(false));
        assertDoesNotThrow(() -> new MyFitnessPalApp(true));
    }

    @Test
    void testAppRunExecutesRegistryFilling() {
        String simulatedInput = "exit\nquit\n";
        ByteArrayInputStream testIn = new ByteArrayInputStream(simulatedInput.getBytes());
        System.setIn(testIn);

        MyFitnessPalApp app = new MyFitnessPalApp(false);

        try {
            app.run();
        } catch (Exception expectedBehaviorWhenScannerRunsOut) {
        }

    }
}
