
public class Subject {

    private String subjectName;
    private double maximumMarks;
    private double obtainedMarks;

    public Subject(String subjectName, double maximumMarks,
                   double obtainedMarks) {

        if (subjectName == null || subjectName.trim().isEmpty()) {
            throw new IllegalArgumentException("Subject name is required.");
        }

        if (maximumMarks <= 0) {
            throw new IllegalArgumentException("Maximum marks must be positive.");
        }

        if (obtainedMarks < 0 || obtainedMarks > maximumMarks) {
            throw new IllegalArgumentException("Invalid obtained marks.");
        }

        this.subjectName = subjectName;
        this.maximumMarks = maximumMarks;
        this.obtainedMarks = obtainedMarks;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public double getMaximumMarks() {
        return maximumMarks;
    }

    public double getObtainedMarks() {
        return obtainedMarks;
    }

    public double getPercentage() {
        return (obtainedMarks / maximumMarks) * 100;
    }
}

