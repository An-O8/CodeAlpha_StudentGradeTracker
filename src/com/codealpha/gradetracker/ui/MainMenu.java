package com.codealpha.gradetracker.ui;

import com.codealpha.gradetracker.models.*;
import com.codealpha.gradetracker.reports.ReportGenerator;
import com.codealpha.gradetracker.services.AnalyticsService;
import com.codealpha.gradetracker.services.DataService;
import com.codealpha.gradetracker.utils.ConsoleUtils;
import com.codealpha.gradetracker.utils.IDGenerator;

import java.util.*;

/**
 *  MainMenu.java - The entire user interface.
 *
 *  This class handles all the menus, user input and navigation.
 *  It's intentionally kept separate from business logic -
 *  if we ever wanted to add a GUI layer, the logic classes
 *  wouldn't need to change at all.
 *
 *  Flow: Main Menu → Sub-menus → Operations → Auto-save → Back
 *
 *  The Scanner is passed around rather than created multiple
 *  times - that's important for avoiding input stream issues.
 */
public class MainMenu {

    private Scanner sc;
    private Classroom classroom;
    private ReportGenerator reports;

    // Predefined exam types - user picks from this list 
    private static final String[] EXAM_TYPES = {
            "Quiz", "Assignment", "Midterm", "Lab", "Project", "Final Exam", "Presentation", "Other"
    };


    //  Application Entry Point - init and load

    public MainMenu() {
        this.sc = new Scanner(System.in);
    }

    /**
     * Starts the application. Called from main().
     * Handles initial setup: load existing data or create new classroom.
     */
    public void start() {
        ConsoleUtils.clearScreen();
        ConsoleUtils.printBanner();

        // Try to load previously saved data first
        System.out.println(ConsoleUtils.DIM + "  Checking for saved data..." + ConsoleUtils.RESET);
        classroom = DataService.loadAll();

        if (classroom != null) {
            // Adjust ID counter so new students don't clash with loaded ones
            IDGenerator.setStudentCounter(classroom.getStudentCount() + 1);
            ConsoleUtils.success("Loaded " + classroom.getStudentCount() + " student(s) from saved data.");
            System.out.println(ConsoleUtils.DIM + "  Classroom: " + classroom.getClassName() + ConsoleUtils.RESET);
        } else {
            // No saved data - first time setup
            ConsoleUtils.info("No saved data found. Let's set up your classroom!");
            System.out.println();
            setupNewClassroom();
        }

        ConsoleUtils.pressEnterToContinue(sc);
        runMainLoop();
    }

    /**
     * Guides the user through creating their first classroom.
     * Only needed on the very first launch.
     */
    private void setupNewClassroom() {
        ConsoleUtils.printSectionHeader("First-Time Setup", "🎓");

        String className   = ConsoleUtils.prompt(sc, "Class name (e.g., CS101 - Data Structures)");
        String teacherName = ConsoleUtils.prompt(sc, "Teacher / Professor name");
        String semester    = ConsoleUtils.prompt(sc, "Semester (e.g., Fall 2024)");

        classroom = new Classroom(
                IDGenerator.generateClassId(),
                className.isEmpty() ? "My Class" : className,
                teacherName.isEmpty() ? "Professor" : teacherName,
                semester.isEmpty() ? "Current Semester" : semester
        );

        DataService.saveAll(classroom); // Save right away
        ConsoleUtils.success("Classroom created! You're all set.");
    }


    //  Main Navigation Loop

