package com.codealpha.gradetracker.services;

import com.codealpha.gradetracker.models.*;

import java.util.*;
import java.util.stream.Collectors;

// AnalyticsService.java - The "smart" layer of the app.

public class AnalyticsService {

    private Classroom classroom;

    public AnalyticsService(Classroom classroom) {
        this.classroom = classroom;
    }


    //  Class-Wide Statistics

    /**
     * Builds a full statistical summary for the whole class.
     * Mean, median, std deviation - the works.
     */
    public ClassStats computeClassStats() {
        List<Student> students = classroom.getStudents();
        if (students.isEmpty()) return null;

        List<Double> gpas = students.stream()
                .map(Student::calculateGPA)
                .sorted()
                .collect(Collectors.toList());

        double mean   = gpas.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double median = computeMedian(gpas);
        double stdDev = computeStdDev(gpas, mean);
        double max    = gpas.stream().mapToDouble(Double::doubleValue).max().orElse(0);
        double min    = gpas.stream().mapToDouble(Double::doubleValue).min().orElse(0);

        return new ClassStats(mean, median, stdDev, max, min, gpas.size());
    }

    private double computeMedian(List<Double> sorted) {
        int n = sorted.size();
        if (n == 0) return 0;
        if (n % 2 == 0) return (sorted.get(n / 2 - 1) + sorted.get(n / 2)) / 2.0;
        return sorted.get(n / 2);
    }

    private double computeStdDev(List<Double> values, double mean) {
        if (values.size() < 2) return 0;
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - mean, 2))
                .average()
                .orElse(0);
        return Math.sqrt(variance);
    }


    //  Leaderboard - Top students, ranked

    /**
     * Returns a ranked list of students with their rank number.
     * Handles ties gracefully - tied students share a rank.
     */
    public List<RankedStudent> getLeaderboard() {
        List<Student> sorted = classroom.getStudents().stream()
                .sorted()
                .collect(Collectors.toList());

        List<RankedStudent> leaderboard = new ArrayList<>();
        int rank = 1;
        double prevGPA = -1;
        int sharedRank = 1;

        for (int i = 0; i < sorted.size(); i++) {
            Student s = sorted.get(i);
            double gpa = s.calculateGPA();

            if (i == 0) {
                sharedRank = 1;
            } else if (gpa < prevGPA) {
                sharedRank = rank;
            }
            // If gpa == prevGPA, keep the same sharedRank (tie!)

            leaderboard.add(new RankedStudent(sharedRank, s));
            prevGPA = gpa;
            rank++;
        }

        return leaderboard;
    }


    //  Subject Analysis — Which subjects are easiest/hardest?

    /**
     * Computes the average class score per subject.
     * This tells you if a subject is too hard (low avg) or easy.
     */
    public Map<String, Double> getSubjectAverages() {
        Map<String, List<Double>> subjectScores = new HashMap<>();

        for (Student s : classroom.getStudents()) {
            for (Map.Entry<String, List<Grade>> entry : s.getGradeBook().entrySet()) {
                String subject = entry.getKey();
                double avg = s.getSubjectAverage(subject);
                if (avg >= 0) {
                    subjectScores.computeIfAbsent(subject, k -> new ArrayList<>()).add(avg);
                }
            }
        }

        // Convert lists to averages
        Map<String, Double> result = new LinkedHashMap<>();
        subjectScores.entrySet().stream()
                .sorted(Map.Entry.<String, List<Double>>comparingByValue(
                        Comparator.comparingDouble(l -> -l.stream().mapToDouble(Double::doubleValue).average().orElse(0)))
                )
                .forEach(e -> {
                    double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0);
                    result.put(e.getKey(), Math.round(avg * 100.0) / 100.0);
                });

        return result;
    }

    /**
     * Which subject has the highest failure rate across students?
     * This is important for curriculum planning.
     */
    public String getHardestSubject() {
        Map<String, Double> avgs = getSubjectAverages();
        return avgs.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }

    public String getEasiestSubject() {
        Map<String, Double> avgs = getSubjectAverages();
        return avgs.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("N/A");
    }


    //  Grade Distribution - Bell curve, basically

    public Map<String, Integer> getDetailedGradeDistribution() {
        Map<String, Integer> dist = new LinkedHashMap<>();
        // Initialize all grades in order so they print nicely
        String[] grades = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "D-", "F"};
        for (String g : grades) dist.put(g, 0);

        for (Student s : classroom.getStudents()) {
            double avg = s.getOverallAverage();
            if (avg > 0) {
                String letter = s.getLetterGrade(avg);
                dist.merge(letter, 1, Integer::sum);
            }
        }
        return dist;
    }

    //  Smart Recommendations - AI lite advice generation

    /**
     * Generates personalized "smart tips" for a specific student
     * based on their data. Not real AI - just rule based logic 
     * but it reads like genuine feedback.
     */
    public List<String> generateStudentInsights(Student s) {
        List<String> insights = new ArrayList<>();
        double gpa = s.calculateGPA();
        double attendance = s.getAttendancePercentage();

        // GPA based insights
        if (gpa >= 3.7) {
            insights.add("🌟 Outstanding academic performance! You're on the Dean's List — keep it up.");
        } else if (gpa >= 3.0) {
            insights.add("👍 Solid GPA. Push a little harder and you could reach Dean's List territory.");
        } else if (gpa >= 2.0) {
            insights.add("📚 You're passing, but there's clear room to grow. Consider office hours or study groups.");
        } else {
            insights.add("🚨 GPA is below 2.0 — this is urgent. Please speak to an academic advisor ASAP.");
        }

        // Attendance insights
        if (attendance < 75 && s.getTotalClassesHeld() > 0) {
            insights.add("⚠️  Attendance is at " + attendance + "% — many schools require 75%+ to sit exams.");
        } else if (attendance >= 95 && s.getTotalClassesHeld() > 0) {
            insights.add("✅ Excellent attendance! Showing up is half the battle.");
        }

        // Weak subject insights
        List<String> weak = s.getWeakSubjects();
        if (!weak.isEmpty()) {
            insights.add("📉 Struggling in: " + String.join(", ", weak) + ". These need focused attention.");
        }

        // Best subject highlight
        String best = s.getBestSubject();
        if (!best.equals("N/A")) {
            double bestAvg = s.getSubjectAverage(best);
            insights.add("🏅 Strongest subject: " + best + " (avg: " + String.format("%.1f", bestAvg) + "%) — great work here!");
        }

        // Score gap insight
        double highest = s.getHighestScore();
        double lowest  = s.getLowestScore();
        if (highest - lowest > 30 && s.getGradeBook().size() > 1) {
            insights.add("📊 Large score gap (" + String.format("%.0f", lowest) + "–" + String.format("%.0f", highest) +
                    "%) — performance is inconsistent. Try to identify what makes your good days good.");
        }

        // Positive pass message
        if (s.isPassingAll() && gpa >= 2.0) {
            insights.add("✔️  Passing all subjects. Keep maintaining this foundation.");
        }

        return insights;
    }


    //  Inner Data Classes - simple containers for results

    public static class ClassStats {
        public final double mean, median, stdDev, max, min;
        public final int count;

        public ClassStats(double mean, double median, double stdDev, double max, double min, int count) {
            this.mean = mean; this.median = median; this.stdDev = stdDev;
            this.max = max; this.min = min; this.count = count;
        }
    }

    public static class RankedStudent {
        public final int rank;
        public final Student student;

        public RankedStudent(int rank, Student student) {
            this.rank = rank;
            this.student = student;
        }
    }
}
