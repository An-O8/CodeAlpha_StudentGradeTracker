package com.codealpha.gradetracker.utils;

import java.util.*;

/**
 * ============================================================
 *  ConsoleUtils.java — Making the terminal look beautiful.
 *
 *  Console apps don't have to look ugly. With ANSI colors,
 *  box-drawing characters, and some clever formatting, we can
 *  make something that actually feels professional to use.
 *
 *  All the "pretty printing" logic lives here so the rest of
 *  the codebase can stay focused on business logic.
 * ============================================================
 */
public class ConsoleUtils {

    // ── ANSI Color Codes ────────────────────────────────────────
    // These work on most modern terminals (Linux, macOS, Windows 10+)
    public static final String RESET   = "\u001B[0m";
    public static final String BOLD    = "\u001B[1m";
    public static final String DIM     = "\u001B[2m";

    // Foreground colors
    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";

    // Bright variants — more vivid
    public static final String BRIGHT_RED    = "\u001B[91m";
    public static final String BRIGHT_GREEN  = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_BLUE   = "\u001B[94m";
    public static final String BRIGHT_CYAN   = "\u001B[96m";
    public static final String BRIGHT_WHITE  = "\u001B[97m";

    // Background colors
    public static final String BG_BLUE   = "\u001B[44m";
    public static final String BG_GREEN  = "\u001B[42m";
    public static final String BG_RED    = "\u001B[41m";
    public static final String BG_CYAN   = "\u001B[46m";


    // ══════════════════════════════════════════════════════════
    //  Header / Banner Printing
    // ══════════════════════════════════════════════════════════

