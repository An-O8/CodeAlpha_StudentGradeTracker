# sStudent Grade Tracker Pro
### CodeAlpha Java Internship - Task 1

> A feature rich, console based Java application for managing student grades, attendance, analytics and academic insights. Built with clean OOP design, data persistence and a beautiful ANSI colored terminal UI.

---

## Features

### Student Management
- Add, edit and remove students with unique auto generated IDs (e.g., `STU-2024-001`)
- Store name, email, age, major and enrollment date
- Add timestamped teacher remarks per student

### Grade Management
- Enter grades per subject with exam type (Quiz, Midterm, Final, Assignment etc)
- **Bulk grade entry** - enter a whole class's scores for one subject at once
- GPA calculation on a **4.0 scale** with letter grades (A+, A, A-, B+, ...)
- **Trend analysis** per subject (Improving /Declining / Stable)

### Attendance Tracking
- Mark present/absent for the whole class or individual students
- Attendance percentage with visual progress bars
- At risk flagging (below 75% attendance)

### Reports
- Full individual student report cards
- Class summary with grade distribution chart
- Class leaderboard with rank and tie handling
- At risk student alerts (GPA < 2.0)

### Analytics Engine
- **Class Statistics**: Mean, Median, Standard Deviation, Min/Max GPA
- **Subject Analysis**: Class wide averages ranked by difficulty
- **Smart Insights**: Personalized rule based recommendations per student
- Identifies easiest and hardest subjects across the class

### Data Persistence
- Auto-saves after every operation - no data loss
- Saves to structured **CSV files** in `data/` directory
- **Export** a full class report to CSV (opens in Excel!)
- Data survives between sessions - load continues exactly where you left off

### Beautiful UI
- ANSI colored terminal interface (works on Linux, macOS, Windows 10+)
- Visual progress bars for scores and attendance
- Color coded GPA (green = great, red = failing)
- Formatted tables with auto-sized columns

---

## How to Run

### Requirements
- Java 11 or higher (`java --version` to check)

### Linux / macOS
```bash
chmod +x run.sh
./run.sh
```

### Windows
```
Double click run.bat
```

### Manual Compile + Run
```bash
# From the StudentGradeTracker/ directory:
mkdir out
find src -name "*.java" | xargs javac -d out -sourcepath src
java -cp out com.codealpha.gradetracker.Main
```

---

## 📁 Project Structure

```
StudentGradeTracker/
├── src/
│   └── com/codealpha/gradetracker/
│       ├── Main.java                     - Entry point
│       ├── models/
│       │   ├── Student.java              - Student data + academic logic
│       │   ├── Grade.java                - Individual grade entry
│       │   └── Classroom.java            - Group of students + analytics
│       ├── services/
│       │   ├── DataService.java          - File I/O (save/load/export)
│       │   └── AnalyticsService.java     - Statistics + smart insights
│       ├── reports/
│       │   └── ReportGenerator.java      - All formatted output
│       ├── ui/
│       │   └── MainMenu.java             - Console UI + navigation
│       └── utils/
│           ├── ConsoleUtils.java         - ANSI colors, tables, prompts
│           └── IDGenerator.java          - Student/Class ID generation
├── data/                                 - Auto-created on first run
│   ├── students.csv
│   ├── grades.csv
│   ├── classes.csv
│   ├── remarks.csv
│   └── attendance.csv
├── run.sh                                - Unix run script
├── run.bat                               - Windows run script
└── README.md
```

---

## OOP Concepts Used

| Concept | Where |
|---|---|
| **Encapsulation** | All model classes with private fields + getters/setters |
| **Abstraction** | Services separate from UI; clean interfaces between layers |
| **Inheritance** | `Student implements Comparable<Student>` for sorting |
| **Polymorphism** | Sorting via Comparable - `Collections.sort()` works automatically |
| **Collections** | ArrayList, LinkedHashMap, TreeMap, Stream API |
| **File I/O** | BufferedReader, PrintWriter, CSV parsing |
| **Generics** | Used throughout collections and Optional<> |
| **Optional** | `findStudent()` returns `Optional<Student>` - null-safe |
| **Lambda/Streams** | Used heavily in analytics and sorting |
| **Inner Classes** | `ClassStats`, `RankedStudent` inside AnalyticsService |

---

## GPA Scale

| Percentage | GPA | Letter |
|---|---|---|
| 97–100 | 4.0 | A+ |
| 93–96  | 4.0 | A  |
| 90–92  | 3.7 | A- |
| 87–89  | 3.3 | B+ |
| 83–86  | 3.0 | B  |
| 80–82  | 2.7 | B- |
| 70–79  | 2.0–2.3 | C |
| 60–69  | 0.7–1.7 | D |
| < 60   | 0.0 | F |

---

## Built For

**CodeAlpha Java Programming Internship - Task 1: Student Grade Tracker**

GitHub repo name: `CodeAlpha_StudentGradeTracker`

---

*Made with Java and a lot of care.*
