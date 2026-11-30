import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        try {
            JsonFileManager.createFilesIfNeeded();

            Map<String, Student> students = JsonFileManager.loadStudents();
            List<Course> courses = JsonFileManager.loadCourses();

            RegistrationService service = new RegistrationService(students, courses);
            Scanner scanner = new Scanner(System.in);

            System.out.println("Welcome to Course Registration System!");

            boolean running = true;
            while (running) {
                showMenu();
                System.out.print("Enter your choice: ");
                String choice = scanner.nextLine().trim();

                try {
                    switch (choice) {
                        case "1":
                            System.out.print("Enter student ID: ");
                            String studentId = scanner.nextLine().trim();
                            System.out.print("Enter student name: ");
                            String studentName = scanner.nextLine().trim();

                            if (studentId.isEmpty() || studentName.isEmpty()) {
                                System.out.println("ID and name cannot be empty.");
                            } else if (service.addStudent(studentId, studentName)) {
                                saveData(students, courses);
                                System.out.println("Student added successfully.");
                            } else {
                                System.out.println("Student ID already exists.");
                            }
                            break;

                        case "2":
                            service.viewStudents();
                            break;

                        case "3":
                            System.out.print("Enter course ID: ");
                            String courseId = scanner.nextLine().trim();
                            System.out.print("Enter course name: ");
                            String courseName = scanner.nextLine().trim();
                            System.out.print("Enter instructor name: ");
                            String instructor = scanner.nextLine().trim();
                            int seats = readInteger(scanner, "Enter available seats: ");

                            if (courseId.isEmpty() || courseName.isEmpty() || instructor.isEmpty()) {
                                System.out.println("Course details cannot be empty.");
                            } else if (service.addCourse(courseId, courseName, instructor, seats)) {
                                saveData(students, courses);
                                System.out.println("Course added successfully.");
                            } else {
                                System.out.println("Course ID already exists or seats are invalid.");
                            }
                            break;

                        case "4":
                            service.viewCourses();
                            break;

                        case "5":
                            System.out.print("Enter student ID: ");
                            String registerStudentId = scanner.nextLine().trim();
                            System.out.print("Enter course ID: ");
                            String registerCourseId = scanner.nextLine().trim();

                            if (service.registerStudent(registerStudentId, registerCourseId)) {
                                saveData(students, courses);
                                System.out.println("Registration successful.");
                            } else {
                                System.out.println("Registration failed. Check student/course, seats, or duplicate registration.");
                            }
                            break;

                        case "6":
                            System.out.print("Enter student ID: ");
                            service.viewRegistrations(scanner.nextLine().trim());
                            break;

                        case "7":
                            System.out.print("Enter student ID: ");
                            String dropStudentId = scanner.nextLine().trim();
                            System.out.print("Enter course ID to drop: ");
                            String dropCourseId = scanner.nextLine().trim();

                            if (service.dropCourse(dropStudentId, dropCourseId)) {
                                saveData(students, courses);
                                System.out.println("Course dropped successfully.");
                            } else {
                                System.out.println("Drop failed. Check student ID, course ID, and registration.");
                            }
                            break;

                        case "8":
                            System.out.print("Enter course ID: ");
                            Course found = service.searchCourse(scanner.nextLine().trim());
                            if (found == null) System.out.println("Course not found.");
                            else found.displayCourse();
                            break;

                        case "9":
                            System.out.print("Enter course ID: ");
                            service.checkSeats(scanner.nextLine().trim());
                            break;

                        case "10":
                            running = false;
                            System.out.println("Thank you for using Course Registration System!");
                            break;

                        default:
                            System.out.println("Invalid choice. Please enter 1 to 10.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid whole number.");
                } catch (IllegalArgumentException e) {
                    System.out.println("Could not read JSON data: " + e.getMessage());
                }
            }

            scanner.close();
        } catch (IOException e) {
            System.out.println("Unable to access JSON files: " + e.getMessage());
        }
    }

    private static void showMenu() {
        System.out.println();
        System.out.println("======================================");
        System.out.println("       COURSE REGISTRATION SYSTEM");
        System.out.println("======================================");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Add Course");
        System.out.println("4. View All Courses");
        System.out.println("5. Register Student for Course");
        System.out.println("6. View Student Registrations");
        System.out.println("7. Drop Course");
        System.out.println("8. Search Course");
        System.out.println("9. Check Available Seats");
        System.out.println("10. Exit");
        System.out.println("======================================");
    }

    private static int readInteger(Scanner scanner, String message) {
        while (true) {
            System.out.print(message);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                if (value < 0) {
                    System.out.println("Please enter zero or a positive number.");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private static void saveData(Map<String, Student> students, List<Course> courses)
            throws IOException {
        JsonFileManager.saveStudents(students);
        JsonFileManager.saveCourses(courses);
    }
}
