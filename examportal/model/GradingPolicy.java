package model;

/**
 * GradingPolicy Interface
 * OOP Concept: Interface, Polymorphism
 */
public interface GradingPolicy {
    double calculateSGPA(double totalMarks, int numberOfSubjects);
    String calculateGrade(double sgpa);
    String checkPassFail(String grade);
}
