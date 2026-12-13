import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

public class Analytics {

    public static Subject getHighestSubject(Student student) {

        Subject highest = null;

        for (Subject subject : student.getSubjects()) {

            if (highest == null ||
                    subject.getPercentage() > highest.getPercentage()) {

                highest = subject;
            }
        }

        return highest;
    }

    public static Subject getWeakestSubject(Student student) {

        Subject weakest = null;

        for (Subject subject : student.getSubjects()) {

            if (weakest == null ||
                    subject.getPercentage() < weakest.getPercentage()) {

                weakest = subject;
            }
        }

        return weakest;
    }

    public static Student getClassTopper(
            ArrayList<Student> students) {

        Student topper = null;

        for (Student student : students) {

            if (student.getSubjects().isEmpty()) {
                continue;
            }

            if (topper == null ||
                    PerformanceCalculator.calculatePercentage(student) >
                            PerformanceCalculator.calculatePercentage(topper)) {

                topper = student;
            }
        }

        return topper;
    }

    public static double calculateClassAverage(
            ArrayList<Student> students) {

        double total = 0;
        int count = 0;

        for (Student student : students) {

            if (!student.getSubjects().isEmpty()) {

                total += PerformanceCalculator.calculatePercentage(student);
                count++;
            }
        }

        if (count == 0) {
            return 0;
        }

        return total / count;
    }

    // ---- Class-level additions used by the console "Class Analytics" ----

    // Student with the lowest overall percentage (ignores students without marks)
    public static Student getLowestStudent(ArrayList<Student> students) {

        Student lowest = null;

        for (Student student : students) {

            if (student.getSubjects().isEmpty()) {
                continue;
            }

            if (lowest == null ||
                    PerformanceCalculator.calculatePercentage(student) <
                            PerformanceCalculator.calculatePercentage(lowest)) {

                lowest = student;
            }
        }

        return lowest;
    }

    public static int countPassed(ArrayList<Student> students) {

        int passed = 0;

        for (Student student : students) {
            if (GradeCalculator.calculateResult(student).equals("Pass")) {
                passed++;
            }
        }

        return passed;
    }

    public static int countFailed(ArrayList<Student> students) {

        int failed = 0;

        for (Student student : students) {
            if (GradeCalculator.calculateResult(student).equals("Fail")) {
                failed++;
            }
        }

        return failed;
    }

    public static int countWithMarks(ArrayList<Student> students) {

        int count = 0;

        for (Student student : students) {
            if (!student.getSubjects().isEmpty()) {
                count++;
            }
        }

        return count;
    }

    // Average percentage of each subject across the class (key = subject name,
    // case-insensitive; the first spelling seen is used for display).
    private static Map<String, double[]> subjectTotals(
            ArrayList<Student> students) {

        Map<String, double[]> totals = new LinkedHashMap<>();
        Map<String, String> display = new LinkedHashMap<>();

        for (Student student : students) {
            for (Subject subject : student.getSubjects()) {

                String key = subject.getSubjectName().toLowerCase();
                display.putIfAbsent(key, subject.getSubjectName());

                double[] t = totals.computeIfAbsent(
                        display.get(key), k -> new double[2]);
                t[0] += subject.getPercentage();
                t[1]++;
            }
        }

        return totals;
    }

    // Returns {subjectName, averagePercentage} or null if no marks exist.
    public static Object[] getClassHighestSubject(ArrayList<Student> students) {
        return pickSubject(students, true);
    }

    public static Object[] getClassWeakestSubject(ArrayList<Student> students) {
        return pickSubject(students, false);
    }

    private static Object[] pickSubject(ArrayList<Student> students,
                                        boolean highest) {

        Object[] best = null;
        double bestAvg = 0;

        for (Map.Entry<String, double[]> e : subjectTotals(students).entrySet()) {

            double avg = e.getValue()[0] / e.getValue()[1];

            if (best == null || (highest ? avg > bestAvg : avg < bestAvg)) {
                best = new Object[]{e.getKey(), avg};
                bestAvg = avg;
            }
        }

        return best;
    }

    // ---- Student Ranking & Sorting ----

    // Sorts students by overall percentage descending; students without marks go last.
    private static final Comparator<Student> PERCENTAGE_DESC_COMPARATOR =
            new Comparator<Student>() {
                @Override
                public int compare(Student s1, Student s2) {
                    boolean s1HasMarks = !s1.getSubjects().isEmpty();
                    boolean s2HasMarks = !s2.getSubjects().isEmpty();

                    if (s1HasMarks && !s2HasMarks) {
                        return -1;
                    }
                    if (!s1HasMarks && s2HasMarks) {
                        return 1;
                    }
                    if (!s1HasMarks) {
                        return s1.compareTo(s2);
                    }

                    double p1 = PerformanceCalculator.calculatePercentage(s1);
                    double p2 = PerformanceCalculator.calculatePercentage(s2);

                    int cmp = Double.compare(p2, p1);
                    if (cmp != 0) {
                        return cmp;
                    }

                    return s1.compareTo(s2);
                }
            };

    public static ArrayList<Student> getRankedStudents(ArrayList<Student> students) {
        ArrayList<Student> ranked = new ArrayList<>(students);
        Collections.sort(ranked, PERCENTAGE_DESC_COMPARATOR);
        return ranked;
    }

    public static ArrayList<Student> getStudentsSortedByName(ArrayList<Student> students) {
        ArrayList<Student> sorted = new ArrayList<>(students);
        Collections.sort(sorted);
        return sorted;
    }

    // Standard competition ranking (1, 1, 3) for a list already sorted by percentage descending.
    // Students without marks receive rank 0 (unranked).
    public static int[] calculateRanks(ArrayList<Student> rankedStudents) {
        int[] ranks = new int[rankedStudents.size()];
        int currentRank = 0;
        double prevPct = -1;

        for (int i = 0; i < rankedStudents.size(); i++) {
            Student s = rankedStudents.get(i);
            if (s.getSubjects().isEmpty()) {
                ranks[i] = 0;
                continue;
            }

            double pct = PerformanceCalculator.calculatePercentage(s);
            if (currentRank == 0 || Double.compare(pct, prevPct) != 0) {
                currentRank = i + 1;
                prevPct = pct;
            }
            ranks[i] = currentRank;
        }

        return ranks;
    }
}
