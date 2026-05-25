package com.codealpha.gradetracker.reports;

import com.codealpha.gradetracker.models.*;
import com.codealpha.gradetracker.services.AnalyticsService;
import com.codealpha.gradetracker.utils.ConsoleUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

//  ReportGenerator.java - Turns data into readable reports.

public class ReportGenerator {

    private Classroom classroom;
    private AnalyticsService analytics;

    // Date formatter used throughout - consistent look across all reports
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy");

    public ReportGenerator(Classroom classroom) {
        this.classroom = classroom;
        this.analytics = new AnalyticsService(classroom);
    }


    //  Individual Student Report

    public void printStudentReport(Student s) {
        ConsoleUtils.printDoubleDivider();
        System.out.println(ConsoleUtils.BOLD + ConsoleUtils.BRIGHT_WHITE +
                "  📋  STUDENT REPORT CARD" + ConsoleUtils.RESET);
        ConsoleUtils.printDoubleDivider();

        // Basic Info Block
        System.out.printf("  %-18s %s%s%s%n", "Name:",
                ConsoleUtils.BOLD, s.getName(), ConsoleUtils.RESET);
        System.out.printf("  %-18s %s%n", "Student ID:", s.getStudentId());
        System.out.printf("  %-18s %s%n", "Email:", s.getEmail());
        System.out.printf("  %-18s %s (Age %d)%n", "Major:", s.getMajor(), s.getAge());
        System.out.printf("  %-18s %s%n", "Enrolled:", s.getEnrollmentDate().format(DATE_FMT));
        System.out.printf("  %-18s %s%n", "Report Date:", LocalDate.now().format(DATE_FMT));

        ConsoleUtils.printDivider();

        // Academic Summary
        System.out.println(ConsoleUtils.BOLD + "  📊 ACADEMIC SUMMARY" + ConsoleUtils.RESET);
        System.out.println();

        double gpa = s.calculateGPA();
        double overall = s.getOverallAverage();
        String letter = s.getLetterGrade(overall);

        System.out.printf("  %-18s %s%n", "Overall Average:",
                ConsoleUtils.progressBar(overall, 20) + String.format("  (%.1f%%)", overall));
        System.out.printf("  %-18s %s%n", "GPA (4.0 Scale):", ConsoleUtils.colorizeGPA(gpa));
        System.out.printf("  %-18s %s%n", "Letter Grade:", ConsoleUtils.colorizeGrade(letter));
        System.out.printf("  %-18s %s%n", "Standing:", s.getAcademicStanding());
        System.out.printf("  %-18s %.1f / %.1f%n", "Score Range:",
                s.getLowestScore(), s.getHighestScore());
        System.out.printf("  %-18s %s%n", "Best Subject:",
                ConsoleUtils.BRIGHT_GREEN + s.getBestSubject() + ConsoleUtils.RESET);

        ConsoleUtils.printDivider();

        // Subject Breakdown
        System.out.println(ConsoleUtils.BOLD + "  📚 SUBJECT BREAKDOWN" + ConsoleUtils.RESET);
        System.out.println();

        if (s.getGradeBook().isEmpty()) {
            ConsoleUtils.info("No grades recorded yet.");
        } else {
            for (Map.Entry<String, List<Grade>> entry : s.getGradeBook().entrySet()) {
                String subject = entry.getKey();
                List<Grade> grades = entry.getValue();
                double avg = s.getSubjectAverage(subject);
                String trend = s.getPerformanceTrend(subject);

                System.out.printf("  %s%-20s%s %s  %s%n",
                        ConsoleUtils.BOLD, subject + ":", ConsoleUtils.RESET,
                        ConsoleUtils.progressBar(avg, 15),
                        ConsoleUtils.DIM + trend + ConsoleUtils.RESET);

                // Indent individual grade entries
                for (Grade g : grades) {
                    System.out.println(ConsoleUtils.DIM + "    ↳ " + g.toString() + ConsoleUtils.RESET);
                }
                System.out.println();
            }
        }

        // Attendance
        if (s.getTotalClassesHeld() > 0) {
            ConsoleUtils.printDivider();
            System.out.println(ConsoleUtils.BOLD + "  🗓️  ATTENDANCE" + ConsoleUtils.RESET);
            System.out.println();
            System.out.printf("  %-18s %d / %d classes%n",
                    "Attended:", s.getClassesAttended(), s.getTotalClassesHeld());
            System.out.printf("  %-18s %s%n", "Rate:",
                    ConsoleUtils.progressBar(s.getAttendancePercentage(), 20));
        }

        // Teacher Remarks
        if (!s.getTeacherRemarks().isEmpty()) {
            ConsoleUtils.printDivider();
            System.out.println(ConsoleUtils.BOLD + "  💬 TEACHER REMARKS" + ConsoleUtils.RESET);
            System.out.println();
            for (String remark : s.getTeacherRemarks()) {
                System.out.println("  • " + ConsoleUtils.CYAN + remark + ConsoleUtils.RESET);
            }
        }

        // Smart Insights─
        ConsoleUtils.printDivider();
        System.out.println(ConsoleUtils.BOLD + "  🧠 SMART INSIGHTS" + ConsoleUtils.RESET);
        System.out.println();
        List<String> insights = analytics.generateStudentInsights(s);
        for (String insight : insights) {
            System.out.println("  " + insight);
        }

        ConsoleUtils.printDoubleDivider();
    }


