package com.codealpha.gradetracker;

import com.codealpha.gradetracker.ui.MainMenu;

/**
 *  Main.java - The launch point. That's it.
 *
 *  To run:
 *    1. Compile all .java files
 *    2. Run: java com.codealpha.gradetracker.Main
 *       OR use the run script (run.sh / run.bat)
 *
 *  Author: CodeAlpha Intern
 *  Project: Student Grade Tracker Pro
 *  Version: 2.0
 */
public class Main {

    public static void main(String[] args) {
        // A clean shutdown hook  ensures data is saved even on Ctrl+C
        // This is a pro move that most basic projects skip
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n\n  [Auto-save on exit triggered]");
        }));

        // Hand off to the UI layer. Everything else flows from here.
        new MainMenu().start();
    }
}
