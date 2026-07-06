import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Student Management Mark System
 * ---------------------------------
 * A simple console-based application to manage students and their marks.
 * Features: Add, View All, Search, Update Marks, Delete, and Grade/Report generation.
 */
public class StudentManagementSystem {

    // ---------- Student model ----------
    static class Student {
        int rollNo;
        String name;
        int[] marks; // marks for subjects: {Math, Science, English, ComputerScience, Language}

        Student(int rollNo, String name, int[] marks) {
            this.rollNo = rollNo;
            this.name = name;
            this.marks = marks;
        }

        int getTotal() {
            int total = 0;
            for (int m : marks) total += m;
            return total;
        }

        double getPercentage() {
            return (getTotal() / (double) (marks.length * 100)) * 100;
        }

        String getGrade() {
            double pct = getPercentage();
            if (pct >= 90) return "A+";
            else if (pct >= 80) return "A";
            else if (pct >= 70) return "B";
            else if (pct >= 60) return "C";
            else if (pct >= 50) return "D";
            else if (pct >= 35) return "E";
            else return "F";
        }

        String getStatus() {
            for (int m : marks) {
                if (m < 35) return "FAIL";
            }
            return "PASS";
        }
    }

    static final String[] SUBJECTS = {"Maths", "Science", "English", "Computer Science", "Language"};
    static ArrayList<Student> students = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("   STUDENT MANAGEMENT MARK SYSTEM");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    viewAllStudents();
                    break;
                case 3:
                    searchStudent();
                    break;
                case 4:
                    updateMarks();
                    break;
                case 5:
                    deleteStudent();
                    break;
                case 6:
                    classReport();
                    break;
                case 7:
                    System.out.println("Exiting... Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.\n");
            }
        }
        sc.close();
    }

    static void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Add Student");
        System.out.println("2. View All Students");
        System.out.println("3. Search Student by Roll No");
        System.out.println("4. Update Student Marks");
        System.out.println("5. Delete Student");
        System.out.println("6. Class Report (Topper / Average / Pass %)");
        System.out.println("7. Exit");
        System.out.println("------------------------------------------");
    }

    // ---------- Core operations ----------

    static void addStudent() {
        System.out.println("\n--- Add New Student ---");
        int rollNo = readInt("Enter Roll No: ");

        if (findStudent(rollNo) != null) {
            System.out.println("A student with this Roll No already exists.\n");
            return;
        }

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        int[] marks = new int[SUBJECTS.length];
        for (int i = 0; i < SUBJECTS.length; i++) {
            marks[i] = readMark("Enter marks for " + SUBJECTS[i] + " (0-100): ");
        }

        students.add(new Student(rollNo, name, marks));
        System.out.println("Student added successfully!\n");
    }

    static void viewAllStudents() {
        System.out.println("\n--- All Students ---");
        if (students.isEmpty()) {
            System.out.println("No student records found.\n");
            return;
        }

        printTableHeader();
        for (Student s : students) {
            printStudentRow(s);
        }
        System.out.println();
    }

    static void searchStudent() {
        System.out.println("\n--- Search Student ---");
        int rollNo = readInt("Enter Roll No to search: ");
        Student s = findStudent(rollNo);

        if (s == null) {
            System.out.println("No student found with Roll No " + rollNo + "\n");
            return;
        }

        printTableHeader();
        printStudentRow(s);
        System.out.println();

        System.out.println("Subject-wise marks:");
        for (int i = 0; i < SUBJECTS.length; i++) {
            System.out.printf("  %-18s: %d%n", SUBJECTS[i], s.marks[i]);
        }
        System.out.println();
    }

    static void updateMarks() {
        System.out.println("\n--- Update Student Marks ---");
        int rollNo = readInt("Enter Roll No: ");
        Student s = findStudent(rollNo);

        if (s == null) {
            System.out.println("No student found with Roll No " + rollNo + "\n");
            return;
        }

        for (int i = 0; i < SUBJECTS.length; i++) {
            s.marks[i] = readMark("Enter new marks for " + SUBJECTS[i] + " (0-100): ");
        }
        System.out.println("Marks updated successfully!\n");
    }

    static void deleteStudent() {
        System.out.println("\n--- Delete Student ---");
        int rollNo = readInt("Enter Roll No to delete: ");
        Student s = findStudent(rollNo);

        if (s == null) {
            System.out.println("No student found with Roll No " + rollNo + "\n");
            return;
        }

        students.remove(s);
        System.out.println("Student record deleted.\n");
    }

    static void classReport() {
        System.out.println("\n--- Class Report ---");
        if (students.isEmpty()) {
            System.out.println("No student records found.\n");
            return;
        }

        Student topper = students.get(0);
        double totalPercentage = 0;
        int passCount = 0;

        for (Student s : students) {
            if (s.getTotal() > topper.getTotal()) topper = s;
            totalPercentage += s.getPercentage();
            if (s.getStatus().equals("PASS")) passCount++;
        }

        double classAverage = totalPercentage / students.size();
        double passPercentage = (passCount / (double) students.size()) * 100;

        System.out.printf("Class Average       : %.2f%%%n", classAverage);
        System.out.printf("Pass Percentage      : %.2f%% (%d/%d)%n", passPercentage, passCount, students.size());
        System.out.println("Topper                : " + topper.name + " (Roll No " + topper.rollNo
                + ", " + topper.getTotal() + " marks, Grade " + topper.getGrade() + ")");
        System.out.println();
    }

    // ---------- Helpers ----------

    static Student findStudent(int rollNo) {
        for (Student s : students) {
            if (s.rollNo == rollNo) return s;
        }
        return null;
    }

    static void printTableHeader() {
        System.out.printf("%-8s %-20s %-8s %-10s %-8s %-6s%n",
                "Roll", "Name", "Total", "Percent", "Grade", "Status");
        System.out.println("---------------------------------------------------------------");
    }

    static void printStudentRow(Student s) {
        System.out.printf("%-8d %-20s %-8d %-10.2f %-8s %-6s%n",
                s.rollNo, s.name, s.getTotal(), s.getPercentage(), s.getGrade(), s.getStatus());
    }

    static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(sc.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    static int readMark(String prompt) {
        while (true) {
            int mark = readInt(prompt);
            if (mark < 0 || mark > 100) {
                System.out.println("Marks must be between 0 and 100.");
            } else {
                return mark;
            }
        }
    }
}