    //  Class Summary Report

    public void printClassSummary() {
        ConsoleUtils.printDoubleDivider();
        System.out.println(ConsoleUtils.BOLD + ConsoleUtils.BRIGHT_WHITE +
                "  📊  CLASS PERFORMANCE SUMMARY" + ConsoleUtils.RESET);
        ConsoleUtils.printDoubleDivider();

        System.out.printf("  %-20s %s%n", "Class:", classroom.getClassName());
        System.out.printf("  %-20s %s%n", "Teacher:", classroom.getTeacherName());
        System.out.printf("  %-20s %s%n", "Semester:", classroom.getSemester());
        System.out.printf("  %-20s %d students%n", "Enrollment:", classroom.getStudentCount());
        System.out.printf("  %-20s %s%n", "Report Date:", LocalDate.now().format(DATE_FMT));

        ConsoleUtils.printDivider();

        if (classroom.getStudents().isEmpty()) {
            ConsoleUtils.warning("No students enrolled yet.");
            ConsoleUtils.printDoubleDivider();
            return;
        }

        // Class Stats
        AnalyticsService.ClassStats stats = analytics.computeClassStats();
        if (stats != null) {
            System.out.println(ConsoleUtils.BOLD + "  📈 CLASS STATISTICS (GPA)" + ConsoleUtils.RESET);
            System.out.println();
            System.out.printf("  %-20s %s%n",   "Class Average GPA:", ConsoleUtils.colorizeGPA(stats.mean));
            System.out.printf("  %-20s %.2f%n", "Median GPA:", stats.median);
            System.out.printf("  %-20s %.2f%n", "Std Deviation:", stats.stdDev);
            System.out.printf("  %-20s %s%n",   "Highest GPA:", ConsoleUtils.colorizeGPA(stats.max));
            System.out.printf("  %-20s %s%n",   "Lowest GPA:", ConsoleUtils.colorizeGPA(stats.min));
            System.out.printf("  %-20s %.1f%%%n","Pass Rate:", classroom.getPassRate());
        }

        ConsoleUtils.printDivider();

        // Grade Distribution Chart
        System.out.println(ConsoleUtils.BOLD + "  📊 GRADE DISTRIBUTION" + ConsoleUtils.RESET);
        System.out.println();

        Map<String, Integer> dist = analytics.getDetailedGradeDistribution();
        int maxCount = dist.values().stream().mapToInt(Integer::intValue).max().orElse(1);

        for (Map.Entry<String, Integer> entry : dist.entrySet()) {
            int count = entry.getValue();
            if (count == 0) continue; // Skip empty grades — keeps output clean

            int barLen = maxCount > 0 ? (int) ((double) count / maxCount * 20) : 0;
            System.out.printf("  %s%-4s%s %s %s%d%s%n",
                    ConsoleUtils.BOLD, entry.getKey() + ":", ConsoleUtils.RESET,
                    ConsoleUtils.colorizeGrade(entry.getKey()).replace(entry.getKey(), "█".repeat(Math.max(1, barLen))),
                    ConsoleUtils.DIM, count, " students" + ConsoleUtils.RESET);
        }

        ConsoleUtils.printDivider();

        // Subject Analysis
        Map<String, Double> subjectAvgs = analytics.getSubjectAverages();
        if (!subjectAvgs.isEmpty()) {
            System.out.println(ConsoleUtils.BOLD + "  📚 SUBJECT AVERAGES (Class-Wide)" + ConsoleUtils.RESET);
            System.out.println();
            for (Map.Entry<String, Double> entry : subjectAvgs.entrySet()) {
                System.out.printf("  %-22s %s%n",
                        entry.getKey() + ":",
                        ConsoleUtils.progressBar(entry.getValue(), 20));
            }

            System.out.println();
            System.out.printf("  %s%-22s%s %s%s%s%n",
                    ConsoleUtils.BOLD, "Easiest Subject:", ConsoleUtils.RESET,
                    ConsoleUtils.BRIGHT_GREEN, analytics.getEasiestSubject(), ConsoleUtils.RESET);
            System.out.printf("  %s%-22s%s %s%s%s%n",
                    ConsoleUtils.BOLD, "Hardest Subject:", ConsoleUtils.RESET,
                    ConsoleUtils.BRIGHT_RED, analytics.getHardestSubject(), ConsoleUtils.RESET);
        }

        ConsoleUtils.printDivider();

        // Students At Risk
        List<Student> atRisk = classroom.getStudentsAtRisk();
        if (!atRisk.isEmpty()) {
            System.out.println(ConsoleUtils.BOLD + ConsoleUtils.BRIGHT_RED +
                    "  🚨 STUDENTS NEEDING ATTENTION (GPA < 2.0):" + ConsoleUtils.RESET);
            System.out.println();
            for (Student s : atRisk) {
                System.out.printf("  • %s%-20s%s GPA: %s%n",
                        ConsoleUtils.BOLD, s.getName(), ConsoleUtils.RESET,
                        ConsoleUtils.colorizeGPA(s.calculateGPA()));
            }
        } else {
            ConsoleUtils.success("No students currently on academic warning!");
        }

        ConsoleUtils.printDoubleDivider();
    }


