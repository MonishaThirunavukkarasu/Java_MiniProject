package service;

import model.Student;
import model.Result;
import exception.InvalidMarksException;
import java.util.*;

/**
 * ResultService - Business logic for result generation, ranking, statistics
 */
public class ResultService {

    private List<Result> results;

    public ResultService() {
        results = new ArrayList<>();
    }

    /** Validate marks (0-100). Throws InvalidMarksException on bad input. */
    public void validateMarks(int marks) throws InvalidMarksException {
        if (marks < 0 || marks > 100) {
            throw new InvalidMarksException(
                "Invalid marks: " + marks + ". Marks must be between 0 and 100.");
        }
    }

    /** Generate result for a student, update student fields, store result. */
    public Result generateResult(Student student) throws InvalidMarksException {
        if (student.getMarks().isEmpty()) {
            throw new InvalidMarksException(
                "No marks entered for student: " + student.getName());
        }

        double totalMarks = 0;
        for (int mark : student.getMarks().values()) {
            validateMarks(mark);
            totalMarks += mark;
        }

        Result result = new Result(
            student.getId(),
            student.getEnrollmentNumber(),
            totalMarks,
            student.getMarks().size());

        student.setSgpa(result.getSgpa());
        student.setGrade(result.getGrade());
        student.setStatus(result.getStatus());

        results.add(result);
        return result;
    }

    public List<Result> getAllResults() {
        return new ArrayList<>(results);
    }

    /** Find result by enrollment number. */
    public Result getResultByEnrollment(String enrollmentNumber) {
        for (Result result : results) {
            if (result.getEnrollmentNumber().equals(enrollmentNumber)) {
                return result;
            }
        }
        return null;
    }

    /** Calculate class rank for each enrollment (highest SGPA = rank 1). */
    public Map<String, Integer> calculateRanks() {
        Map<String, Integer> ranks = new HashMap<>();
        List<Result> sorted = new ArrayList<>(results);
        sorted.sort((r1, r2) -> Double.compare(r2.getSgpa(), r1.getSgpa()));
        int rank = 1;
        for (Result r : sorted) {
            ranks.put(r.getEnrollmentNumber(), rank++);
        }
        return ranks;
    }

    /** Average SGPA of all generated results. */
    public double getClassAverageSGPA() {
        if (results.isEmpty()) return 0;
        double total = 0;
        for (Result r : results) total += r.getSgpa();
        return total / results.size();
    }

    /** Percentage of students who PASS. */
    public double getPassPercentage() {
        if (results.isEmpty()) return 0;
        int passCount = 0;
        for (Result r : results) {
            if ("PASS".equals(r.getStatus())) passCount++;
        }
        return (passCount * 100.0) / results.size();
    }
}
