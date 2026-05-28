package service;

import java.util.HashMap;
import java.util.Map;

/**
 * LoginService - Handles authentication for students and teachers.
 * Users must register before they can log in.
 */
public class LoginService {

    private Map<Integer, String> studentCredentials;
    private Map<Integer, String> teacherCredentials;

    public LoginService() {
        studentCredentials = new HashMap<>();
        teacherCredentials = new HashMap<>();
    }

    /** Validate student login. Returns true if credentials match. */
    public boolean validateStudentLogin(int id, String password) {
        return studentCredentials.containsKey(id) &&
               studentCredentials.get(id).equals(password);
    }

    /** Validate teacher login. Returns true if credentials match. */
    public boolean validateTeacherLogin(int id, String password) {
        return teacherCredentials.containsKey(id) &&
               teacherCredentials.get(id).equals(password);
    }

    /** Register a new student. Returns false if ID already exists. */
    public boolean registerStudent(int id, String password) {
        if (studentCredentials.containsKey(id)) return false;
        studentCredentials.put(id, password);
        return true;
    }

    /** Register a new teacher. Returns false if ID already exists. */
    public boolean registerTeacher(int id, String password) {
        if (teacherCredentials.containsKey(id)) return false;
        teacherCredentials.put(id, password);
        return true;
    }

    /** Change password for student or teacher. */
    public boolean changePassword(int id, String oldPassword,
                                  String newPassword, boolean isTeacher) {
        Map<Integer, String> creds = isTeacher ? teacherCredentials : studentCredentials;
        if (creds.containsKey(id) && creds.get(id).equals(oldPassword)) {
            creds.put(id, newPassword);
            return true;
        }
        return false;
    }
}
