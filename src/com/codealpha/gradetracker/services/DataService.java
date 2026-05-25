package com.codealpha.gradetracker.services;

import com.codealpha.gradetracker.models.*;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 *  DataService.java - Saving & Loading student data to disk.
 *  This service handles persistence - reading and writing to CSV files so data survives between sessions.
 *
 *  We use simple CSV format (not a database) to keep things
 *  portable. Any teacher can open the CSV in Excel too!
 *
 *  File Structure:
 *    data/students.csv   - Student profiles
 *    data/grades.csv     - All grade entries
 *    data/classes.csv    - Classroom info
 *    data/remarks.csv    - Teacher remarks
 */
public class DataService {

    // File paths - relative to where the app runs
    private static final String DATA_DIR       = "data/";
    private static final String STUDENTS_FILE  = DATA_DIR + "students.csv";
    private static final String GRADES_FILE    = DATA_DIR + "grades.csv";
    private static final String CLASSES_FILE   = DATA_DIR + "classes.csv";
    private static final String REMARKS_FILE   = DATA_DIR + "remarks.csv";
    private static final String ATTENDANCE_FILE= DATA_DIR + "attendance.csv";

    //  Init - Make sure the data directory exists

    public static void ensureDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
            System.out.println("  ✅ Data directory created at: " + dir.getAbsolutePath());
        }
    }


    //  SAVE - Write everything to disk

    /**
     * Saves all students from a classroom to CSV files.
     * This gets called after every major operation so nothing is lost.
     */
    public static void saveAll(Classroom classroom) {
        ensureDataDirectory();
        saveClassroom(classroom);
        saveStudents(classroom);
        saveGrades(classroom);
        saveRemarks(classroom);
        saveAttendance(classroom);
    }

    private static void saveClassroom(Classroom classroom) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CLASSES_FILE))) {
            // Header row
            pw.println("classId,className,teacherName,semester");
            pw.printf("%s,%s,%s,%s%n",
                    classroom.getClassId(),
                    escapeCSV(classroom.getClassName()),
                    escapeCSV(classroom.getTeacherName()),
                    escapeCSV(classroom.getSemester()));
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't save classroom info: " + e.getMessage());
        }
    }

    private static void saveStudents(Classroom classroom) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(STUDENTS_FILE))) {
            pw.println("studentId,name,email,age,major,enrollmentDate");
            for (Student s : classroom.getStudents()) {
                pw.printf("%s,%s,%s,%d,%s,%s%n",
                        s.getStudentId(),
                        escapeCSV(s.getName()),
                        escapeCSV(s.getEmail()),
                        s.getAge(),
                        escapeCSV(s.getMajor()),
                        s.getEnrollmentDate().toString());
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't save students: " + e.getMessage());
        }
    }

    private static void saveGrades(Classroom classroom) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(GRADES_FILE))) {
            pw.println("studentId,subject,score,examType,date");
            for (Student s : classroom.getStudents()) {
                for (Map.Entry<String, List<Grade>> entry : s.getGradeBook().entrySet()) {
                    String subject = entry.getKey();
                    for (Grade g : entry.getValue()) {
                        pw.printf("%s,%s,%.1f,%s,%s%n",
                                s.getStudentId(),
                                escapeCSV(subject),
                                g.getScore(),
                                escapeCSV(g.getExamType()),
                                g.getDate().toString());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't save grades: " + e.getMessage());
        }
    }

    private static void saveRemarks(Classroom classroom) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(REMARKS_FILE))) {
            pw.println("studentId,remark");
            for (Student s : classroom.getStudents()) {
                for (String remark : s.getTeacherRemarks()) {
                    pw.printf("%s,%s%n", s.getStudentId(), escapeCSV(remark));
                }
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't save remarks: " + e.getMessage());
        }
    }

    private static void saveAttendance(Classroom classroom) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ATTENDANCE_FILE))) {
            pw.println("studentId,totalClasses,attended");
            for (Student s : classroom.getStudents()) {
                pw.printf("%s,%d,%d%n",
                        s.getStudentId(),
                        s.getTotalClassesHeld(),
                        s.getClassesAttended());
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't save attendance: " + e.getMessage());
        }
    }


    //  LOAD - Read everything back from disk

    /**
     * Loads a classroom and all its student data from CSV files.
     * Returns null if no saved data exists yet (fresh start).
     */
    public static Classroom loadAll() {
        ensureDataDirectory();

        File classFile = new File(CLASSES_FILE);
        if (!classFile.exists()) {
            return null; // No saved data - this is a fresh start
        }

        Classroom classroom = loadClassroom();
        if (classroom == null) return null;

        Map<String, Student> studentMap = loadStudents();
        loadGrades(studentMap);
        loadRemarks(studentMap);
        loadAttendanceData(studentMap);

        for (Student s : studentMap.values()) {
            classroom.addStudent(s);
        }

        return classroom;
    }

    private static Classroom loadClassroom() {
        try (BufferedReader br = new BufferedReader(new FileReader(CLASSES_FILE))) {
            br.readLine(); // skip header
            String line = br.readLine();
            if (line == null) return null;

            String[] parts = parseCSVLine(line);
            if (parts.length < 4) return null;

            return new Classroom(parts[0], parts[1], parts[2], parts[3]);
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't load classroom: " + e.getMessage());
            return null;
        }
    }

    private static Map<String, Student> loadStudents() {
        Map<String, Student> map = new LinkedHashMap<>();
        try (BufferedReader br = new BufferedReader(new FileReader(STUDENTS_FILE))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = parseCSVLine(line);
                if (p.length < 5) continue;

                Student s = new Student(p[0], p[1], p[2], Integer.parseInt(p[3]), p[4]);
                map.put(s.getStudentId(), s);
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't load students: " + e.getMessage());
        }
        return map;
    }

    private static void loadGrades(Map<String, Student> studentMap) {
        File f = new File(GRADES_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = parseCSVLine(line);
                if (p.length < 5) continue;

                Student s = studentMap.get(p[0]);
                if (s != null) {
                    double score = Double.parseDouble(p[2]);
                    LocalDate date = LocalDate.parse(p[4]);
                    s.getGradeBook()
                            .computeIfAbsent(p[1], k -> new ArrayList<>())
                            .add(new Grade(score, p[3], date));
                }
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't load grades: " + e.getMessage());
        }
    }

    private static void loadRemarks(Map<String, Student> studentMap) {
        File f = new File(REMARKS_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = parseCSVLine(line);
                if (p.length < 2) continue;
                Student s = studentMap.get(p[0]);
                if (s != null) s.getTeacherRemarks().add(p[1]);
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't load remarks: " + e.getMessage());
        }
    }

    private static void loadAttendanceData(Map<String, Student> studentMap) {
        File f = new File(ATTENDANCE_FILE);
        if (!f.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            br.readLine();
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = parseCSVLine(line);
                if (p.length < 3) continue;
                Student s = studentMap.get(p[0]);
                if (s == null) continue;

                int total    = Integer.parseInt(p[1]);
                int attended = Integer.parseInt(p[2]);

                // Reconstruct attendance from saved numbers
                for (int i = 0; i < attended; i++) s.recordAttendance(true);
                for (int i = 0; i < (total - attended); i++) s.recordAttendance(false);
            }
        } catch (IOException e) {
            System.err.println("⚠️  Couldn't load attendance: " + e.getMessage());
        }
    }


    //  CSV Helpers - because commas inside data are evil

    /**
     * Wraps a value in quotes if it contains a comma.
     * Essential for names like "Smith, Jr." not breaking the CSV.
     */
    private static String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    /**
     * Parses one line of CSV, respecting quoted fields.
     * Yes, we could use a library. But doing it manually teaches you things.
     */
    private static String[] parseCSVLine(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                fields.add(current.toString().trim());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString().trim()); // last field
        return fields.toArray(new String[0]);
    }


    //  Export - CSV report anyone can open in Excel

    public static void exportFullReport(Classroom classroom) {
        String filename = DATA_DIR + "full_report_" + LocalDate.now() + ".csv";
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("Student ID,Name,Major,Email,GPA,Grade,Standing,Best Subject,Weak Subjects,Attendance %,Pass All?");

            for (Student s : classroom.getStudents()) {
                pw.printf("%s,%s,%s,%s,%.2f,%s,%s,%s,%s,%.1f%%,%s%n",
                        s.getStudentId(),
                        escapeCSV(s.getName()),
                        escapeCSV(s.getMajor()),
                        escapeCSV(s.getEmail()),
                        s.calculateGPA(),
                        s.getLetterGrade(s.getOverallAverage()),
                        escapeCSV(s.getAcademicStanding()),
                        escapeCSV(s.getBestSubject()),
                        escapeCSV(String.join("; ", s.getWeakSubjects())),
                        s.getAttendancePercentage(),
                        s.isPassingAll() ? "Yes" : "No");
            }
            System.out.println("\n  ✅ Full report exported to: " + filename);
        } catch (IOException e) {
            System.err.println("⚠️  Export failed: " + e.getMessage());
        }
    }
}
