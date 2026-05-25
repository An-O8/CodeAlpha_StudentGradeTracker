package com.codealpha.gradetracker.models;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class Student implements Comparable<Student> {

    // Basic Identity
    private String studentId;       // Unique ID like "STU-2024-001"
    private String name;
    private String email;
    private int age;
    private String major;           // e.g. "Computer Science"
    private LocalDate enrollmentDate;

    // Academic Data
    // Key = Subject name, Value = list of grade entries over time
    private Map<String, List<Grade>> gradeBook;

    // Attendance (bonus feature!) 
    private int totalClassesHeld;
    private int classesAttended;

    // Notes / Remarks
    private List<String> teacherRemarks;  // Teachers can leave notes on a student

    //  Constructor - When a new student walks through 
    public Student(String studentId, String name, String email, int age, String major) {
        this.studentId = studentId;
        this.name = name;
        this.email = email;
        this.age = age;
        this.major = major;
        this.enrollmentDate = LocalDate.now();
        this.gradeBook = new LinkedHashMap<>();  // LinkedHashMap keeps insertion order
        this.teacherRemarks = new ArrayList<>();
        this.totalClassesHeld = 0;
        this.classesAttended = 0;
    }

    //  Grade Management - The core academic stuff

    /*
     * Adds a grade for a specific subject.
     * If the subject doesn't exist yet, we create a fresh list for it.
     * Pretty much like adding a test score to a subject folder.
     */
    public void addGrade(String subject, double score, String examType) {
        gradeBook.computeIfAbsent(subject, k -> new ArrayList<>());
        gradeBook.get(subject).add(new Grade(score, examType, LocalDate.now()));
    }

    /**
     * Returns the average score for a specific subject.
     * Returns -1 if the subject doesn't exist (so we can handle that cleanly).
     */
    public double getSubjectAverage(String subject) {
        if (!gradeBook.containsKey(subject) || gradeBook.get(subject).isEmpty()) {
            return -1;
        }
        return gradeBook.get(subject).stream()
                .mapToDouble(Grade::getScore)
                .average()
                .orElse(0.0);
    }

    // Overall GPA - averaged across ALL subjects, on a 4.0 scale.
    
    public double calculateGPA() {
        if (gradeBook.isEmpty()) return 0.0;

        double totalGPA = 0.0;
        int subjectCount = 0;

        for (String subject : gradeBook.keySet()) {
            double avg = getSubjectAverage(subject);
            if (avg >= 0) {
                totalGPA += convertToGPA(avg);
                subjectCount++;
            }
        }

        return subjectCount > 0 ? Math.round((totalGPA / subjectCount) * 100.0) / 100.0 : 0.0;
    }

    // Converts a 0–100 percentage score to a 4.0 GPA scale.

    public double convertToGPA(double percentage) {
        if (percentage >= 93) return 4.0;
        else if (percentage >= 90) return 3.7;
        else if (percentage >= 87) return 3.3;
        else if (percentage >= 83) return 3.0;
        else if (percentage >= 80) return 2.7;
        else if (percentage >= 77) return 2.3;
        else if (percentage >= 73) return 2.0;
        else if (percentage >= 70) return 1.7;
        else if (percentage >= 67) return 1.3;
        else if (percentage >= 63) return 1.0;
        else if (percentage >= 60) return 0.7;
        else return 0.0;  // Below 60 is a failing grade, unfortunately
    }

    /**
     * Letter grade for a percentage - the classic A/B/C/D/F system.
     * We also add +/- for more granularity, which is more realistic.
     */
    public String getLetterGrade(double percentage) {
        if (percentage >= 97) return "A+";
        else if (percentage >= 93) return "A";
        else if (percentage >= 90) return "A-";
        else if (percentage >= 87) return "B+";
        else if (percentage >= 83) return "B";
        else if (percentage >= 80) return "B-";
        else if (percentage >= 77) return "C+";
        else if (percentage >= 73) return "C";
        else if (percentage >= 70) return "C-";
        else if (percentage >= 67) return "D+";
        else if (percentage >= 63) return "D";
        else if (percentage >= 60) return "D-";
        else return "F";  // LoL
    }

    // Gets the absolute highest score this student has ever received, across ALL subjects and exams.
     
    public double getHighestScore() {
        return gradeBook.values().stream()
                .flatMap(List::stream)
                .mapToDouble(Grade::getScore)
                .max()
                .orElse(0.0);
    }

    // Gets the lowest score - sometimes you need to see where improvement is needed.
     
    public double getLowestScore() {
        return gradeBook.values().stream()
                .flatMap(List::stream)
                .mapToDouble(Grade::getScore)
                .min()
                .orElse(0.0);
    }

    // Overall average across every single grade this student has.

    public double getOverallAverage() {
        return gradeBook.values().stream()
                .flatMap(List::stream)
                .mapToDouble(Grade::getScore)
                .average()
                .orElse(0.0);
    }

    /**
     * Is this student passing everything?
     * 60% is the passing threshold here (adjustable if needed).
     */
    public boolean isPassingAll() {
        for (String subject : gradeBook.keySet()) {
            if (getSubjectAverage(subject) < 60) return false;
        }
        return !gradeBook.isEmpty();
    }

    /**
     * Returns a list of subjects where the student is struggling
     * (average below 70). Good for flagging who needs extra help.
     */
    public List<String> getWeakSubjects() {
        List<String> weak = new ArrayList<>();
        for (String subject : gradeBook.keySet()) {
            if (getSubjectAverage(subject) < 70) {
                weak.add(subject);
            }
        }
        return weak;
    }

    /**
     * Best subject - where this student truly shines!
     */
    public String getBestSubject() {
        return gradeBook.keySet().stream()
                .max(Comparator.comparingDouble(this::getSubjectAverage))
                .orElse("N/A");
    }

    /**
     * Trend analysis - are their grades going up or down recently?
     * Looks at the last 3 grades in any given subject.
     * Returns "Improving", "Declining", or "Stable"
     */
    public String getPerformanceTrend(String subject) {
        List<Grade> grades = gradeBook.get(subject);
        if (grades == null || grades.size() < 2) return "Insufficient Data";

        int count = Math.min(3, grades.size());
        List<Grade> recent = grades.subList(grades.size() - count, grades.size());

        boolean improving = true;
        boolean declining = true;

        for (int i = 1; i < recent.size(); i++) {
            if (recent.get(i).getScore() <= recent.get(i - 1).getScore()) improving = false;
            if (recent.get(i).getScore() >= recent.get(i - 1).getScore()) declining = false;
        }

        if (improving) return "📈 Improving";
        if (declining) return "📉 Declining";
        return "➡ Stable";
    }


    //  Attendance Tracking

    public void recordAttendance(boolean attended) {
        totalClassesHeld++;
        if (attended) classesAttended++;
    }

    public double getAttendancePercentage() {
        if (totalClassesHeld == 0) return 0;
        return Math.round(((double) classesAttended / totalClassesHeld) * 10000.0) / 100.0;
    }


    //  Remarks System

    public void addRemark(String remark) {
        // Timestamped remarks so we know when feedback was given
        teacherRemarks.add("[" + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")) + "] " + remark);
    }


    //  Academic Standing - like honor roll, probation etc.

    public String getAcademicStanding() {
        double gpa = calculateGPA();
        if (gpa >= 3.7) return "🏆 Dean's List";
        else if (gpa >= 3.0) return "⭐ Good Standing";
        else if (gpa >= 2.0) return "✅ Satisfactory";
        else if (gpa >= 1.0) return "⚠️  Academic Warning";
        else return "🚨 Academic Probation";
    }


    //  Comparable - for sorting students by GPA (highest first)

    @Override
    public int compareTo(Student other) {
        // Reversed so highest GPA comes first in sorted lists
        return Double.compare(other.calculateGPA(), this.calculateGPA());
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Major: %s | GPA: %.2f | Standing: %s",
                studentId, name, major, calculateGPA(), getAcademicStanding());
    }

    //  Getters & Setters - boring but necessary

    public String getStudentId() { return studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public String getMajor() { return major; }
    public void setMajor(String major) { this.major = major; }
    public LocalDate getEnrollmentDate() { return enrollmentDate; }
    public Map<String, List<Grade>> getGradeBook() { return gradeBook; }
    public List<String> getTeacherRemarks() { return teacherRemarks; }
    public int getTotalClassesHeld() { return totalClassesHeld; }
    public int getClassesAttended() { return classesAttended; }
}
