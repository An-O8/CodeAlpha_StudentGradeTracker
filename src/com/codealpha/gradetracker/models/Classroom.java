package com.codealpha.gradetracker.models;

import java.util.*;
import java.util.stream.Collectors;

/**
 *  Classroom.java - A group of students with a teacher.
 *
 *  In real life, a classroom or course is more than just a list
 *  of students. It has a name, a teacher, a subject and all
 *  the collective performance data that comes with it.
 *
 *  This class is basically the "room" that everything lives in.
 */
public class Classroom {

    private String classId;
    private String className;       // e.g. "CS101 - Intro to Programming"
    private String teacherName;
    private String semester;        // e.g. "Fall 2024"
    private List<Student> students;

    // Constructor
    public Classroom(String classId, String className, String teacherName, String semester) {
        this.classId = classId;
        this.className = className;
        this.teacherName = teacherName;
        this.semester = semester;
        this.students = new ArrayList<>();
    }

    // Student Management
    public void addStudent(Student student) {
        boolean exists = students.stream()
                .anyMatch(s -> s.getStudentId().equals(student.getStudentId()));
        if (!exists) {
            students.add(student);
        }
    }

    public boolean removeStudent(String studentId) {
        return students.removeIf(s -> s.getStudentId().equals(studentId));
    }

    public Optional<Student> findStudent(String studentId) {
        return students.stream()
                .filter(s -> s.getStudentId().equals(studentId))
                .findFirst();
    }

    public Optional<Student> findStudentByName(String name) {
        return students.stream()
                .filter(s -> s.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    // Class Wide Analytics

    /**
     * Average GPA of the entire class.
     * This is a key metric for understanding how well the class is doing overall.
     */
    public double getClassAverageGPA() {
        if (students.isEmpty()) return 0.0;
        return students.stream()
                .mapToDouble(Student::calculateGPA)
                .average()
                .orElse(0.0);
    }

    /**
     * Gets the top N students by GPA - for the honor roll or leaderboard.
     */
    public List<Student> getTopStudents(int n) {
        return students.stream()
                .sorted()  // Uses our Comparable - highest GPA first
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Students who might need extra attention - GPA below 2.0
     */
    public List<Student> getStudentsAtRisk() {
        return students.stream()
                .filter(s -> s.calculateGPA() < 2.0)
                .collect(Collectors.toList());
    }

    /**
     * Grade distribution — how many A's, B's, C's, etc in the class?
     * Returns a map like { "A": 5, "B": 8, "C": 3, ... }
     */
    public Map<String, Long> getGradeDistribution() {
        Map<String, Long> dist = new TreeMap<>();
        for (Student s : students) {
            double avg = s.getOverallAverage();
            String letter = s.getLetterGrade(avg).substring(0, 1); // Just A, B, C, D, F
            dist.merge(letter, 1L, Long::sum);
        }
        return dist;
    }

    /**
     * The class valedictorian - highest GPA student.
     * Could be multiple if tied but we just grab the top one here.
     */
    public Optional<Student> getValedictorian() {
        return students.stream().max(Comparator.comparingDouble(Student::calculateGPA));
    }

    /**
     * Overall class pass rate - percentage of students passing all subjects.
     */
    public double getPassRate() {
        if (students.isEmpty()) return 0.0;
        long passing = students.stream().filter(Student::isPassingAll).count();
        return Math.round(((double) passing / students.size()) * 10000.0) / 100.0;
    }

    // Getters
    public String getClassId() { return classId; }
    public String getClassName() { return className; }
    public String getTeacherName() { return teacherName; }
    public String getSemester() { return semester; }
    public List<Student> getStudents() { return students; }
    public int getStudentCount() { return students.size(); }

    @Override
    public String toString() {
        return String.format("[%s] %s | Teacher: %s | %s | Students: %d",
                classId, className, teacherName, semester, students.size());
    }
}
