@echo off

REM  run.bat - Compile and run Student Grade Tracker Pro

REM Enable UTF-8 so emojis and box-drawing characters display correctly
chcp 65001 > nul

echo.
echo   Student Grade Tracker Pro -- CodeAlpha
echo   -----------------------------------------

REM Go to the script's own directory first (critical for spaces in path)
cd /d "%~dp0"

REM Create output folder
if not exist out mkdir out

echo   Compiling...

REM Compile directly - no temp file needed, glob works fine here
javac -d out -sourcepath src ^
  src\com\codealpha\gradetracker\Main.java ^
  src\com\codealpha\gradetracker\models\Student.java ^
  src\com\codealpha\gradetracker\models\Grade.java ^
  src\com\codealpha\gradetracker\models\Classroom.java ^
  src\com\codealpha\gradetracker\services\DataService.java ^
  src\com\codealpha\gradetracker\services\AnalyticsService.java ^
  src\com\codealpha\gradetracker\reports\ReportGenerator.java ^
  src\com\codealpha\gradetracker\ui\MainMenu.java ^
  src\com\codealpha\gradetracker\utils\ConsoleUtils.java ^
  src\com\codealpha\gradetracker\utils\IDGenerator.java

if %errorlevel% neq 0 (
    echo.
    echo   Compilation FAILED. Check errors above.
    pause
    exit /b 1
)

echo   Compilation successful!
echo.

java -Dstdout.encoding=UTF-8 -Dfile.encoding=UTF-8 -cp "out" com.codealpha.gradetracker.Main

pause