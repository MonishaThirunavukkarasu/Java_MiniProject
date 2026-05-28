package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Result class - Implements GradingPolicy interface
 * OOP Concepts: Interface Implementation, Encapsulation
 */
public class Result implements GradingPolicy, Serializable {
    private static final long serialVersionUID = 1L;

    private int studentId;
    private String enrollmentNumber;
    private double totalMarks;
    private int numberOfSubjects;
    private double sgpa;
    private String grade;
    private String status;
    private LocalDateTime resultDate;

    public Result(int studentId, String enrollmentNumber,
                  double totalMarks, int numberOfSubjects) {
        this.studentId = studentId;
        this.enrollmentNumber = enrollmentNumber;
        this.totalMarks = totalMarks;
        this.numberOfSubjects = numberOfSubjects;
        this.resultDate = LocalDateTime.now();
        calculateResults();
    }

    private void calculateResults() {
        this.sgpa   = calculateSGPA(totalMarks, numberOfSubjects);
        this.grade  = calculateGrade(sgpa);
        this.status = checkPassFail(grade);
    }

    @Override
    public double calculateSGPA(double totalMarks, int numberOfSubjects) {
        return numberOfSubjects > 0 ? totalMarks / numberOfSubjects : 0;
    }

    @Override
    public String calculateGrade(double sgpa) {
        if      (sgpa >= 90) return "A";
        else if (sgpa >= 75) return "B";
        else if (sgpa >= 60) return "C";
        else if (sgpa >= 50) return "D";
        else                 return "F";
    }

    @Override
    public String checkPassFail(String grade) {
        return grade.equals("F") ? "FAIL" : "PASS";
    }

    public int    getStudentId()        { return studentId; }
    public String getEnrollmentNumber() { return enrollmentNumber; }
    public double getTotalMarks()       { return totalMarks; }
    public int    getNumberOfSubjects() { return numberOfSubjects; }
    public double getSgpa()             { return sgpa; }
    public String getGrade()            { return grade; }
    public String getStatus()           { return status; }
    public LocalDateTime getResultDate(){ return resultDate; }

    public void displayResult() {
        System.out.println("\n========== RESULT DETAILS ==========");
        System.out.println("Enrollment        : " + enrollmentNumber);
        System.out.println("Total Marks       : " + totalMarks);
        System.out.println("Number of Subjects: " + numberOfSubjects);
        System.out.println("SGPA              : " + String.format("%.2f", sgpa));
        System.out.println("Grade             : " + grade);
        System.out.println("Status            : " + status);
        System.out.println("Result Date       : " +
            resultDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        System.out.println("=====================================\n");
    }
}
