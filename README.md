# CourseRegistrationSystem

A beginner-friendly command-line Java project using:
- Java Collection Framework
- JSON file storage
- No Maven, no database, and no external JAR files

REQUIREMENTS
------------
- JDK 17 or later
- VS Code, IntelliJ IDEA, or any Java editor

FOLDER STRUCTURE
----------------
CourseRegistrationSystem/
  src/
    Main.java
    Student.java
    Course.java
    RegistrationService.java
    JsonFileManager.java
  data/
    students.json
    courses.json

HOW TO RUN (Windows Command Prompt)
-----------------------------------
1. Open Command Prompt in the CourseRegistrationSystem folder.
2. Compile:
   javac -d out src\*.java
3. Run:
   java -cp out Main

HOW TO RUN (macOS / Linux Terminal)
-----------------------------------
1. Open Terminal in the CourseRegistrationSystem folder.
2. Compile:
   javac -d out src/*.java
3. Run:
   java -cp out Main

IMPORTANT
---------
Run the program from the main CourseRegistrationSystem folder.
The data folder is created automatically if it does not exist.
Student and course details are saved in JSON files after changes.
Do not delete the JSON files if you want to keep your saved data.

COLLECTIONS USED
----------------
- HashMap: stores students using student ID as the key.
- ArrayList: stores courses.
- HashSet: stores unique course registrations.
