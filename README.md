# Student Performance Analytics (Console Version)

Menu-driven Java console application (no Swing/AWT/JavaFX). Requires JDK 17 or newer.

## Open and run in IntelliJ IDEA
1. File > Open... and select the `javaproject1` folder.
2. If prompted, set the Project SDK (File > Project Structure > Project) to any JDK 17+.
3. Open `src/Main.java` and click the green Run arrow next to `main`.
4. Use the Run window as the console: type a menu number and press Enter.

## Run from a terminal
    cd javaproject1
    javac -d out src/*.java
    java -cp out Main

Type `cancel` at any prompt to return to the main menu.

## Classes
Main (entry point), ConsoleMenu (menu + screens), InputValidator (input checks),
Student, Subject, StudentManager, MarksManager, GradeCalculator,
PerformanceCalculator, Analytics, ReportGenerator.

Data is held in memory (ArrayList) for the session, as in the original project.
