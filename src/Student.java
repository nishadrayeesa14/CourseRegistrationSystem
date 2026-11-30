import java.util.HashSet;
import java.util.Set;

public class Student {
    private String studentId;
    private String studentName;
    private Set<String> registeredCourses;

    public Student(String studentId, String studentName) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.registeredCourses = new HashSet<>();
    }

    public String getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public Set<String> getRegisteredCourses() {
        return registeredCourses;
    }

    public boolean registerCourse(String courseId) {
        return registeredCourses.add(courseId);
    }

    public boolean dropCourse(String courseId) {
        return registeredCourses.remove(courseId);
    }
}
