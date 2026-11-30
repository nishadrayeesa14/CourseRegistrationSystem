import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * Small JSON file helper for this beginner project.
 * It uses only Java's built-in classes, so no external JAR is needed.
 */
public class JsonFileManager {

    private static final Path DATA_FOLDER = Path.of("data");
    private static final Path STUDENTS_FILE = DATA_FOLDER.resolve("students.json");
    private static final Path COURSES_FILE = DATA_FOLDER.resolve("courses.json");

    public static void createFilesIfNeeded() throws IOException {
        Files.createDirectories(DATA_FOLDER);
        if (!Files.exists(STUDENTS_FILE)) {
            Files.writeString(STUDENTS_FILE, "[]", StandardCharsets.UTF_8);
        }
        if (!Files.exists(COURSES_FILE)) {
            Files.writeString(COURSES_FILE, "[]", StandardCharsets.UTF_8);
        }
    }

    public static void saveStudents(Map<String, Student> students) throws IOException {
        StringBuilder json = new StringBuilder("[\n");
        int count = 0;

        for (Student student : students.values()) {
            if (count++ > 0) json.append(",\n");
            json.append("  {\n");
            json.append("    \"studentId\": ").append(quote(student.getStudentId())).append(",\n");
            json.append("    \"studentName\": ").append(quote(student.getStudentName())).append(",\n");
            json.append("    \"registeredCourses\": ").append(stringArray(student.getRegisteredCourses())).append("\n");
            json.append("  }");
        }

        json.append("\n]");
        Files.writeString(STUDENTS_FILE, json.toString(), StandardCharsets.UTF_8);
    }

    public static void saveCourses(List<Course> courses) throws IOException {
        StringBuilder json = new StringBuilder("[\n");

        for (int i = 0; i < courses.size(); i++) {
            Course course = courses.get(i);
            if (i > 0) json.append(",\n");
            json.append("  {\n");
            json.append("    \"courseId\": ").append(quote(course.getCourseId())).append(",\n");
            json.append("    \"courseName\": ").append(quote(course.getCourseName())).append(",\n");
            json.append("    \"instructor\": ").append(quote(course.getInstructor())).append(",\n");
            json.append("    \"availableSeats\": ").append(course.getAvailableSeats()).append("\n");
            json.append("  }");
        }

        json.append("\n]");
        Files.writeString(COURSES_FILE, json.toString(), StandardCharsets.UTF_8);
    }

    public static Map<String, Student> loadStudents() throws IOException {
        Map<String, Student> students = new HashMap<>();
        String json = Files.readString(STUDENTS_FILE, StandardCharsets.UTF_8).trim();
        Object parsed = new Parser(json).parse();

        for (Object item : asList(parsed)) {
            Map<String, Object> row = asMap(item);
            String id = asString(row.get("studentId"));
            String name = asString(row.get("studentName"));
            Student student = new Student(id, name);

            Object registered = row.get("registeredCourses");
            if (registered instanceof List<?>) {
                for (Object courseId : asList(registered)) {
                    student.registerCourse(asString(courseId));
                }
            }
            students.put(id, student);
        }
        return students;
    }

    public static List<Course> loadCourses() throws IOException {
        List<Course> courses = new ArrayList<>();
        String json = Files.readString(COURSES_FILE, StandardCharsets.UTF_8).trim();
        Object parsed = new Parser(json).parse();

        for (Object item : asList(parsed)) {
            Map<String, Object> row = asMap(item);
            courses.add(new Course(
                asString(row.get("courseId")),
                asString(row.get("courseName")),
                asString(row.get("instructor")),
                ((Number) row.get("availableSeats")).intValue()
            ));
        }
        return courses;
    }

    private static String stringArray(Set<String> values) {
        StringBuilder result = new StringBuilder("[");
        int count = 0;
        for (String value : values) {
            if (count++ > 0) result.append(", ");
            result.append(quote(value));
        }
        return result.append("]").toString();
    }

    private static String quote(String value) {
        String escaped = value.replace("\\", "\\\\")
                              .replace("\"", "\\\"")
                              .replace("\n", "\\n")
                              .replace("\r", "\\r")
                              .replace("\t", "\\t");
        return "\"" + escaped + "\"";
    }

