package util;

import model.Student;
import model.Teacher;
import java.io.*;
import java.util.*;

/**
 * FileManager - Handles persistent storage using serialization.
 * Saves/loads students and teachers to/from binary .dat files.
 */
public class FileManager {

    private static final String STUDENTS_FILE = "data/students.dat";
    private static final String TEACHERS_FILE = "data/teachers.dat";
    private static final String RESULTS_FILE  = "data/results.dat";

    public FileManager() {
        File dataDir = new File("data");
        if (!dataDir.exists()) dataDir.mkdir();
    }

    /** Serialize and save students map to file. */
    public void saveStudents(Map<Integer, Student> students) {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(STUDENTS_FILE))) {
            oos.writeObject(students);
            System.out.println("Students data saved.");
        } catch (IOException e) {
            System.out.println("Error saving students: " + e.getMessage());
        }
    }

    /** Load students map from file. Returns empty map if file missing. */
    @SuppressWarnings("unchecked")
    public Map<Integer, Student> loadStudents() {
        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(STUDENTS_FILE))) {
            return (Map<Integer, Student>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new HashMap<>();
        }
    }

    /** Serialize and save teachers map to file. */
    public void saveTeachers(Map<Integer, Teacher> teachers) {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(TEACHERS_FILE))) {
            oos.writeObject(teachers);
            System.out.println("Teachers data saved.");
        } catch (IOException e) {
            System.out.println("Error saving teachers: " + e.getMessage());
        }
    }

    /** Load teachers map from file. Returns empty map if file missing. */
    @SuppressWarnings("unchecked")
    public Map<Integer, Teacher> loadTeachers() {
        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(TEACHERS_FILE))) {
            return (Map<Integer, Teacher>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new HashMap<>();
        }
    }

    /** Serialize and save results list to file. */
    @SuppressWarnings("rawtypes")
    public void saveResults(List results) {
        try (ObjectOutputStream oos =
                new ObjectOutputStream(new FileOutputStream(RESULTS_FILE))) {
            oos.writeObject(results);
            System.out.println("Results saved.");
        } catch (IOException e) {
            System.out.println("Error saving results: " + e.getMessage());
        }
    }

    /** Load results list from file. Returns empty list if file missing. */
    @SuppressWarnings({"unchecked","rawtypes"})
    public List loadResults() {
        try (ObjectInputStream ois =
                new ObjectInputStream(new FileInputStream(RESULTS_FILE))) {
            return (List) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }

    /** Create a timestamped backup of students data. */
    public void backupData() {
        File source = new File(STUDENTS_FILE);
        File backup = new File("data/backup_" + System.currentTimeMillis() + ".dat");
        if (!source.exists()) { System.out.println("No data to backup."); return; }
        try (FileInputStream fis = new FileInputStream(source);
             FileOutputStream fos = new FileOutputStream(backup)) {
            byte[] buf = new byte[1024];
            int len;
            while ((len = fis.read(buf)) > 0) fos.write(buf, 0, len);
            System.out.println("Backup created: " + backup.getName());
        } catch (IOException e) {
            System.out.println("Backup failed: " + e.getMessage());
        }
    }
}
