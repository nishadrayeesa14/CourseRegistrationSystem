public class Course {
    private String courseId;
    private String courseName;
    private String instructor;
    private int availableSeats;

    public Course(String courseId, String courseName, String instructor, int availableSeats) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.instructor = instructor;
        this.availableSeats = availableSeats;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getInstructor() {
        return instructor;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public boolean hasAvailableSeats() {
        return availableSeats > 0;
    }

    public void registerStudent() {
        if (hasAvailableSeats()) {
            availableSeats--;
        }
    }

    public void dropStudent() {
        availableSeats++;
    }

    public void displayCourse() {
        System.out.println("Course ID: " + courseId);
        System.out.println("Course Name: " + courseName);
        System.out.println("Instructor: " + instructor);
        System.out.println("Available Seats: " + availableSeats);
        System.out.println("-----------------------------------");
    }
}
