import java.util.ArrayList;
import java.util.Scanner;

/** Text-based user interface: menu loop and one method per menu option. */
public class ConsoleMenu {

    private static final String LINE = "========================================";

    private final StudentManager studentManager = new StudentManager();
    private final MarksManager marksManager = new MarksManager();
    private final InputValidator input;

    public ConsoleMenu(Scanner scanner) {
        this.input = new InputValidator(scanner);
    }

    public void run() {

        boolean running = true;

        try {
            while (running) {

                printMenu();
                int choice = input.readMenuChoice("Enter your choice: ", 1, 8);
                System.out.println();

                try {
                    switch (choice) {
                        case 1 -> registerStudent();
                        case 2 -> enterMarks();
                        case 3 -> viewStudentReport();
                        case 4 -> viewAllStudents();
                        case 5 -> searchStudent();
                        case 6 -> classAnalytics();
                        case 7 -> studentRankingSystem();
                        case 8 -> running = false;
                    }
                } catch (InputValidator.CancelledException e) {
                    System.out.println("\n  Operation cancelled.");
                } catch (IllegalArgumentException e) {
                    System.out.println("  Error: " + e.getMessage());
                }
            }
        } catch (IllegalStateException e) {
            // input stream closed (e.g. Ctrl+D) - leave quietly
            System.out.println();
        }

        System.out.println("Thank you for using Student Performance Analytics. Goodbye!");
    }

    private void printMenu() {
        System.out.println();
        System.out.println(LINE);
        System.out.println("    STUDENT PERFORMANCE ANALYTICS");
        System.out.println(LINE);
        System.out.println();
        System.out.println("1. Register New Student");
        System.out.println("2. Enter Subject Marks");
        System.out.println("3. View Student Report");
        System.out.println("4. View All Students");
        System.out.println("5. Search Student");
        System.out.println("6. Class Analytics");
        System.out.println("7. Student Ranking System");
        System.out.println("8. Exit");
        System.out.println();
    }

    // ---------------------------------------------------------------- 1
    private void registerStudent() {

        System.out.println("--- Register New Student (type 'cancel' to go back) ---");

        String id;
        while (true) {
            id = input.readNonEmpty("Student ID    : ", "Student ID");
            if (!InputValidator.isValidId(id)) {
                System.out.println("  Error: Student ID can contain only letters, numbers, _ and -");
            } else if (studentManager.findById(id) != null) {
                System.out.println("  Error: Student ID already exists!");
            } else {
                break;
            }
        }

        String name;
        while (true) {
            name = input.readNonEmpty("Student Name  : ", "Student name");
            if (InputValidator.isValidName(name)) {
                break;
            }
            System.out.println("  Error: Please enter a valid student name (letters, spaces, . ' -).");
        }

        String roll;
        while (true) {
            roll = input.readNonEmpty("Roll Number   : ", "Roll number");
            if (!InputValidator.isValidRoll(roll)) {
                System.out.println("  Error: Roll number can contain only letters, numbers, _ and -");
            } else if (studentManager.findStudent(roll) != null) {
                System.out.println("  Error: Roll number already exists!");
            } else {
                break;
            }
        }

        studentManager.addStudent(new Student(id, name, roll));
        System.out.println("\n  Student registered successfully!");
    }

    // ---------------------------------------------------------------- 2
    private void enterMarks() {

        if (studentManager.getStudents().isEmpty()) {
            System.out.println("  No students registered yet. Please register a student first (option 1).");
            return;
        }

        System.out.println("--- Enter Subject Marks (type 'cancel' to go back) ---");
        printStudentTable(studentManager.getStudents());

        Student student = selectStudent("Enter Roll Number or Student ID: ");

        System.out.println("\n  Entering marks for: " + student);

        boolean more = true;
        while (more) {

            String subject = input.readNonEmpty("Subject Name   : ", "Subject name");

            if (hasSubject(student, subject)) {
                System.out.println("  Error: Subject already exists for this student!");
                continue;
            }

            double max = input.readPositiveNumber("Maximum Marks  : ", "Maximum marks");
            double obtained = input.readObtainedMarks("Obtained Marks : ", max);

            marksManager.addSubjectMarks(student, subject, max, obtained);
            System.out.println("  Marks saved. (" + student.getSubjects().size()
                    + " subject(s) for this student)");

            more = input.readYesNo("\nAdd another subject? (y/n): ");
        }
    }