    @SuppressWarnings("unchecked")
    private static List<Object> asList(Object value) {
        if (!(value instanceof List<?>)) {
            throw new IllegalArgumentException("Expected a JSON array.");
        }
        return (List<Object>) value;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        if (!(value instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("Expected a JSON object.");
        }
        return (Map<String, Object>) value;
    }

    private static String asString(Object value) {
        if (!(value instanceof String)) {
            throw new IllegalArgumentException("Expected a JSON string.");
        }
        return (String) value;
    }

    // A small parser that reads the JSON objects and arrays used in this project.
    private static class Parser {
        private final String input;
        private int position = 0;

        Parser(String input) {
            this.input = input;
        }

        Object parse() {
            skipWhitespace();
            Object value = readValue();
            skipWhitespace();
            if (position != input.length()) {
                throw error("Unexpected characters after JSON data");
            }
            return value;
        }

        private Object readValue() {
            skipWhitespace();
            if (position >= input.length()) throw error("Unexpected end of JSON");

            char ch = input.charAt(position);
            if (ch == '{') return readObject();
            if (ch == '[') return readArray();
            if (ch == '"') return readString();
            if (ch == '-' || Character.isDigit(ch)) return readNumber();
            if (input.startsWith("true", position)) { position += 4; return true; }
            if (input.startsWith("false", position)) { position += 5; return false; }
            if (input.startsWith("null", position)) { position += 4; return null; }
            throw error("Invalid JSON value");
        }

        private Map<String, Object> readObject() {
            Map<String, Object> object = new HashMap<>();
            position++; // {
            skipWhitespace();
            if (take('}')) return object;

            while (true) {
                skipWhitespace();
                String key = readString();
                skipWhitespace();
                expect(':');
                object.put(key, readValue());
                skipWhitespace();
                if (take('}')) return object;
                expect(',');
            }
        }

        private List<Object> readArray() {
            List<Object> array = new ArrayList<>();
            position++; // [
            skipWhitespace();
            if (take(']')) return array;

            while (true) {
                array.add(readValue());
                skipWhitespace();
                if (take(']')) return array;
                expect(',');
            }
        }

        private String readString() {
            expect('"');
            StringBuilder result = new StringBuilder();
            while (position < input.length()) {
                char ch = input.charAt(position++);
                if (ch == '"') return result.toString();
                if (ch == '\\') {
                    if (position >= input.length()) throw error("Invalid escape");
                    char escaped = input.charAt(position++);
                    switch (escaped) {
                        case '"': result.append('"'); break;
                        case '\\': result.append('\\'); break;
                        case '/': result.append('/'); break;
                        case 'b': result.append('\b'); break;
                        case 'f': result.append('\f'); break;
                        case 'n': result.append('\n'); break;
                        case 'r': result.append('\r'); break;
                        case 't': result.append('\t'); break;
                        case 'u':
                            if (position + 4 > input.length()) throw error("Invalid unicode escape");
                            result.append((char) Integer.parseInt(input.substring(position, position + 4), 16));
                            position += 4;
                            break;
                        default: throw error("Invalid escape character");
                    }
                } else {
                    result.append(ch);
                }
            }
            throw error("Unclosed JSON string");
        }

        private Number readNumber() {
            int start = position;
            if (input.charAt(position) == '-') position++;
            while (position < input.length() && Character.isDigit(input.charAt(position))) position++;
            if (position < input.length() && input.charAt(position) == '.') {
                position++;
                while (position < input.length() && Character.isDigit(input.charAt(position))) position++;
                return Double.parseDouble(input.substring(start, position));
            }
            return Integer.parseInt(input.substring(start, position));
        }

        private void skipWhitespace() {
            while (position < input.length() && Character.isWhitespace(input.charAt(position))) position++;
        }

        private boolean take(char expected) {
            if (position < input.length() && input.charAt(position) == expected) {
                position++;
                return true;
            }
            return false;
        }

        private void expect(char expected) {
            skipWhitespace();
            if (!take(expected)) throw error("Expected '" + expected + "'");
        }

        private IllegalArgumentException error(String message) {
            return new IllegalArgumentException(message + " at position " + position);
        }
    }
}
