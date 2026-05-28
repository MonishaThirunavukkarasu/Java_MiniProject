package model;

import java.util.HashMap;
import java.util.Map;
import java.io.Serializable;

/**
 * Student class - extends Person
 * OOP Concepts: Inheritance, Encapsulation, Polymorphism
 */
public class Student extends Person implements Serializable {
    private static final long serialVersionUID = 1L;

    private String enrollmentNumber;
    private String department;
    private Map<String, Integer> marks;

    private double sgpa;
    private String grade;
    private String status;

    private boolean supplementaryApplied;
    private boolean revaluationApplied;

    public Student(int id, String name, String email,
                   String enrollmentNumber, String department) {
        super(id, name, email);
        this.enrollmentNumber = enrollmentNumber;
        this.department = department;
        this.marks = new HashMap<>();
        this.sgpa = 0.0;
        this.grade = "N/A";
        this.status = "PENDING";
        this.supplementaryApplied = false;
        this.revaluationApplied = false;
    }

    public String getEnrollmentNumber()                        { return enrollmentNumber; }
    public void setEnrollmentNumber(String enrollmentNumber)   { this.enrollmentNumber = enrollmentNumber; }
    public String getDepartment()                              { return department; }
    public void setDepartment(String department)               { this.department = department; }
    public Map<String, Integer> getMarks()                     { return marks; }
    public void addMarks(String subject, int mark)             { marks.put(subject, mark); }
    public double getSgpa()                                    { return sgpa; }
    public void setSgpa(double sgpa)                           { this.sgpa = sgpa; }
    public String getGrade()                                   { return grade; }
    public void setGrade(String grade)                         { this.grade = grade; }
    public String getStatus()                                  { return status; }
    public void setStatus(String status)                       { this.status = status; }
    public boolean isSupplementaryApplied()                    { return supplementaryApplied; }
    public void setSupplementaryApplied(boolean val)           { this.supplementaryApplied = val; }
    public boolean isRevaluationApplied()                      { return revaluationApplied; }
    public void setRevaluationApplied(boolean val)             { this.revaluationApplied = val; }

    @Override
    public void display() {
        System.out.println("\nStudent Details");
        System.out.println("ID: " + id);
        System.out.println("Name: " + name);
        System.out.println("Email: " + email);
        System.out.println("Enrollment: " + enrollmentNumber);
        System.out.println("Department: " + department);
    }

    public void displayReportCard() {
        System.out.println("\n========== REPORT CARD ==========");
        System.out.println("Student Name : " + name);
        System.out.println("Enrollment   : " + enrollmentNumber);
        System.out.println("Department   : " + department);
        System.out.println("\nSubject-wise Marks:");
        for (Map.Entry<String, Integer> entry : marks.entrySet()) {
            System.out.println("  " + entry.getKey() + " : " + entry.getValue() + "/100");
        }
        System.out.println("\nSGPA   : " + String.format("%.2f", sgpa));
        System.out.println("Grade  : " + grade);
        System.out.println("Status : " + status);
        System.out.println("==================================\n");
    }
}