    //  Leaderboard

    public void printLeaderboard() {
        ConsoleUtils.printDoubleDivider();
        System.out.println(ConsoleUtils.BOLD + ConsoleUtils.BRIGHT_YELLOW +
                "  🏆  CLASS LEADERBOARD" + ConsoleUtils.RESET);
        ConsoleUtils.printDoubleDivider();
        System.out.println();

        List<AnalyticsService.RankedStudent> leaderboard = analytics.getLeaderboard();

        if (leaderboard.isEmpty()) {
            ConsoleUtils.warning("No students to rank yet.");
            return;
        }

        String[] headers = {"Rank", "Name", "Major", "GPA", "Grade", "Standing"};
        List<String[]> rows = new ArrayList<>();

        for (AnalyticsService.RankedStudent rs : leaderboard) {
            Student s = rs.student;
            String rankStr = getRankEmoji(rs.rank) + " #" + rs.rank;
            rows.add(new String[]{
                    rankStr,
                    s.getName(),
                    s.getMajor(),
                    String.format("%.2f", s.calculateGPA()),
                    s.getLetterGrade(s.getOverallAverage()),
                    s.getAcademicStanding()
            });
        }

        ConsoleUtils.printTable(headers, rows);
        System.out.println();

        // Special shoutout to valedictorian
        classroom.getValedictorian().ifPresent(v -> {
            System.out.println(ConsoleUtils.BOLD + ConsoleUtils.BRIGHT_YELLOW +
                    "  👑 Class Valedictorian: " + v.getName() +
                    " (GPA: " + String.format("%.2f", v.calculateGPA()) + ")" +
                    ConsoleUtils.RESET);
        });
    }

    private String getRankEmoji(int rank) {
        switch (rank) {
            case 1: return "🥇";
            case 2: return "🥈";
            case 3: return "🥉";
            default: return "  ";
        }
    }


    //  All Students Quick List

    public void printAllStudents() {
        ConsoleUtils.printDoubleDivider();
        System.out.println(ConsoleUtils.BOLD + "  👥  ALL STUDENTS" + ConsoleUtils.RESET);
        ConsoleUtils.printDoubleDivider();
        System.out.println();

        if (classroom.getStudents().isEmpty()) {
            ConsoleUtils.warning("No students enrolled yet. Add some first!");
            return;
        }

        String[] headers = {"ID", "Name", "Age", "Major", "GPA", "Grade", "Attendance", "Status"};
        List<String[]> rows = new ArrayList<>();

        for (Student s : classroom.getStudents()) {
            double avg = s.getOverallAverage();
            String attendance = s.getTotalClassesHeld() > 0
                    ? String.format("%.0f%%", s.getAttendancePercentage())
                    : "N/A";
            rows.add(new String[]{
                    s.getStudentId(),
                    s.getName(),
                    String.valueOf(s.getAge()),
                    s.getMajor(),
                    String.format("%.2f", s.calculateGPA()),
                    s.getLetterGrade(avg),
                    attendance,
                    s.isPassingAll() ? "✅ Passing" : "❌ Failing"
            });
        }

        ConsoleUtils.printTable(headers, rows);
    }
}
