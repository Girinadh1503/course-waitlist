package com.assessment;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MainTest {

    @Test
    void shouldDemonstrateCourseEnrollmentAndWaitlistPromotion() {

        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try {
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            Main.main(new String[]{});

        } finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("Ram -> ENROLLED"));
        assertTrue(result.contains("Raj -> ENROLLED"));
        assertTrue(result.contains("Arjun -> WAITLISTED"));

        assertTrue(result.contains("Ram -> DROPPED"));

        // Arjun should be promoted after Ram drops.
        assertTrue(result.contains("Enrolled: 2"));
        assertTrue(result.contains("- Raj"));
        assertTrue(result.contains("- Arjun"));
        assertTrue(result.contains("No learners waiting."));
    }
}