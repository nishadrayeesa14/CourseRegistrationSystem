import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RegistrationService {
    private Map<String, Student> students;
    private List<Course> courses;

    public RegistrationService(Map<String, Student> students, List<Course> courses) {
        this.students = students;
        this.courses = courses;
    }

    public boolean addStudent(String id, String name) {
        if (students.containsKey(id)) return false;
        students.put(id, new Student(id, name));
        return true;
    }

    public boolean addCourse(String id, String name, String instructor, int seats) {
        if (findCourse(id) != null || seats < 0) return false;
        courses.add(new Course(id, name, instructor, seats));
        return true;
    }

    public void viewStudents() {
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }

        for (Student student : students.values()) {
            System.out.println(student.getStudentId() + " - " + student.getStudentName());
        }
    }

    public void viewCourses() {
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }

        for (Course course : courses) course.displayCourse();
    }

    public boolean registerStudent(String studentId, String courseId) {
        Student student = students.get(studentId);
        Course course = findCourse(courseId);

        if (student == null || course == null || !course.hasAvailableSeats()) return false;
        if (!student.registerCourse(courseId)) return false;

        course.registerStudent();
        return true;
    }

    public boolean dropCourse(String studentId, String courseId) {
        Student student = students.get(studentId);
        Course course = findCourse(courseId);

        if (student == null || course == null) return false;
        if (!student.dropCourse(courseId)) return false;

        course.dropStudent();
        return true;
    }

    public void viewRegistrations(String studentId) {
        Student student = students.get(studentId);
        if (student == null) {
            System.out.println("Student not found.");
            return;
        }

        System.out.println("Registered courses for " + student.getStudentName() + ":");
        if (student.getRegisteredCourses().isEmpty()) {
            System.out.println("No courses registered.");
            return;
        }

        for (String courseId : student.getRegisteredCourses()) {
            Course course = findCourse(courseId);
            if (course != null) {
                System.out.println(course.getCourseId() + " - " + course.getCourseName());
            }
        }
    }

    public Course searchCourse(String courseId) {
        return findCourse(courseId);
    }

    public void checkSeats(String courseId) {
        Course course = findCourse(courseId);
        if (course == null) {
            System.out.println("Course not found.");
        } else {
            System.out.println("Available seats for " + course.getCourseName() + ": "
                    + course.getAvailableSeats());
        }
    }

    private Course findCourse(String courseId) {
        for (Course course : courses) {
            if (course.getCourseId().equalsIgnoreCase(courseId)) return course;
        }
        return null;
    }
}
