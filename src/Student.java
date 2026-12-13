
import java.util.ArrayList;

public class Student implements Comparable<Student> {

    private String studentId;
    private String name;
    private String rollNumber;

    private ArrayList<Subject> subjects;

    public Student(String studentId, String name, String rollNumber) {
        this.studentId = studentId;
        this.name = name;
        this.rollNumber = rollNumber;
        this.subjects = new ArrayList<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public ArrayList<Subject> getSubjects() {
        return subjects;
    }

    public void addSubject(Subject subject) {
        subjects.add(subject);
    }

    @Override
    public String toString() {
        return name + " (" + rollNumber + ")";
    }

    @Override
    public int compareTo(Student other) {
        int nameCompare = this.name.compareToIgnoreCase(other.name);
        if (nameCompare != 0) {
            return nameCompare;
        }
        return this.rollNumber.compareToIgnoreCase(other.rollNumber);
    }
}

