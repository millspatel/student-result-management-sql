package srms;

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Console menu for the Student Result Management System.
 */
public class Main {

    private static final StudentDAO students = new StudentDAO();
    private static final MarksDAO marks = new MarksDAO();
    private static final ReportDAO reports = new ReportDAO();

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        while (true) {
            System.out.println();
            System.out.println("=== Student Result Management System ===");
            System.out.println(" 1) List students        2) Add student");
            System.out.println(" 3) Update student       4) Delete student");
            System.out.println(" 5) Enter marks          6) Report card");
            System.out.println(" 7) Toppers              8) Weak subjects");
            System.out.println(" 9) Backlogs             0) Exit");
            System.out.print("> ");
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1": listStudents(); break;
                    case "2": addStudent(in); break;
                    case "3": updateStudent(in); break;
                    case "4": deleteStudent(in); break;
                    case "5": enterMarks(in); break;
                    case "6": reports.reportCard(readInt(in, "Student id: ")); break;
                    case "7": reports.toppers(readInt(in, "How many toppers: ")); break;
                    case "8": reports.weakSubjects(readInt(in, "Average below: ")); break;
                    case "9": reports.backlogs(); break;
                    case "0": return;
                    default: System.out.println("Unknown option");
                }
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    private static void listStudents() throws SQLException {
        List<Student> all = students.findAll();
        System.out.printf("%-4s %-11s %-20s %-6s %s%n", "Id", "Roll no", "Name", "Branch", "Semester");
        all.forEach(System.out::println);
    }

    private static void addStudent(Scanner in) throws SQLException {
        String roll = readLine(in, "Roll no: ");
        String name = readLine(in, "Name: ");
        String branch = readLine(in, "Branch: ");
        int sem = readInt(in, "Semester (1-8): ");
        int id = students.create(new Student(roll, name, branch, sem));
        System.out.println("Added student with id " + id);
    }

    private static void updateStudent(Scanner in) throws SQLException {
        int id = readInt(in, "Student id: ");
        Student s = students.findById(id).orElse(null);
        if (s == null) {
            System.out.println("No student with id " + id);
            return;
        }
        String name = readLine(in, "Name [" + s.getName() + "]: ");
        String branch = readLine(in, "Branch [" + s.getBranch() + "]: ");
        String sem = readLine(in, "Semester [" + s.getSemester() + "]: ");
        if (!name.isEmpty()) s.setName(name);
        if (!branch.isEmpty()) s.setBranch(branch);
        if (!sem.isEmpty()) s.setSemester(Integer.parseInt(sem));
        System.out.println(students.update(s) ? "Updated" : "Nothing updated");
    }

    private static void deleteStudent(Scanner in) throws SQLException {
        int id = readInt(in, "Student id: ");
        System.out.println(students.delete(id) ? "Deleted (marks removed by cascade)" : "No student with id " + id);
    }

    private static void enterMarks(Scanner in) throws SQLException {
        int id = readInt(in, "Student id: ");
        int n = readInt(in, "How many subjects: ");
        Map<Integer, Integer> entries = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            int subjectId = readInt(in, "  Subject id: ");
            int value = readInt(in, "  Marks: ");
            entries.put(subjectId, value);
        }
        marks.saveMarks(id, entries);
        System.out.println("Saved " + entries.size() + " marks (committed)");
    }

    private static String readLine(Scanner in, String prompt) {
        System.out.print(prompt);
        return in.nextLine().trim();
    }

    private static int readInt(Scanner in, String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(in, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number");
            }
        }
    }
}
