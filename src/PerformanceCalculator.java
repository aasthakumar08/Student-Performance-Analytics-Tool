
public class PerformanceCalculator {

    public static double calculateTotal(Student student) {

        double total = 0;

        for (Subject subject : student.getSubjects()) {
            total += subject.getObtainedMarks();
        }

        return total;
    }

    public static double calculateMaximum(Student student) {

        double total = 0;

        for (Subject subject : student.getSubjects()) {
            total += subject.getMaximumMarks();
        }

        return total;
    }

    public static double calculatePercentage(Student student) {

        double maximum = calculateMaximum(student);

        if (maximum == 0) {
            return 0;
        }

        return (calculateTotal(student) / maximum) * 100;
    }

    public static double calculateAverage(Student student) {

        int count = student.getSubjects().size();

        if (count == 0) {
            return 0;
        }

        return calculateTotal(student) / count;
    }
}
