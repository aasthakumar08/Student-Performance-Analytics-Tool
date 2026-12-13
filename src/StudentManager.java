import java.util.ArrayList;

public class StudentManager {

    private ArrayList<Student> students;

    public StudentManager() {
        students = new ArrayList<>();
    }

    public void addStudent(Student student) {

        if (findStudent(student.getRollNumber()) != null) {
            throw new IllegalArgumentException(
                    "Roll number already exists!"
            );
        }

        if (findById(student.getStudentId()) != null) {
            throw new IllegalArgumentException(
                    "Student ID already exists!"
            );
        }

        students.add(student);
    }

    // Find by roll number (original method, unchanged behaviour)
    public Student findStudent(String rollNumber) {

        for (Student student : students) {

            if (student.getRollNumber().equalsIgnoreCase(rollNumber)) {
                return student;
            }
        }

        return null;
    }

    public Student findById(String studentId) {

        for (Student student : students) {

            if (student.getStudentId().equalsIgnoreCase(studentId)) {
                return student;
            }
        }

        return null;
    }

    // Partial, case-insensitive name search
    public ArrayList<Student> findByName(String name) {

        ArrayList<Student> matches = new ArrayList<>();
        String query = name.trim().toLowerCase();

        for (Student student : students) {

            if (student.getName().toLowerCase().contains(query)) {
                matches.add(student);
            }
        }

        return matches;
    }

    // Search by ID, roll number or name. Returns all matches (no duplicates).
    public ArrayList<Student> search(String query) {

        ArrayList<Student> matches = new ArrayList<>();
        String q = query.trim();

        Student byId = findById(q);
        if (byId != null) {
            matches.add(byId);
        }

        Student byRoll = findStudent(q);
        if (byRoll != null && !matches.contains(byRoll)) {
            matches.add(byRoll);
        }

        for (Student student : findByName(q)) {
            if (!matches.contains(student)) {
                matches.add(student);
            }
        }

        return matches;
    }

    public ArrayList<Student> getStudents() {
        return students;
    }
}
