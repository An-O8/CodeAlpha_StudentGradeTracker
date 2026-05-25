package com.codealpha.gradetracker.utils;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ============================================================
 *  IDGenerator.java — Generates clean, readable unique IDs.
 *
 *  UUIDs like "a3f2c1d4-..." are ugly and hard to say out loud.
 *  This class generates IDs like "STU-2024-001" that are:
 *  - Human-readable
 *  - Year-aware (useful for multi-year systems)
 *  - Sequential within a session
 *
 *  Note: Counter resets on restart — for a real production system
 *  you'd persist the counter, but for this project it's fine.
 * ============================================================
 */
public class IDGenerator {

    // Atomic so it's thread-safe (won't be an issue here, but good habit)
    private static final AtomicInteger studentCounter  = new AtomicInteger(1);
    private static final AtomicInteger classCounter    = new AtomicInteger(1);

    private static final int currentYear = LocalDate.now().getYear();

    /**
     * Generates a student ID like "STU-2024-007"
     */
    public static String generateStudentId() {
        return String.format("STU-%d-%03d", currentYear, studentCounter.getAndIncrement());
    }

    /**
     * Resets the student counter to a specific starting point.
     * Useful when loading existing data from disk.
     */
    public static void setStudentCounter(int value) {
        studentCounter.set(value);
    }

    /**
     * Generates a class ID like "CLS-2024-001"
     */
    public static String generateClassId() {
        return String.format("CLS-%d-%03d", currentYear, classCounter.getAndIncrement());
    }
}
