package main;

import server.ApiServer;
import model.Student;
import model.Teacher;
import model.Result;
import service.LoginService;
import service.ResultService;
import service.EmailService;
import service.PaymentService;
import exception.InvalidMarksException;

import java.util.*;

/**
 * MainApp - Starts HTTP server (for browser) AND runs full console menu in terminal.
 *
 * HOW IT WORKS:
 *   1. Run: .\run.bat  (Windows)  or  ./run.sh  (Linux/Mac)
 *   2. Browser:  open http://localhost:8080
 *   3. Terminal: use the console menu below
 *   Both share the same data and email service.
 */
public class MainApp {

    private ApiServer   apiServer;
    private Scanner     sc = new Scanner(System.in);

    // Delegates to ApiServer's shared data
    private Map<Integer, Student> students() { return apiServer.students; }
    private Map<Integer, Teacher> teachers() { return apiServer.teachers; }
    private LoginService   login()    { return apiServer.loginService; }
    private ResultService  results()  { return apiServer.resultService; }
    private EmailService   email()    { return apiServer.emailService; }

    private int    currentId   = -1;
    private String currentRole = null; // "STUDENT" or "TEACHER"

    public static void main(String[] args) throws Exception {
        new MainApp().run();
    }

    private void run() throws Exception {
        banner();

        // Start HTTP server on background thread
        apiServer = new ApiServer();
        Thread serverThread = new Thread(() -> {
            try { apiServer.start(); }
            catch (Exception e) { System.out.println("  [ERROR] Server failed: " + e.getMessage()); }
        });
        serverThread.setDaemon(true);
        serverThread.start();

        // Give server a moment to start
        Thread.sleep(300);
        System.out.println("  Browser UI : http://localhost:" + ApiServer.PORT);
        System.out.println("  Terminal   : use the menu below");
        System.out.println("  Both share the same data.\n");

        // Run console menu on main thread
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": studentRegister();   break;
                case "2": studentLogin();      break;
                case "3": teacherRegister();   break;
                case "4": teacherLogin();      break;
                case "5": viewFees();          break;
                case "6": running = false; exitApp(); break;
                default:  System.out.println("  Invalid choice. Try again.");
            }
        }
    }

    // ── MAIN MENU ─────────────────────────────────────────────────────────────

    private void printMainMenu() {
        System.out.println("╔═══════════════════════════════╗");
        System.out.println("║         MAIN MENU             ║");
        System.out.println("╠═══════════════════════════════╣");
        System.out.println("║  1. Student Register          ║");
        System.out.println("║  2. Student Login             ║");
        System.out.println("║  3. Teacher Register          ║");
        System.out.println("║  4. Teacher Login             ║");
        System.out.println("║  5. View Fee Structure        ║");
        System.out.println("║  6. Exit                      ║");
        System.out.println("╚═══════════════════════════════╝");
        System.out.print("  Enter choice: ");
    }

    // ── REGISTRATION ──────────────────────────────────────────────────────────

    private void studentRegister() {
        System.out.println("\n--- STUDENT REGISTRATION ---");
        try {
            System.out.print("  Student ID (number) : "); int id = Integer.parseInt(sc.nextLine().trim());
            if (students().containsKey(id)) { System.out.println("  ERROR: Student ID already exists."); return; }
            System.out.print("  Full Name           : "); String name   = sc.nextLine().trim();
            System.out.print("  Email Address       : "); String email  = sc.nextLine().trim();
            System.out.print("  Enrollment Number   : "); String enroll = sc.nextLine().trim();
            System.out.print("  Department          : "); String dept   = sc.nextLine().trim();
            System.out.print("  Password            : "); String pw     = sc.nextLine().trim();
            Student s = new Student(id, name, email, enroll, dept);
            students().put(id, s);
            login().registerStudent(id, pw);
            apiServer.save();
            System.out.println("  SUCCESS: Student registered. You can now log in.");
        } catch (NumberFormatException e) {
            System.out.println("  ERROR: Invalid ID. Must be a number.");
        }
    }

    private void teacherRegister() {
        System.out.println("\n--- TEACHER REGISTRATION ---");
        try {
            System.out.print("  Teacher ID (number) : "); int id = Integer.parseInt(sc.nextLine().trim());
            if (teachers().containsKey(id)) { System.out.println("  ERROR: Teacher ID already exists."); return; }
            System.out.print("  Full Name           : "); String name  = sc.nextLine().trim();
            System.out.print("  Email Address       : "); String email = sc.nextLine().trim();
            System.out.print("  Subject             : "); String subj  = sc.nextLine().trim();
            System.out.print("  Department          : "); String dept  = sc.nextLine().trim();
            System.out.print("  Qualification       : "); String qual  = sc.nextLine().trim();
            System.out.print("  Password            : "); String pw    = sc.nextLine().trim();
            Teacher t = new Teacher(id, name, email, subj, dept, qual);
            teachers().put(id, t);
            login().registerTeacher(id, pw);
            apiServer.save();
            System.out.println("  SUCCESS: Teacher registered. You can now log in.");
        } catch (NumberFormatException e) {
            System.out.println("  ERROR: Invalid ID. Must be a number.");
        }
    }

    // ── LOGIN ─────────────────────────────────────────────────────────────────

    private void studentLogin() {
        System.out.println("\n--- STUDENT LOGIN ---");
        try {
            System.out.print("  Student ID : "); int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Password   : "); String pw = sc.nextLine().trim();
            if (!students().containsKey(id))             { System.out.println("  ERROR: Student not found. Please register first."); return; }
            if (!login().validateStudentLogin(id, pw))   { System.out.println("  ERROR: Incorrect password."); return; }
            currentId   = id;
            currentRole = "STUDENT";
            System.out.println("  Welcome, " + students().get(id).getName() + "!");
            studentMenu();
        } catch (NumberFormatException e) {
            System.out.println("  ERROR: Invalid ID.");
        }
    }

    private void teacherLogin() {
        System.out.println("\n--- TEACHER LOGIN ---");
        try {
            System.out.print("  Teacher ID : "); int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("  Password   : "); String pw = sc.nextLine().trim();
            if (!teachers().containsKey(id))             { System.out.println("  ERROR: Teacher not found. Please register first."); return; }
            if (!login().validateTeacherLogin(id, pw))   { System.out.println("  ERROR: Incorrect password."); return; }
            currentId   = id;
            currentRole = "TEACHER";
            System.out.println("  Welcome, " + teachers().get(id).getName() + "!");
            teacherMenu();
        } catch (NumberFormatException e) {
            System.out.println("  ERROR: Invalid ID.");
        }
    }

    // ── STUDENT MENU ──────────────────────────────────────────────────────────

    private void studentMenu() {
        boolean active = true;
        while (active) {
            Student s = students().get(currentId);
            System.out.println("\n╔═══════════════════════════════╗");
            System.out.println("║       STUDENT MENU            ║");
            System.out.println("╠═══════════════════════════════╣");
            System.out.println("║  1. View Report Card          ║");
            System.out.println("║  2. Apply Supplementary Exam  ║");
            System.out.println("║  3. Apply Revaluation         ║");
            System.out.println("║  4. Logout                    ║");
            System.out.println("╚═══════════════════════════════╝");
            System.out.print("  Choice: ");
            switch (sc.nextLine().trim()) {
                case "1": s.displayReportCard(); break;
                case "2": applySupplementary(s); break;
                case "3": applyRevaluation(s);   break;
                case "4":
                    active = false;
                    currentId = -1; currentRole = null;
                    System.out.println("  Logged out successfully.");
                    break;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    private void applySupplementary(Student s) {
        if (!"FAIL".equals(s.getStatus())) { System.out.println("  Only FAIL students can apply."); return; }
        if (s.isSupplementaryApplied())     { System.out.println("  Already applied."); return; }
        System.out.println("  Fee: Rs.500");
        System.out.print("  Confirm payment? (yes/no): ");
        if ("yes".equalsIgnoreCase(sc.nextLine().trim())) {
            s.setSupplementaryApplied(true);
            email().sendSupplementaryNotification(s);
            apiServer.save();
            System.out.println("  Applied successfully. Email notification sent to " + s.getEmail());
        } else {
            System.out.println("  Cancelled.");
        }
    }

    private void applyRevaluation(Student s) {
        if ("PENDING".equals(s.getStatus())) { System.out.println("  Results not published yet."); return; }
        if (s.isRevaluationApplied())         { System.out.println("  Already applied."); return; }
        System.out.println("  Fee: Rs.200");
        System.out.print("  Confirm payment? (yes/no): ");
        if ("yes".equalsIgnoreCase(sc.nextLine().trim())) {
            s.setRevaluationApplied(true);
            email().sendRevaluationNotification(s);
            apiServer.save();
            System.out.println("  Applied successfully. Email notification sent to " + s.getEmail());
        } else {
            System.out.println("  Cancelled.");
        }
    }

    // ── TEACHER MENU ──────────────────────────────────────────────────────────

    private void teacherMenu() {
        boolean active = true;
        while (active) {
            System.out.println("\n╔═══════════════════════════════╗");
            System.out.println("║       TEACHER MENU            ║");
            System.out.println("╠═══════════════════════════════╣");
            System.out.println("║  1. Enter Student Marks       ║");
            System.out.println("║  2. Publish Results (+ Email) ║");
            System.out.println("║  3. View All Students         ║");
            System.out.println("║  4. View Class Statistics     ║");
            System.out.println("║  5. Logout                    ║");
            System.out.println("╚═══════════════════════════════╝");
            System.out.print("  Choice: ");
            switch (sc.nextLine().trim()) {
                case "1": enterMarks();     break;
                case "2": publishResults(); break;
                case "3": viewStudents();   break;
                case "4": viewStats();      break;
                case "5":
                    active = false;
                    currentId = -1; currentRole = null;
                    System.out.println("  Logged out successfully.");
                    break;
                default: System.out.println("  Invalid choice.");
            }
        }
    }

    private void enterMarks() {
        if (students().isEmpty()) { System.out.println("  No students registered yet."); return; }
        System.out.print("  Student ID : ");
        try {
            int id = Integer.parseInt(sc.nextLine().trim());
            if (!students().containsKey(id)) { System.out.println("  Student not found."); return; }
            Student s = students().get(id);
            System.out.print("  Subject    : "); String subj = sc.nextLine().trim();
            System.out.print("  Marks      : "); int marks = Integer.parseInt(sc.nextLine().trim());
            results().validateMarks(marks);
            s.addMarks(subj, marks);
            apiServer.save();
            System.out.println("  Marks saved: " + subj + " = " + marks + " for " + s.getName());
        } catch (InvalidMarksException e) {
            System.out.println("  ERROR: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("  ERROR: Invalid input.");
        }
    }

    private void publishResults() {
        if (students().isEmpty()) { System.out.println("  No students registered."); return; }
        System.out.println("\n  Generating results and sending email notifications...\n");
        int count = 0;
        for (Student s : students().values()) {
            if (!s.getMarks().isEmpty()) {
                try {
                    Result r = results().generateResult(s);
                    email().sendResultNotification(s, r);
                    count++;
                } catch (InvalidMarksException e) {
                    System.out.println("  ERROR for " + s.getName() + ": " + e.getMessage());
                }
            }
        }
        apiServer.save();
        System.out.println("\n  Results published for " + count + " student(s).");
        System.out.println("  Email notifications sent. Check above for details.");
    }

    private void viewStudents() {
        if (students().isEmpty()) { System.out.println("  No students registered."); return; }
        System.out.println("\n  ┌──────────────────────────────────────────────────────────────────────────────┐");
        System.out.printf("  │ %-4s │ %-18s │ %-13s │ %-18s │ %-5s │ %-5s │ %-7s │%n",
            "ID","Name","Enrollment","Department","SGPA","Grade","Status");
        System.out.println("  ├──────────────────────────────────────────────────────────────────────────────┤");
        for (Student s : students().values()) {
            System.out.printf("  │ %-4d │ %-18s │ %-13s │ %-18s │ %-5.2f │ %-5s │ %-7s │%n",
                s.getId(), s.getName(), s.getEnrollmentNumber(),
                s.getDepartment(), s.getSgpa(), s.getGrade(), s.getStatus());
        }
        System.out.println("  └──────────────────────────────────────────────────────────────────────────────┘");
    }

    private void viewStats() {
        System.out.println("\n  ===== CLASS STATISTICS =====");
        System.out.println("  Total Students   : " + students().size());
        System.out.printf ("  Average SGPA     : %.2f%n", results().getClassAverageSGPA());
        System.out.printf ("  Pass Percentage  : %.1f%%%n", results().getPassPercentage());
        Map<String,Integer> ranks = results().calculateRanks();
        if (!ranks.isEmpty()) {
            System.out.println("  Rankings (by SGPA):");
            ranks.entrySet().stream().sorted(Map.Entry.comparingByValue())
                .forEach(e -> System.out.println("    Rank " + e.getValue() + " : " + e.getKey()));
        }
        System.out.println("  ============================");
    }

    private void viewFees() {
        System.out.println("\n  ===== FEE STRUCTURE =====");
        System.out.println("  Supplementary Exam  : Rs.500");
        System.out.println("  Paper Revaluation   : Rs.200");
        System.out.println("  Note: All fees are non-refundable.");
        System.out.println("  =========================");
    }

    private void exitApp() {
        apiServer.save();
        System.out.println("\n  All data saved. Goodbye!");
    }

    private void banner() {
        System.out.println("\n╔═════════════════════════════════════════════╗");
        System.out.println("║    STUDENT RESULT MANAGEMENT SYSTEM         ║");
        System.out.println("║    Java OOP Mini Project                    ║");
        System.out.println("╠═════════════════════════════════════════════╣");
        System.out.println("║  Starting HTTP server...                    ║");
        System.out.println("╚═════════════════════════════════════════════╝");
    }
}
