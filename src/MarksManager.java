
public class MarksManager {

    public void addSubjectMarks(Student student,
                                String subjectName,
                                double maximumMarks,
                                double obtainedMarks) {

        // Validate student
        if (student == null) {
            throw new IllegalArgumentException(
                    "Student cannot be null!"
            );
        }

        // Validate subject name
        if (subjectName == null || subjectName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Subject name cannot be empty!"
            );
        }

        // Validate marks
        if (maximumMarks <= 0 || obtainedMarks < 0 ||
                obtainedMarks > maximumMarks) {

            throw new IllegalArgumentException(
                    "Invalid marks entered!"
            );
        }

        // Check duplicate subject
        for (Subject subject : student.getSubjects()) {

            if (subject.getSubjectName()
                    .equalsIgnoreCase(subjectName.trim())) {

                throw new IllegalArgumentException(
                        "Subject already exists for this student!"
                );
            }
        }

        // Create and add subject
        Subject subject = new Subject(
                subjectName.trim(),
                maximumMarks,
                obtainedMarks
        );

        student.addSubject(subject);
    }
}
