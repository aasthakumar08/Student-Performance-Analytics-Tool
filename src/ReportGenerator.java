public class ReportGenerator {

    public static String generateReport(Student student) {

        StringBuilder report = new StringBuilder();
        String line = "========================================\n";
        String dash = "----------------------------------------\n";

        report.append(line);
        report.append("        STUDENT PERFORMANCE REPORT\n");
        report.append(line);

        report.append(String.format("Student ID   : %s%n", student.getStudentId()));
        report.append(String.format("Student Name : %s%n", student.getName()));
        report.append(String.format("Roll Number  : %s%n", student.getRollNumber()));

        report.append("\nSUBJECT-WISE PERFORMANCE\n");
        report.append(dash);

        if (student.getSubjects().isEmpty()) {

            report.append("Marks Not Entered\n");

        } else {

            report.append(String.format("%-18s %8s %9s %8s%n",
                    "Subject", "Max", "Obtained", "Percent"));
            report.append(dash);

            for (Subject subject : student.getSubjects()) {

                report.append(String.format("%-18s %8.2f %9.2f %7.2f%%%n",
                        shorten(subject.getSubjectName(), 18),
                        subject.getMaximumMarks(),
                        subject.getObtainedMarks(),
                        subject.getPercentage()));
            }
        }

        report.append(dash);

        double percentage =
                PerformanceCalculator.calculatePercentage(student);

        report.append(String.format("Total Obtained : %.2f%n",
                PerformanceCalculator.calculateTotal(student)));
        report.append(String.format("Total Maximum  : %.2f%n",
                PerformanceCalculator.calculateMaximum(student)));
        report.append(String.format("Overall Percent: %.2f%%%n", percentage));
        report.append(String.format("Average Marks  : %.2f%n",
                PerformanceCalculator.calculateAverage(student)));

        if (student.getSubjects().isEmpty()) {
            report.append("Final Grade    : Marks Not Entered\n");
        } else {
            report.append("Final Grade    : ")
                    .append(GradeCalculator.calculateGrade(percentage))
                    .append("\n");
        }

        report.append("Result         : ")
                .append(GradeCalculator.calculateResult(student))
                .append("\n");

        Subject highest = Analytics.getHighestSubject(student);
        Subject weakest = Analytics.getWeakestSubject(student);

        if (highest != null) {

            report.append(String.format("Highest Subject: %s (%.2f%%)%n",
                    highest.getSubjectName(), highest.getPercentage()));
            report.append(String.format("Weakest Subject: %s (%.2f%%)%n",
                    weakest.getSubjectName(), weakest.getPercentage()));
        }

        report.append(line);

        return report.toString();
    }

    private static String shorten(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