    private void runMainLoop() {
        boolean running = true;

        while (running) {
            printMainMenu();
            String choice = ConsoleUtils.prompt(sc, "Enter your choice").toLowerCase();

            switch (choice) {
                case "1": menuStudentManagement();   break;
                case "2": menuGradeManagement();     break;
                case "3": menuAttendance();          break;
                case "4": menuReports();             break;
                case "5": menuAnalytics();           break;
                case "6": menuSearch();              break;
                case "7": menuDataManagement();      break;
                case "0":
                case "q":
                case "exit":
                    running = exitApp();
                    break;
                default:
                    ConsoleUtils.warning("Invalid option. Please try again.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    private void printMainMenu() {
        ConsoleUtils.clearScreen();
        ConsoleUtils.printBanner();

        // Quick stats in the header - always nice to see the big picture
        if (!classroom.getStudents().isEmpty()) {
            System.out.printf("  %sClass:%s %-30s %sStudents:%s %d    %sAvg GPA:%s %s%n",
                    ConsoleUtils.DIM, ConsoleUtils.RESET, classroom.getClassName(),
                    ConsoleUtils.DIM, ConsoleUtils.RESET, classroom.getStudentCount(),
                    ConsoleUtils.DIM, ConsoleUtils.RESET,
                    ConsoleUtils.colorizeGPA(classroom.getClassAverageGPA()));
            System.out.println();
        }

        ConsoleUtils.printSectionHeader("Main Menu", "⚡");

        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "1." + ConsoleUtils.RESET + "  👤  Student Management     " +
                ConsoleUtils.DIM + "(Add, Edit, Remove, View students)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "2." + ConsoleUtils.RESET + "  📝  Grade Management       " +
                ConsoleUtils.DIM + "(Enter, update, delete grades)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "3." + ConsoleUtils.RESET + "  🗓️   Attendance Tracking    " +
                ConsoleUtils.DIM + "(Mark present/absent)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "4." + ConsoleUtils.RESET + "  📊  Reports                " +
                ConsoleUtils.DIM + "(Student reports, class summary, leaderboard)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "5." + ConsoleUtils.RESET + "  🧠  Analytics              " +
                ConsoleUtils.DIM + "(Smart insights, subject analysis, stats)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "6." + ConsoleUtils.RESET + "  🔍  Search                 " +
                ConsoleUtils.DIM + "(Find students quickly)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_CYAN + "7." + ConsoleUtils.RESET + "  💾  Data Management        " +
                ConsoleUtils.DIM + "(Save, load, export CSV)" + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_RED + "0." + ConsoleUtils.RESET + "  🚪  Exit");
        System.out.println();
    }


    //  1. Student Management

    private void menuStudentManagement() {
        boolean back = false;
        while (!back) {
            ConsoleUtils.printSectionHeader("Student Management", "👤");
            System.out.println("  1. Add New Student");
            System.out.println("  2. View All Students");
            System.out.println("  3. View Student Details");
            System.out.println("  4. Edit Student Info");
            System.out.println("  5. Remove Student");
            System.out.println("  6. Add Teacher Remark");
            System.out.println("  0. Back to Main Menu");

            String choice = ConsoleUtils.prompt(sc, "Choice");
            switch (choice) {
                case "1": addStudent();         break;
                case "2": viewAllStudents();    break;
                case "3": viewStudentDetails(); break;
                case "4": editStudent();        break;
                case "5": removeStudent();      break;
                case "6": addRemark();          break;
                case "0": back = true;          break;
                default:
                    ConsoleUtils.warning("Invalid option.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    private void addStudent() {
        ConsoleUtils.printSectionHeader("Add New Student", "➕");

        String name = ConsoleUtils.prompt(sc, "Full name");
        if (name.isEmpty()) { ConsoleUtils.error("Name cannot be empty!"); ConsoleUtils.pressEnterToContinue(sc); return; }

        String email = ConsoleUtils.prompt(sc, "Email address");
        int age      = ConsoleUtils.promptInt(sc, "Age", 5, 100);
        String major = ConsoleUtils.prompt(sc, "Major / Course");

        // Generate a unique ID automatically
        String id = IDGenerator.generateStudentId();
        Student student = new Student(id, name, email, age, major.isEmpty() ? "Undeclared" : major);

        classroom.addStudent(student);
        DataService.saveAll(classroom); // Auto-save after every change!

        System.out.println();
        ConsoleUtils.success("Student added successfully!");
        System.out.printf("  %sID assigned:%s %s%s%s%n",
                ConsoleUtils.DIM, ConsoleUtils.RESET,
                ConsoleUtils.BRIGHT_CYAN, id, ConsoleUtils.RESET);

        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void viewAllStudents() {
        ReportGenerator rg = new ReportGenerator(classroom);
        rg.printAllStudents();
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void viewStudentDetails() {
        Student s = selectStudent("View Details");
        if (s == null) return;
        ReportGenerator rg = new ReportGenerator(classroom);
        rg.printStudentReport(s);
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void editStudent() {
        Student s = selectStudent("Edit Student");
        if (s == null) return;

        ConsoleUtils.printSectionHeader("Edit: " + s.getName(), "✏️");
        System.out.println("  Leave blank to keep current value.");
        System.out.println();

        String newName = ConsoleUtils.prompt(sc, "New name [" + s.getName() + "]");
        if (!newName.isEmpty()) s.setName(newName);

        String newEmail = ConsoleUtils.prompt(sc, "New email [" + s.getEmail() + "]");
        if (!newEmail.isEmpty()) s.setEmail(newEmail);

        String newMajor = ConsoleUtils.prompt(sc, "New major [" + s.getMajor() + "]");
        if (!newMajor.isEmpty()) s.setMajor(newMajor);

        DataService.saveAll(classroom);
        ConsoleUtils.success("Student info updated!");
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void removeStudent() {
        Student s = selectStudent("Remove Student");
        if (s == null) return;

        System.out.println();
        ConsoleUtils.warning("You are about to remove: " + s.getName() + " (" + s.getStudentId() + ")");

        if (ConsoleUtils.confirm(sc, "Are you sure? This cannot be undone")) {
            classroom.removeStudent(s.getStudentId());
            DataService.saveAll(classroom);
            ConsoleUtils.success("Student removed.");
        } else {
            ConsoleUtils.info("Removal cancelled.");
        }
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void addRemark() {
        Student s = selectStudent("Add Remark");
        if (s == null) return;

        String remark = ConsoleUtils.prompt(sc, "Enter your remark/comment");
        if (!remark.isEmpty()) {
            s.addRemark(remark);
            DataService.saveAll(classroom);
            ConsoleUtils.success("Remark added!");
        }
        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  2. Grade Management

    private void menuGradeManagement() {
        boolean back = false;
        while (!back) {
            ConsoleUtils.printSectionHeader("Grade Management", "📝");
            System.out.println("  1. Add Grade for Student");
            System.out.println("  2. Add Grades for All Students (Bulk)");
            System.out.println("  3. View Student Grades");
            System.out.println("  0. Back");

            String choice = ConsoleUtils.prompt(sc, "Choice");
            switch (choice) {
                case "1": addGradeForStudent(); break;
                case "2": bulkAddGrades();      break;
                case "3": viewStudentGrades();  break;
                case "0": back = true;          break;
                default:
                    ConsoleUtils.warning("Invalid option.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    private void addGradeForStudent() {
        Student s = selectStudent("Add Grade");
        if (s == null) return;

        ConsoleUtils.printSectionHeader("Add Grade for " + s.getName(), "📝");

        String subject = ConsoleUtils.prompt(sc, "Subject name (e.g., Mathematics)");
        if (subject.isEmpty()) { ConsoleUtils.error("Subject cannot be empty."); ConsoleUtils.pressEnterToContinue(sc); return; }

        // Let user pick exam type from a list
        System.out.println();
        System.out.println("  Select exam type:");
        for (int i = 0; i < EXAM_TYPES.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, EXAM_TYPES[i]);
        }
        int typeIdx = ConsoleUtils.promptInt(sc, "Exam type number", 1, EXAM_TYPES.length) - 1;
        String examType = EXAM_TYPES[typeIdx];

        double score = ConsoleUtils.promptDouble(sc, "Score (0-100)", 0, 100);

        s.addGrade(subject, score, examType);
        DataService.saveAll(classroom);

        System.out.println();
        ConsoleUtils.success("Grade recorded: " + s.getName() + " | " + subject + " | " + examType +
                " | " + String.format("%.1f", score) + "/100");

        // Show updated subject average right away - nice feedback
        double newAvg = s.getSubjectAverage(subject);
        System.out.printf("  %sUpdated %s average: %.1f%% (%s)%s%n",
                ConsoleUtils.DIM, subject, newAvg,
                s.getLetterGrade(newAvg), ConsoleUtils.RESET);

        ConsoleUtils.pressEnterToContinue(sc);
    }

    /**
     * Bulk grade entry - enter the same subject's exam for the whole class at once.
     * Super useful for post-exam grade entry. Saves a TON of time.
     */
    private void bulkAddGrades() {
        if (classroom.getStudents().isEmpty()) {
            ConsoleUtils.warning("No students enrolled yet.");
            ConsoleUtils.pressEnterToContinue(sc);
            return;
        }

        ConsoleUtils.printSectionHeader("Bulk Grade Entry", "📋");
        ConsoleUtils.info("Enter grades for all students for one subject at a time.");

        String subject = ConsoleUtils.prompt(sc, "Subject name");
        if (subject.isEmpty()) return;

        System.out.println();
        System.out.println("  Select exam type:");
        for (int i = 0; i < EXAM_TYPES.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, EXAM_TYPES[i]);
        }
        int typeIdx = ConsoleUtils.promptInt(sc, "Exam type", 1, EXAM_TYPES.length) - 1;
        String examType = EXAM_TYPES[typeIdx];

        System.out.println();
        System.out.println(ConsoleUtils.DIM + "  Enter score for each student (press Enter to skip a student):" + ConsoleUtils.RESET);
        System.out.println();

        int graded = 0;
        for (Student s : classroom.getStudents()) {
            System.out.printf("  %s%-25s%s → ", ConsoleUtils.BOLD, s.getName() + ":", ConsoleUtils.RESET);
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                System.out.println(ConsoleUtils.DIM + "    Skipped." + ConsoleUtils.RESET);
                continue;
            }

            try {
                double score = Double.parseDouble(input);
                score = Math.max(0, Math.min(100, score)); // Clamp just in case
                s.addGrade(subject, score, examType);
                System.out.printf("  %s✓ %.1f recorded%s%n",
                        ConsoleUtils.BRIGHT_GREEN, score, ConsoleUtils.RESET);
                graded++;
            } catch (NumberFormatException e) {
                System.out.println(ConsoleUtils.YELLOW + "  Invalid input - skipped." + ConsoleUtils.RESET);
            }
        }

        DataService.saveAll(classroom);
        System.out.println();
        ConsoleUtils.success("Bulk entry complete. " + graded + " grade(s) recorded.");
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void viewStudentGrades() {
        Student s = selectStudent("View Grades");
        if (s == null) return;

        ConsoleUtils.printSectionHeader("Grades: " + s.getName(), "📚");

        if (s.getGradeBook().isEmpty()) {
            ConsoleUtils.warning("No grades recorded for this student yet.");
            ConsoleUtils.pressEnterToContinue(sc);
            return;
        }

        for (Map.Entry<String, List<Grade>> entry : s.getGradeBook().entrySet()) {
            System.out.printf("%n  %s%s%s%n", ConsoleUtils.BOLD, entry.getKey(), ConsoleUtils.RESET);
            ConsoleUtils.printDivider();
            for (Grade g : entry.getValue()) {
                System.out.println("    " + g);
            }
            double avg = s.getSubjectAverage(entry.getKey());
            System.out.printf("    %sAverage: %.1f%% (%s)%s | Trend: %s%n",
                    ConsoleUtils.BOLD, avg, s.getLetterGrade(avg), ConsoleUtils.RESET,
                    s.getPerformanceTrend(entry.getKey()));
        }

        System.out.println();
        System.out.printf("  %sOverall Average:%s %.1f%% | GPA: %s%n",
                ConsoleUtils.BOLD, ConsoleUtils.RESET,
                s.getOverallAverage(), ConsoleUtils.colorizeGPA(s.calculateGPA()));

        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  3. Attendance Tracking

    private void menuAttendance() {
        boolean back = false;
        while (!back) {
            ConsoleUtils.printSectionHeader("Attendance", "🗓️");
            System.out.println("  1. Mark Today's Attendance (Whole Class)");
            System.out.println("  2. Mark Attendance for One Student");
            System.out.println("  3. View Attendance Summary");
            System.out.println("  0. Back");

            String choice = ConsoleUtils.prompt(sc, "Choice");
            switch (choice) {
                case "1": markBulkAttendance(); break;
                case "2": markOneAttendance();  break;
                case "3": viewAttendance();     break;
                case "0": back = true;          break;
                default:
                    ConsoleUtils.warning("Invalid choice.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    private void markBulkAttendance() {
        if (classroom.getStudents().isEmpty()) {
            ConsoleUtils.warning("No students to mark attendance for.");
            ConsoleUtils.pressEnterToContinue(sc); return;
        }

        ConsoleUtils.printSectionHeader("Mark Today's Attendance", "✅");
        ConsoleUtils.info("Type 'p' for present, 'a' for absent. Enter = present by default.");
        System.out.println();

        int presentCount = 0;
        for (Student s : classroom.getStudents()) {
            System.out.printf("  %-25s [p/a]: ", s.getName());
            String input = sc.nextLine().trim().toLowerCase();
            boolean present = !input.equals("a");
            s.recordAttendance(present);
            if (present) {
                System.out.println(ConsoleUtils.BRIGHT_GREEN + "    ✓ Present" + ConsoleUtils.RESET);
                presentCount++;
            } else {
                System.out.println(ConsoleUtils.BRIGHT_RED + "    ✗ Absent" + ConsoleUtils.RESET);
            }
        }

        DataService.saveAll(classroom);
        System.out.println();
        ConsoleUtils.success(presentCount + "/" + classroom.getStudentCount() + " students present today.");
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void markOneAttendance() {
        Student s = selectStudent("Mark Attendance");
        if (s == null) return;

        System.out.printf("  Mark %s as present today? ", s.getName());
        boolean present = ConsoleUtils.confirm(sc, "Present");
        s.recordAttendance(present);
        DataService.saveAll(classroom);
        ConsoleUtils.success("Attendance recorded.");
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void viewAttendance() {
        ConsoleUtils.printSectionHeader("Attendance Summary", "📊");

        if (classroom.getStudents().isEmpty()) {
            ConsoleUtils.warning("No students enrolled.");
            ConsoleUtils.pressEnterToContinue(sc); return;
        }

        String[] headers = {"Name", "Total Classes", "Attended", "Attendance %", "Status"};
        List<String[]> rows = new ArrayList<>();

        for (Student s : classroom.getStudents()) {
            String status;
            double att = s.getAttendancePercentage();
            if (s.getTotalClassesHeld() == 0) {
                status = "N/A";
            } else if (att >= 90) {
                status = "🌟 Excellent";
            } else if (att >= 75) {
                status = "✅ Good";
            } else {
                status = "⚠️  At Risk";
            }

            rows.add(new String[]{
                    s.getName(),
                    String.valueOf(s.getTotalClassesHeld()),
                    String.valueOf(s.getClassesAttended()),
                    s.getTotalClassesHeld() > 0 ? String.format("%.1f%%", att) : "N/A",
                    status
            });
        }

        ConsoleUtils.printTable(headers, rows);
        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  4. Reports

    private void menuReports() {
        ReportGenerator rg = new ReportGenerator(classroom);
        boolean back = false;

        while (!back) {
            ConsoleUtils.printSectionHeader("Reports", "📊");
            System.out.println("  1. Individual Student Report");
            System.out.println("  2. Class Summary Report");
            System.out.println("  3. Class Leaderboard");
            System.out.println("  4. All Students Quick View");
            System.out.println("  5. Students At Risk");
            System.out.println("  0. Back");

            String choice = ConsoleUtils.prompt(sc, "Choice");
            switch (choice) {
                case "1":
                    Student s = selectStudent("Student Report");
                    if (s != null) { rg.printStudentReport(s); ConsoleUtils.pressEnterToContinue(sc); }
                    break;
                case "2":
                    rg.printClassSummary();
                    ConsoleUtils.pressEnterToContinue(sc);
                    break;
                case "3":
                    rg.printLeaderboard();
                    ConsoleUtils.pressEnterToContinue(sc);
                    break;
                case "4":
                    rg.printAllStudents();
                    ConsoleUtils.pressEnterToContinue(sc);
                    break;
                case "5":
                    printAtRiskStudents();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleUtils.warning("Invalid option.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    private void printAtRiskStudents() {
        ConsoleUtils.printSectionHeader("Students At Risk", "🚨");
        List<Student> atRisk = classroom.getStudentsAtRisk();
        if (atRisk.isEmpty()) {
            ConsoleUtils.success("Great news! No students currently on academic probation.");
        } else {
            for (Student s : atRisk) {
                System.out.printf("  • %-25s GPA: %s | Weak subjects: %s%n",
                        s.getName(),
                        ConsoleUtils.colorizeGPA(s.calculateGPA()),
                        s.getWeakSubjects().isEmpty() ? "None" : String.join(", ", s.getWeakSubjects()));
            }
        }
        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  5. Analytics

    private void menuAnalytics() {
        AnalyticsService analytics = new AnalyticsService(classroom);
        boolean back = false;

        while (!back) {
            ConsoleUtils.printSectionHeader("Analytics & Insights", "🧠");
            System.out.println("  1. Class Statistics (Mean, Median, Std Dev)");
            System.out.println("  2. Subject Performance Analysis");
            System.out.println("  3. Smart Insights for a Student");
            System.out.println("  4. Top 5 Students");
            System.out.println("  0. Back");

            String choice = ConsoleUtils.prompt(sc, "Choice");
            switch (choice) {
                case "1": showClassStats(analytics);   break;
                case "2": showSubjectAnalysis(analytics); break;
                case "3": showSmartInsights(analytics); break;
                case "4": showTopStudents();            break;
                case "0": back = true;                  break;
                default:
                    ConsoleUtils.warning("Invalid option.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    private void showClassStats(AnalyticsService analytics) {
        ConsoleUtils.printSectionHeader("Class Statistics", "📈");
        AnalyticsService.ClassStats stats = analytics.computeClassStats();

        if (stats == null) { ConsoleUtils.warning("No data available yet."); ConsoleUtils.pressEnterToContinue(sc); return; }

        System.out.printf("  %-25s %s%n", "Students Analyzed:", stats.count);
        System.out.printf("  %-25s %s%n", "Mean GPA:", ConsoleUtils.colorizeGPA(Math.round(stats.mean * 100.0) / 100.0));
        System.out.printf("  %-25s %.2f%n", "Median GPA:", stats.median);
        System.out.printf("  %-25s %.2f%n", "Std Deviation:", stats.stdDev);
        System.out.printf("  %-25s %s%n", "Highest GPA:", ConsoleUtils.colorizeGPA(stats.max));
        System.out.printf("  %-25s %s%n", "Lowest GPA:", ConsoleUtils.colorizeGPA(stats.min));
        System.out.printf("  %-25s %.1f%%%n", "Class Pass Rate:", classroom.getPassRate());

        // A small interpretation note - adds real value
        System.out.println();
        if (stats.stdDev < 0.3) {
            ConsoleUtils.info("Low std deviation - grades are fairly uniform across the class.");
        } else if (stats.stdDev > 0.8) {
            ConsoleUtils.warning("High std deviation - big spread in student performance. Some may need extra help.");
        } else {
            ConsoleUtils.info("Moderate spread in grades - typical for most classes.");
        }

        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void showSubjectAnalysis(AnalyticsService analytics) {
        ConsoleUtils.printSectionHeader("Subject Analysis", "📚");
        Map<String, Double> avgs = analytics.getSubjectAverages();

        if (avgs.isEmpty()) { ConsoleUtils.warning("No subject data available."); ConsoleUtils.pressEnterToContinue(sc); return; }

        System.out.println("  Subjects ranked by class-wide average (highest to lowest):\n");
        int rank = 1;
        for (Map.Entry<String, Double> entry : avgs.entrySet()) {
            System.out.printf("  %d. %-22s %s%n",
                    rank++, entry.getKey() + ":",
                    ConsoleUtils.progressBar(entry.getValue(), 18));
        }

        System.out.println();
        System.out.println("  " + ConsoleUtils.BRIGHT_GREEN + "Easiest: " + analytics.getEasiestSubject() + ConsoleUtils.RESET);
        System.out.println("  " + ConsoleUtils.BRIGHT_RED   + "Hardest: " + analytics.getHardestSubject() + ConsoleUtils.RESET);

        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void showSmartInsights(AnalyticsService analytics) {
        Student s = selectStudent("Smart Insights");
        if (s == null) return;

        ConsoleUtils.printSectionHeader("Smart Insights: " + s.getName(), "🧠");
        List<String> insights = analytics.generateStudentInsights(s);
        for (String insight : insights) {
            System.out.println("  " + insight);
            System.out.println();
        }
        ConsoleUtils.pressEnterToContinue(sc);
    }

    private void showTopStudents() {
        ConsoleUtils.printSectionHeader("Top 5 Students", "🏆");
        List<Student> top = classroom.getTopStudents(5);
        if (top.isEmpty()) { ConsoleUtils.warning("No students yet."); ConsoleUtils.pressEnterToContinue(sc); return; }

        for (int i = 0; i < top.size(); i++) {
            Student s = top.get(i);
            System.out.printf("  %d. %-25s GPA: %s | %s%n",
                    i + 1, s.getName(),
                    ConsoleUtils.colorizeGPA(s.calculateGPA()),
                    s.getAcademicStanding());
        }
        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  6. Search

    private void menuSearch() {
        ConsoleUtils.printSectionHeader("Search Students", "🔍");
        System.out.println("  1. Search by Name");
        System.out.println("  2. Search by ID");
        System.out.println("  3. Search by Major");
        System.out.println("  0. Back");

        String choice = ConsoleUtils.prompt(sc, "Choice");
        switch (choice) {
            case "1": searchByName();  break;
            case "2": searchById();    break;
            case "3": searchByMajor(); break;
        }
    }

    private void searchByName() {
        String query = ConsoleUtils.prompt(sc, "Enter name to search");
        if (query.isEmpty()) return;

        List<Student> results = new ArrayList<>();
        for (Student s : classroom.getStudents()) {
            if (s.getName().toLowerCase().contains(query.toLowerCase())) {
                results.add(s);
            }
        }

        displaySearchResults(results, "name contains '" + query + "'");
    }

    private void searchById() {
        String id = ConsoleUtils.prompt(sc, "Enter student ID");
        classroom.findStudent(id).ifPresentOrElse(
                s -> {
                    new ReportGenerator(classroom).printStudentReport(s);
                    ConsoleUtils.pressEnterToContinue(sc);
                },
                () -> { ConsoleUtils.error("No student found with ID: " + id); ConsoleUtils.pressEnterToContinue(sc); }
        );
    }

    private void searchByMajor() {
        String major = ConsoleUtils.prompt(sc, "Enter major to filter by");
        if (major.isEmpty()) return;

        List<Student> results = new ArrayList<>();
        for (Student s : classroom.getStudents()) {
            if (s.getMajor().toLowerCase().contains(major.toLowerCase())) {
                results.add(s);
            }
        }
        displaySearchResults(results, "major contains '" + major + "'");
    }

    private void displaySearchResults(List<Student> results, String criteria) {
        System.out.println();
        if (results.isEmpty()) {
            ConsoleUtils.warning("No students found matching: " + criteria);
        } else {
            ConsoleUtils.success(results.size() + " student(s) found:");
            System.out.println();
            for (Student s : results) {
                System.out.println("  " + s);
            }
        }
        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  7. Data Management

    private void menuDataManagement() {
        boolean back = false;
        while (!back) {
            ConsoleUtils.printSectionHeader("Data Management", "💾");
            System.out.println("  1. Save All Data Now");
            System.out.println("  2. Export Full Report to CSV");
            System.out.println("  3. View Data File Locations");
            System.out.println("  4. Add Demo Students (for testing)");
            System.out.println("  0. Back");

            String choice = ConsoleUtils.prompt(sc, "Choice");
            switch (choice) {
                case "1":
                    DataService.saveAll(classroom);
                    ConsoleUtils.success("All data saved successfully!");
                    ConsoleUtils.pressEnterToContinue(sc);
                    break;
                case "2":
                    DataService.exportFullReport(classroom);
                    ConsoleUtils.pressEnterToContinue(sc);
                    break;
                case "3":
                    ConsoleUtils.printSectionHeader("Data File Locations", "📁");
                    ConsoleUtils.info("All files are in the 'data/' directory:");
                    System.out.println("  • data/students.csv    - Student profiles");
                    System.out.println("  • data/grades.csv      - Grade history");
                    System.out.println("  • data/classes.csv     - Classroom info");
                    System.out.println("  • data/remarks.csv     - Teacher remarks");
                    System.out.println("  • data/attendance.csv  - Attendance records");
                    System.out.println("  • data/full_report_*.csv - Exported reports");
                    ConsoleUtils.pressEnterToContinue(sc);
                    break;
                case "4":
                    addDemoStudents();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleUtils.warning("Invalid option.");
                    ConsoleUtils.pressEnterToContinue(sc);
            }
        }
    }

    /**
     * Adds pre populated demo students with sample grades.
     * Great for testing the app without manual data entry.
     * Also useful for presentations or demos.
     */
    private void addDemoStudents() {
        if (!ConsoleUtils.confirm(sc, "Add 5 demo students with sample data?")) return;

        String[][] demoData = {
                {"Alice Johnson",  "alice@uni.edu",    "20", "Computer Science"},
                {"Bob Martinez",   "bob@uni.edu",      "21", "Mathematics"},
                {"Priya Sharma",   "priya@uni.edu",    "19", "Data Science"},
                {"Carlos Ruiz",    "carlos@uni.edu",   "22", "Software Engineering"},
                {"Emma Wilson",    "emma@uni.edu",     "20", "Artificial Intelligence"}
        };

        String[] subjects = {"Mathematics", "Physics", "Programming", "English", "Data Structures"};
        double[][] scores = {
                {92, 88, 95, 85, 91},   // Alice - strong student
                {78, 82, 70, 88, 75},   // Bob - average
                {96, 79, 93, 91, 98},   // Priya - top performer
                {65, 70, 80, 72, 68},   // Carlos - struggling a bit
                {88, 85, 90, 94, 87}    // Emma - solid all-rounder
        };

        for (int i = 0; i < demoData.length; i++) {
            String id = IDGenerator.generateStudentId();
            Student s = new Student(id, demoData[i][0], demoData[i][1],
                    Integer.parseInt(demoData[i][2]), demoData[i][3]);

            // Add grades for each subject
            for (int j = 0; j < subjects.length; j++) {
                s.addGrade(subjects[j], scores[i][j] - 5, "Midterm");
                s.addGrade(subjects[j], scores[i][j],     "Final Exam");
            }

            // Attendance
            for (int k = 0; k < 20; k++) {
                s.recordAttendance(k % 5 != 4 || i < 3); // Some students skip occasionally
            }

            // A remark for good measure
            if (i == 2) s.addRemark("Exceptional student - strong candidate for scholarship.");
            if (i == 3) s.addRemark("Needs improvement in core subjects. Suggested tutoring sessions.");

            classroom.addStudent(s);
        }

        DataService.saveAll(classroom);
        ConsoleUtils.success("5 demo students added with full grade and attendance data!");
        ConsoleUtils.pressEnterToContinue(sc);
    }


    //  Shared Helper: Student Picker

    /**
     * Shows a numbered list of students and lets the user pick one.
     * Used throughout the app whenever we need to "select a student."
     * Returns null if no students exist or user cancels.
     */
    private Student selectStudent(String action) {
        if (classroom.getStudents().isEmpty()) {
            ConsoleUtils.warning("No students enrolled yet. Add students first!");
            ConsoleUtils.pressEnterToContinue(sc);
            return null;
        }

        ConsoleUtils.printSectionHeader("Select Student - " + action, "👤");

        List<Student> students = classroom.getStudents();
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            System.out.printf("  %s%d.%s %-25s %s%s%s | %s%n",
                    ConsoleUtils.BRIGHT_CYAN, i + 1, ConsoleUtils.RESET,
                    s.getName(), ConsoleUtils.DIM, s.getStudentId(), ConsoleUtils.RESET,
                    ConsoleUtils.colorizeGPA(s.calculateGPA()));
        }

        System.out.println();
        int idx = ConsoleUtils.promptInt(sc, "Select student number (0 to cancel)", 0, students.size());
        if (idx == 0) return null;
        return students.get(idx - 1);
    }


    //  Exit

    private boolean exitApp() {
        System.out.println();
        ConsoleUtils.info("Saving all data before exit...");
        DataService.saveAll(classroom);
        ConsoleUtils.success("All data saved. Goodbye! 👋");
        System.out.println();
        System.out.println(ConsoleUtils.DIM + ConsoleUtils.CYAN +
                "  Thanks for using Student Grade Tracker Pro - CodeAlpha Internship Project" + ConsoleUtils.RESET);
        System.out.println();
        sc.close();
        return false; // false = stop the loop
    }
}