    /**
     * Prints the big ASCII art banner at startup.
     * First impressions matter, even in a terminal app!
     */
    public static void printBanner() {
        System.out.println(BRIGHT_CYAN + BOLD);
        System.out.println("  ╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("  ║                                                               ║");
        System.out.println("  ║    ███████╗████████╗██╗   ██╗██████╗ ███████╗███╗   ██╗████████╗ ║");
        System.out.println("  ║    ██╔════╝╚══██╔══╝██║   ██║██╔══██╗██╔════╝████╗  ██║╚══██╔══╝ ║");
        System.out.println("  ║    ███████╗   ██║   ██║   ██║██║  ██║█████╗  ██╔██╗ ██║   ██║    ║");
        System.out.println("  ║    ╚════██║   ██║   ██║   ██║██║  ██║██╔══╝  ██║╚██╗██║   ██║    ║");
        System.out.println("  ║    ███████║   ██║   ╚██████╔╝██████╔╝███████╗██║ ╚████║   ██║    ║");
        System.out.println("  ║    ╚══════╝   ╚═╝    ╚═════╝ ╚═════╝ ╚══════╝╚═╝  ╚═══╝   ╚═╝   ║");
        System.out.println("  ║                                                               ║");
        System.out.println("  ╠═══════════════════════════════════════════════════════════════╣");
        System.out.println("  ║         🎓  Grade Tracker Pro  |  CodeAlpha Internship         ║");
        System.out.println("  ║              Track • Analyze • Excel • Improve                ║");
        System.out.println("  ╚═══════════════════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    /**
     * Section header — used before each major menu section.
     * Looks like: ═══════ ⚡ STUDENT MANAGEMENT ⚡ ═══════
     */
    public static void printSectionHeader(String title, String icon) {
        int totalWidth = 60;
        String content = " " + icon + "  " + title.toUpperCase() + "  " + icon + " ";
        int padding = Math.max(0, (totalWidth - content.length()) / 2);
        String line = "═".repeat(padding);

        System.out.println();
        System.out.println(BRIGHT_BLUE + BOLD +
                "  " + line + content + line + "═" + RESET);
        System.out.println();
    }

    /**
     * Simple divider line — used between sections
     */
    public static void printDivider() {
        System.out.println(DIM + CYAN +
                "  ──────────────────────────────────────────────────────────" + RESET);
    }

    public static void printDoubleDivider() {
        System.out.println(CYAN + BOLD +
                "  ══════════════════════════════════════════════════════════" + RESET);
    }


    // ══════════════════════════════════════════════════════════
    //  Colored Message Printing
    // ══════════════════════════════════════════════════════════

    public static void success(String msg) {
        System.out.println(BRIGHT_GREEN + "  ✅ " + msg + RESET);
    }

    public static void error(String msg) {
        System.out.println(BRIGHT_RED + "  ❌ " + msg + RESET);
    }

    public static void warning(String msg) {
        System.out.println(BRIGHT_YELLOW + "  ⚠️  " + msg + RESET);
    }

    public static void info(String msg) {
        System.out.println(BRIGHT_CYAN + "  ℹ️  " + msg + RESET);
    }

    public static void highlight(String msg) {
        System.out.println(BOLD + BRIGHT_WHITE + "  → " + msg + RESET);
    }


    // ══════════════════════════════════════════════════════════
    //  Table Printing — for student lists and reports
    // ══════════════════════════════════════════════════════════

    /**
     * Prints a formatted table with column headers and rows.
     * Automatically calculates column widths. Looks really clean.
     *
     * @param headers Column names
     * @param rows    Data rows (each row is an array of strings)
     */
    public static void printTable(String[] headers, List<String[]> rows) {
        // Step 1: Figure out the max width for each column
        int[] widths = new int[headers.length];
        for (int i = 0; i < headers.length; i++) {
            widths[i] = headers[i].length();
        }
        for (String[] row : rows) {
            for (int i = 0; i < row.length && i < widths.length; i++) {
                if (row[i] != null) widths[i] = Math.max(widths[i], row[i].length());
            }
        }

        // Step 2: Build separator line
        StringBuilder sep = new StringBuilder("  +");
        for (int w : widths) sep.append("-".repeat(w + 2)).append("+");

        // Step 3: Print header
        System.out.println(sep);
        System.out.print(BOLD + BRIGHT_BLUE + "  |");
        for (int i = 0; i < headers.length; i++) {
            System.out.printf(" %-" + widths[i] + "s |", headers[i]);
        }
        System.out.println(RESET);
        System.out.println(sep);

        // Step 4: Print rows — alternate colors for readability
        for (int r = 0; r < rows.size(); r++) {
            String[] row = rows.get(r);
            String color = (r % 2 == 0) ? WHITE : DIM;
            System.out.print(color + "  |");
            for (int i = 0; i < headers.length; i++) {
                String cell = (i < row.length && row[i] != null) ? row[i] : "";
                System.out.printf(" %-" + widths[i] + "s |", cell);
            }
            System.out.println(RESET);
        }

        System.out.println(sep);
        System.out.println(DIM + "  Total: " + rows.size() + " record(s)" + RESET);
    }


    // ══════════════════════════════════════════════════════════
    //  Progress Bar — for scores and attendance percentages
    // ══════════════════════════════════════════════════════════

    /**
     * Visual bar like: [████████░░░░] 67%
     * Makes numeric data much more intuitive at a glance.
     */
    public static String progressBar(double percentage, int width) {
        int filled = (int) (percentage / 100.0 * width);
        filled = Math.max(0, Math.min(width, filled));

        String color;
        if (percentage >= 80)      color = BRIGHT_GREEN;
        else if (percentage >= 60) color = BRIGHT_YELLOW;
        else                       color = BRIGHT_RED;

        String bar = color + "█".repeat(filled) + DIM + "░".repeat(width - filled) + RESET;
        return "[" + bar + "] " + color + String.format("%.1f%%", percentage) + RESET;
    }


    // ══════════════════════════════════════════════════════════
    //  GPA Color Coding — quick visual cue on GPA quality
    // ══════════════════════════════════════════════════════════

    public static String colorizeGPA(double gpa) {
        String color;
        if (gpa >= 3.7)      color = BRIGHT_GREEN + BOLD;
        else if (gpa >= 3.0) color = GREEN;
        else if (gpa >= 2.0) color = BRIGHT_YELLOW;
        else if (gpa >= 1.0) color = YELLOW;
        else                 color = BRIGHT_RED + BOLD;
        return color + String.format("%.2f", gpa) + RESET;
    }

    /**
     * Colors a letter grade for visual impact.
     * A's are green, F's are red, etc.
     */
    public static String colorizeGrade(String grade) {
        if (grade.startsWith("A")) return BRIGHT_GREEN + BOLD + grade + RESET;
        if (grade.startsWith("B")) return GREEN + grade + RESET;
        if (grade.startsWith("C")) return BRIGHT_YELLOW + grade + RESET;
        if (grade.startsWith("D")) return YELLOW + grade + RESET;
        return BRIGHT_RED + BOLD + grade + RESET; // F
    }


    // ══════════════════════════════════════════════════════════
    //  Input Helpers
    // ══════════════════════════════════════════════════════════

    /**
     * Prints a styled prompt and reads user input.
     * The "»" makes it look like a proper shell prompt.
     */
    public static String prompt(Scanner sc, String message) {
        System.out.print(BRIGHT_CYAN + "\n  » " + message + ": " + RESET);
        return sc.nextLine().trim();
    }

    public static int promptInt(Scanner sc, String message, int min, int max) {
        while (true) {
            System.out.print(BRIGHT_CYAN + "\n  » " + message + " (" + min + "-" + max + "): " + RESET);
            try {
                String input = sc.nextLine().trim();
                int val = Integer.parseInt(input);
                if (val >= min && val <= max) return val;
                warning("Please enter a number between " + min + " and " + max);
            } catch (NumberFormatException e) {
                warning("That's not a valid number. Try again.");
            }
        }
    }

    public static double promptDouble(Scanner sc, String message, double min, double max) {
        while (true) {
            System.out.print(BRIGHT_CYAN + "\n  » " + message + " (" + min + "-" + max + "): " + RESET);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val >= min && val <= max) return val;
                warning("Please enter a number between " + min + " and " + max);
            } catch (NumberFormatException e) {
                warning("That's not a valid number. Try again.");
            }
        }
    }

    /**
     * Yes/no confirmation prompt. Returns true for yes.
     */
    public static boolean confirm(Scanner sc, String message) {
        System.out.print(BRIGHT_YELLOW + "\n  » " + message + " (y/n): " + RESET);
        String answer = sc.nextLine().trim().toLowerCase();
        return answer.equals("y") || answer.equals("yes");
    }

    /**
     * "Press Enter to continue..." pause.
     * Classic UX pattern that gives the user time to read output.
     */
    public static void pressEnterToContinue(Scanner sc) {
        System.out.print(DIM + "\n  [ Press Enter to continue... ]" + RESET);
        sc.nextLine();
    }

    /**
     * Clears the screen (or at least tries to) and reprints the banner.
     * Works well on Unix terminals; on Windows it just adds whitespace.
     */
    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
}