    private boolean hasSubject(Student student, String name) {
        for (Subject s : student.getSubjects()) {
            if (s.getSubjectName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    private Student selectStudent(String prompt) {

        while (true) {

            String key = input.readNonEmpty(prompt, "Roll number / ID");

            Student s = studentManager.findStudent(key);
            if (s == null) {
                s = studentManager.findById(key);
            }

            if (s != null) {
                return s;
            }

            System.out.println("  No student found with that Roll Number or ID. Try again.");
        }
    }

    // ---------------------------------------------------------------- 3
    private void viewStudentReport() {

        if (studentManager.getStudents().isEmpty()) {
            System.out.println("  No students registered yet.");
            return;
        }

        System.out.println("--- View Student Report (type 'cancel' to go back) ---");
        Student student = selectStudent("Enter Roll Number or Student ID: ");
        System.out.println();
        System.out.print(ReportGenerator.generateReport(student));
    }

    // ---------------------------------------------------------------- 4
    private void viewAllStudents() {

        if (studentManager.getStudents().isEmpty()) {
            System.out.println("  No students registered yet.");
            return;
        }

        System.out.println("--- All Students ---");
        printStudentTable(studentManager.getStudents());
    }

    private void printStudentTable(ArrayList<Student> students) {

        String format = "%-12s %-22s %-12s %-9s %-10s %-7s %-17s%n";
        String header = String.format(format, "Student ID", "Name", "Roll No",
                "Subjects", "Overall %", "Grade", "Result");

        System.out.println("-".repeat(header.length() - 1));
        System.out.print(header);
        System.out.println("-".repeat(header.length() - 1));

        for (Student s : students) {

            boolean hasMarks = !s.getSubjects().isEmpty();
            double pct = PerformanceCalculator.calculatePercentage(s);

            System.out.printf(format,
                    cut(s.getStudentId(), 12),
                    cut(s.getName(), 22),
                    cut(s.getRollNumber(), 12),
                    s.getSubjects().size(),
                    hasMarks ? String.format("%.2f%%", pct) : "-",
                    hasMarks ? GradeCalculator.calculateGrade(pct) : "-",
                    GradeCalculator.calculateResult(s));
        }

        System.out.println("-".repeat(header.length() - 1));
        System.out.println("Total students: " + students.size());
    }

    private String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }

    // ---------------------------------------------------------------- 5
    private void searchStudent() {

        if (studentManager.getStudents().isEmpty()) {
            System.out.println("  No students registered yet.");
            return;
        }

        System.out.println("--- Search Student (type 'cancel' to go back) ---");
        String query = input.readNonEmpty("Enter Student ID, Roll Number or Name: ", "Search text");

        ArrayList<Student> matches = studentManager.search(query);

        if (matches.isEmpty()) {
            System.out.println("\n  No student found matching \"" + query + "\".");
            return;
        }

        System.out.println("\n  " + matches.size() + " student(s) found.\n");

        for (Student s : matches) {
            System.out.print(ReportGenerator.generateReport(s));
            System.out.println();
        }
    }

    // ---------------------------------------------------------------- 6
    private void classAnalytics() {

        ArrayList<Student> students = studentManager.getStudents();

        System.out.println(LINE);
        System.out.println("            CLASS ANALYTICS");
        System.out.println(LINE);
        System.out.println("Total Registered Students : " + students.size());

        int withMarks = Analytics.countWithMarks(students);

        if (students.isEmpty()) {
            System.out.println("\n  No students registered yet.");
            System.out.println(LINE);
            return;
        }

        System.out.println("Students With Marks       : " + withMarks);

        if (withMarks == 0) {
            System.out.println("\n  Marks Not Entered for any student - no analytics available.");
            System.out.println(LINE);
            return;
        }

        System.out.printf("Class Average Percentage  : %.2f%%%n",
                Analytics.calculateClassAverage(students));

        Student topper = Analytics.getClassTopper(students);
        Student lowest = Analytics.getLowestStudent(students);

        System.out.printf("Class Topper              : %s (%s) - %.2f%%%n",
                topper.getName(), topper.getRollNumber(),
                PerformanceCalculator.calculatePercentage(topper));
        System.out.printf("Lowest-Performing Student : %s (%s) - %.2f%%%n",
                lowest.getName(), lowest.getRollNumber(),
                PerformanceCalculator.calculatePercentage(lowest));

        Object[] best = Analytics.getClassHighestSubject(students);
        Object[] worst = Analytics.getClassWeakestSubject(students);

        System.out.printf("Highest-Performing Subject: %s (avg %.2f%%)%n", best[0], (double) best[1]);
        System.out.printf("Weakest-Performing Subject: %s (avg %.2f%%)%n", worst[0], (double) worst[1]);

        System.out.println("Total Passed Students     : " + Analytics.countPassed(students));
        System.out.println("Total Failed Students     : " + Analytics.countFailed(students));

        int noMarks = students.size() - withMarks;
        if (noMarks > 0) {
            System.out.println("(" + noMarks + " student(s) without marks are excluded from the results above.)");
        }

        System.out.println(LINE);
    }

    // ---------------------------------------------------------------- 7
    private void studentRankingSystem() {

        ArrayList<Student> students = studentManager.getStudents();

        if (students.isEmpty()) {
            System.out.println("  No students registered yet.");
            return;
        }

        while (true) {
            System.out.println();
            System.out.println(LINE);
            System.out.println("        STUDENT RANKING SYSTEM");
            System.out.println(LINE);
            System.out.println("1. View Rankings & Top 3 (by Percentage)");
            System.out.println("2. View Students Sorted by Name (A-Z)");
            System.out.println("3. Back to Main Menu");
            System.out.println();

            int choice = input.readMenuChoice("Enter your choice: ", 1, 3);
            System.out.println();

            if (choice == 1) {
                showRankedStudents(students);
            } else if (choice == 2) {
                showStudentsSortedByName(students);
            } else {
                return;
            }
        }
    }

    private void showRankedStudents(ArrayList<Student> students) {

        ArrayList<Student> ranked = Analytics.getRankedStudents(students);
        int[] ranks = Analytics.calculateRanks(ranked);

        System.out.println("--- Top 3 Students ---");
        boolean anyRanked = false;
        for (int i = 0; i < ranked.size(); i++) {
            if (ranks[i] >= 1 && ranks[i] <= 3) {
                Student s = ranked.get(i);
                double pct = PerformanceCalculator.calculatePercentage(s);
                System.out.printf("  Rank %d: %s (%s) - %.2f%% (%s)%n",
                        ranks[i],
                        s.getName(),
                        s.getRollNumber(),
                        pct,
                        GradeCalculator.calculateGrade(pct));
                anyRanked = true;
            }
        }

        if (!anyRanked) {
            System.out.println("  Marks Not Entered for any student yet.");
        }

        System.out.println();
        System.out.println("--- All Students Ranked by Percentage ---");

        String format = "%-6s %-12s %-22s %-12s %-10s %-7s %-17s%n";
        String header = String.format(format, "Rank", "Student ID", "Name",
                "Roll No", "Overall %", "Grade", "Result");

        System.out.println("-".repeat(header.length() - 1));
        System.out.print(header);
        System.out.println("-".repeat(header.length() - 1));

        for (int i = 0; i < ranked.size(); i++) {
            Student s = ranked.get(i);
            boolean hasMarks = !s.getSubjects().isEmpty();
            double pct = PerformanceCalculator.calculatePercentage(s);
            String rankText = ranks[i] > 0 ? String.valueOf(ranks[i]) : "-";

            System.out.printf(format,
                    rankText,
                    cut(s.getStudentId(), 12),
                    cut(s.getName(), 22),
                    cut(s.getRollNumber(), 12),
                    hasMarks ? String.format("%.2f%%", pct) : "-",
                    hasMarks ? GradeCalculator.calculateGrade(pct) : "-",
                    GradeCalculator.calculateResult(s));
        }

        System.out.println("-".repeat(header.length() - 1));
        System.out.println("Total students: " + ranked.size());
    }

    private void showStudentsSortedByName(ArrayList<Student> students) {
        ArrayList<Student> sorted = Analytics.getStudentsSortedByName(students);
        System.out.println("--- Students Sorted Alphabetically (A-Z) ---");
        printStudentTable(sorted);
    }
}
