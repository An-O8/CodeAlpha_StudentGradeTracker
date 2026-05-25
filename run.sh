#!/bin/bash
#  run.sh - Compile and run Student Grade Tracker Pro
#
#  Usage: chmod +x run.sh && ./run.sh
#  Requires Java 11+ installed


echo ""
echo "  🎓 Student Grade Tracker Pro - CodeAlpha"
echo "  ─────────────────────────────────────────"

# Step 1: Create output directory for compiled classes
mkdir -p out

# Step 2: Find all .java source files
echo "  Compiling Java source files..."
SOURCES=$(find src -name "*.java")

# Step 3: Compile
javac -d out -sourcepath src $SOURCES 2>&1

if [ $? -ne 0 ]; then
  echo ""
  echo "  ❌ Compilation failed. Check errors above."
  exit 1
fi

echo "  ✅ Compilation successful!"
echo ""

# Step 4: Run the application from the out/ directory
java -cp out com.codealpha.gradetracker.Main
