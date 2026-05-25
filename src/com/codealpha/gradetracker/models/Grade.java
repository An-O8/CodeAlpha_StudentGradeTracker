package com.codealpha.gradetracker.models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 *  Grade.java - A single grade entry.
 *
 *  We store the score, exam type and the date it happened.
 */
public class Grade {

    private double score;           // 0 to 100
    private String examType;        // "Quiz", "Midterm", "Final", "Assignment" etc
    private LocalDate date;         // When was this grade recorded?

    // Constructor
    public Grade(double score, String examType, LocalDate date) {
        // Clamp the score between 0 and 100 — just in case of bad input
        this.score = Math.max(0, Math.min(100, score));
        this.examType = examType;
        this.date = date;
    }

    /**
     * Human friendly display of this grade.
     * e.g. "Midterm | 87.5/100 | 15 Jan 2024"
     */
    @Override
    public String toString() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return String.format("%-12s | %5.1f/100 | %s", examType, score, date.format(fmt));
    }

    // Getters
    public double getScore() { return score; }
    public String getExamType() { return examType; }
    public LocalDate getDate() { return date; }

    // Update score if there was a data entry mistake
    public void setScore(double score) {
        this.score = Math.max(0, Math.min(100, score));
    }
}
