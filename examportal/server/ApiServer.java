package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import model.Student;
import model.Teacher;
import model.Result;
import service.EmailService;
import service.LoginService;
import service.ResultService;
import service.PaymentService;
import exception.InvalidMarksException;
import util.FileManager;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * ApiServer - Built-in HTTP server using JDK's com.sun.net.httpserver (NO extra jars needed).
 * Runs on http://localhost:8080 and serves both the browser UI and the REST API.
 */
public class ApiServer {

    public static final int PORT = 8080;

    public Map<Integer, Student> students   = new HashMap<>();
    public Map<Integer, Teacher> teachers   = new HashMap<>();
    public LoginService   loginService      = new LoginService();
    public ResultService  resultService     = new ResultService();
    public EmailService   emailService      = new EmailService();
    public FileManager    fileManager       = new FileManager();

    public ApiServer() { loadData(); }

    public void start() throws Exception {
        HttpServer srv = HttpServer.create(new InetSocketAddress(PORT), 0);
        srv.createContext("/api/teacher/register",      h(this::teacherRegister));
        srv.createContext("/api/teacher/login",         h(this::teacherLogin));
        srv.createContext("/api/student/register",      h(this::studentRegister));
        srv.createContext("/api/student/login",         h(this::studentLogin));
        srv.createContext("/api/student/list",          h(this::studentList));
        srv.createContext("/api/marks/save",            h(this::saveMarks));
        srv.createContext("/api/results/publish",       h(this::publishResults));
        srv.createContext("/api/student/report",        h(this::studentReport));
        srv.createContext("/api/student/supplementary", h(this::applySupplementary));
        srv.createContext("/api/student/revaluation",   h(this::applyRevaluation));
        srv.createContext("/api/stats",                 h(this::getStats));
        srv.createContext("/api/password/reset",        h(this::resetPassword));
        srv.createContext("/",                          new StaticHandler());
        srv.setExecutor(Executors.newFixedThreadPool(4));
        srv.start();
    }

    // ── API METHODS ────────────────────────────────────────────────────────────

    String teacherRegister(Map<String,String> p) {
        try {
            int id = toInt(p, "id");
            if (teachers.containsKey(id)) return err("Teacher ID " + id + " already exists.");
            Teacher t = new Teacher(id, need(p,"name"), need(p,"email"),
                need(p,"subject"), need(p,"department"), p.getOrDefault("qualification","N/A"));
            teachers.put(id, t);
            loginService.registerTeacher(id, need(p,"password"));
            save();
            System.out.println("  [REG-TEACHER] " + t.getName() + " | ID:" + id);
            return ok("{\"message\":\"Teacher registered successfully.\"}");
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String teacherLogin(Map<String,String> p) {
        try {
            int id = toInt(p,"id");
            String pw = p.getOrDefault("password","");
            if (!teachers.containsKey(id))                return err("Teacher not found. Please register first.");
            if (!loginService.validateTeacherLogin(id,pw)) return err("Incorrect password.");
            Teacher t = teachers.get(id);
            System.out.println("  [LOGIN-TEACHER] " + t.getName());
            return ok("{\"id\":"+id+",\"name\":\""+j(t.getName())+"\",\"email\":\""+j(t.getEmail())
                +"\",\"subject\":\""+j(t.getSubject())+"\",\"department\":\""+j(t.getDepartment())+"\"}");
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String studentRegister(Map<String,String> p) {
        try {
            int id = toInt(p,"id");
            if (students.containsKey(id)) return err("Student ID " + id + " already exists.");
            Student s = new Student(id, need(p,"name"), need(p,"email"),
                need(p,"enrollment"), need(p,"department"));
            students.put(id, s);
            loginService.registerStudent(id, need(p,"password"));
            save();
            System.out.println("  [REG-STUDENT] " + s.getName() + " | ID:" + id + " | " + s.getEnrollmentNumber());
            return ok("{\"message\":\"Student registered successfully.\"}");
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String studentLogin(Map<String,String> p) {
        try {
            int id = toInt(p,"id");
            String pw = p.getOrDefault("password","");
            if (!students.containsKey(id))                return err("Student not found. Please register first.");
            if (!loginService.validateStudentLogin(id,pw)) return err("Incorrect password.");
            System.out.println("  [LOGIN-STUDENT] " + students.get(id).getName());
            return ok(studentJson(students.get(id)));
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String studentList(Map<String,String> p) {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Student s : students.values()) {
            if (!first) sb.append(",");
            sb.append(studentJson(s));
            first = false;
        }
        sb.append("]");
        return ok(sb.toString());
    }

    String saveMarks(Map<String,String> p) {
        try {
            int sid = toInt(p,"studentId");
            if (!students.containsKey(sid)) return err("Student ID " + sid + " not found.");
            Student s = students.get(sid);
            int added = 0;
            for (Map.Entry<String,String> en : p.entrySet()) {
                if (en.getKey().startsWith("mark_")) {
                    String subj = en.getKey().substring(5);
                    int mk = Integer.parseInt(en.getValue().trim());
                    resultService.validateMarks(mk);
                    s.addMarks(subj, mk);
                    added++;
                }
            }
            save();
            System.out.println("  [MARKS] " + s.getName() + " -> " + s.getMarks());
            return ok("{\"message\":\""+added+" subject(s) saved for "+j(s.getName())+".\"}");
        } catch (InvalidMarksException ex) {
            return err("Invalid marks: " + ex.getMessage());
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String publishResults(Map<String,String> p) {
        int count = 0;
        StringBuilder notifs = new StringBuilder("[");
        boolean first = true;
        for (Student s : students.values()) {
            if (!s.getMarks().isEmpty()) {
                try {
                    Result r = resultService.generateResult(s);
                    emailService.sendResultNotification(s, r);
                    if (!first) notifs.append(",");
                    notifs.append("{")
                          .append("\"name\":\"").append(j(s.getName())).append("\",")
                          .append("\"email\":\"").append(j(s.getEmail())).append("\",")
                          .append("\"sgpa\":").append(r.getSgpa()).append(",")
                          .append("\"grade\":\"").append(r.getGrade()).append("\",")
                          .append("\"status\":\"").append(r.getStatus()).append("\"")
                          .append("}");
                    first = false;
                    count++;
                    System.out.println("  [RESULT] " + s.getName()
                        + " | SGPA:" + String.format("%.2f", r.getSgpa())
                        + " | Grade:" + r.getGrade()
                        + " | " + r.getStatus()
                        + " | Email sent to: " + s.getEmail());
                } catch (InvalidMarksException ex) {
                    System.out.println("  [RESULT-ERR] " + s.getName() + ": " + ex.getMessage());
                }
            }
        }
        notifs.append("]");
        save();
        System.out.println("  [PUBLISH] Complete: " + count + " result(s) published.");
        return ok("{\"count\":" + count + ",\"notifications\":" + notifs.toString() + "}");
    }

    String studentReport(Map<String,String> p) {
        try {
            int id = toInt(p,"id");
            if (!students.containsKey(id)) return err("Student not found.");
            return ok(studentJson(students.get(id)));
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String applySupplementary(Map<String,String> p) {
        try {
            int id = toInt(p,"id");
            if (!students.containsKey(id)) return err("Student not found.");
            Student s = students.get(id);
            if (!"FAIL".equals(s.getStatus())) return err("Only FAIL students can apply for supplementary.");
            if (s.isSupplementaryApplied())     return err("Already applied for supplementary exam.");
            s.setSupplementaryApplied(true);
            emailService.sendSupplementaryNotification(s);
            save();
            System.out.println("  [SUPPLEMENTARY] " + s.getName() + " | Email: " + s.getEmail());
            return ok("{\"message\":\"Application submitted. Confirmation email sent to " + j(s.getEmail()) + "\"}");
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String applyRevaluation(Map<String,String> p) {
        try {
            int id = toInt(p,"id");
            if (!students.containsKey(id)) return err("Student not found.");
            Student s = students.get(id);
            if ("PENDING".equals(s.getStatus())) return err("Results have not been published yet.");
            if (s.isRevaluationApplied())         return err("Already submitted revaluation request.");
            s.setRevaluationApplied(true);
            emailService.sendRevaluationNotification(s);
            save();
            System.out.println("  [REVALUATION] " + s.getName() + " | Email: " + s.getEmail());
            return ok("{\"message\":\"Request submitted. Confirmation email sent to " + j(s.getEmail()) + "\"}");
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    String getStats(Map<String,String> p) {
        List<Student> all = new ArrayList<>(students.values());
        long pub  = all.stream().filter(s -> !"PENDING".equals(s.getStatus())).count();
        long pass = all.stream().filter(s -> "PASS".equals(s.getStatus())).count();
        double avg = all.stream()
            .filter(s -> !"PENDING".equals(s.getStatus()))
            .mapToDouble(Student::getSgpa).average().orElse(0.0);
        return ok("{\"total\":" + all.size()
            + ",\"published\":" + pub
            + ",\"passed\":" + pass
            + ",\"avgSgpa\":\"" + String.format("%.2f", avg) + "\"}");
    }

    String resetPassword(Map<String,String> p) {
        try {
            String role = p.getOrDefault("role","student");
            int id = toInt(p,"id");
            if ("teacher".equals(role)) {
                if (!teachers.containsKey(id)) return err("Teacher not found.");
                loginService.registerTeacher(id, "reset123");
                System.out.println("  [RESET-PWD] Teacher ID:" + id);
            } else {
                if (!students.containsKey(id)) return err("Student not found.");
                loginService.registerStudent(id, "reset123");
                System.out.println("  [RESET-PWD] Student ID:" + id);
            }
            return ok("{\"message\":\"Password reset to reset123. Please change after login.\"}");
        } catch (Exception ex) { return err(ex.getMessage()); }
    }

    // ── HELPERS ───────────────────────────────────────────────────────────────

    private String studentJson(Student s) {
        StringBuilder marks = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String,Integer> en : s.getMarks().entrySet()) {
            if (!first) marks.append(",");
            marks.append("\"").append(j(en.getKey())).append("\":").append(en.getValue());
            first = false;
        }
        marks.append("}");
        return "{"
            + "\"id\":"          + s.getId()                       + ","
            + "\"name\":\""      + j(s.getName())                  + "\","
            + "\"email\":\""     + j(s.getEmail())                 + "\","
            + "\"enrollment\":\"" + j(s.getEnrollmentNumber())     + "\","
            + "\"department\":\"" + j(s.getDepartment())           + "\","
            + "\"status\":\""    + s.getStatus()                   + "\","
            + "\"sgpa\":"        + s.getSgpa()                     + ","
            + "\"grade\":\""     + j(s.getGrade())                 + "\","
            + "\"marks\":"       + marks.toString()                + ","
            + "\"suppApplied\":" + s.isSupplementaryApplied()      + ","
            + "\"revalApplied\":" + s.isRevaluationApplied()       + "}";
    }

    private String ok(String json)  { return "200|" + json; }
    private String err(String msg)  { return "400|{\"error\":\"" + j(msg) + "\"}"; }
    private String j(String s)      { return s == null ? "" : s.replace("\\","\\\\").replace("\"","\\\""); }
    private int    toInt(Map<String,String> p, String k) throws Exception {
        String v = p.get(k);
        if (v == null || v.trim().isEmpty()) throw new Exception("Field '" + k + "' is required.");
        return Integer.parseInt(v.trim());
    }
    private String need(Map<String,String> p, String k) throws Exception {
        String v = p.get(k);
        if (v == null || v.trim().isEmpty()) throw new Exception("Field '" + k + "' is required.");
        return v.trim();
    }
    public void save() { fileManager.saveStudents(students); fileManager.saveTeachers(teachers); }
    public void loadData() {
        Map<Integer,Student> ls = fileManager.loadStudents();
        Map<Integer,Teacher> lt = fileManager.loadTeachers();
        if (ls != null) students = ls;
        if (lt != null) teachers = lt;
    }

    // ── HTTP HANDLER FACTORY ──────────────────────────────────────────────────

    @FunctionalInterface interface Fn { String call(Map<String,String> p); }

    private HttpHandler h(Fn fn) {
        return exchange -> {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");
            exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            Map<String,String> params = new HashMap<>();
            String query = exchange.getRequestURI().getRawQuery();
            if (query != null) parseParams(query, params);

            if ("POST".equals(exchange.getRequestMethod())) {
                byte[] bodyBytes = exchange.getRequestBody().readAllBytes();
                if (bodyBytes.length > 0) {
                    parseParams(new String(bodyBytes, StandardCharsets.UTF_8), params);
                }
            }

            String result   = fn.call(params);
            int    status   = result.startsWith("400") ? 400 : 200;
            byte[] response = result.substring(4).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, response.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(response); }
        };
    }

    private void parseParams(String raw, Map<String,String> out) {
        for (String pair : raw.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2) {
                try {
                    String k = java.net.URLDecoder.decode(kv[0], "UTF-8");
                    String v = java.net.URLDecoder.decode(kv[1], "UTF-8");
                    out.put(k, v);
                } catch (Exception ignored) {}
            }
        }
    }

    // ── STATIC FILE SERVER ────────────────────────────────────────────────────

    static class StaticHandler implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            ex.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            String path = ex.getRequestURI().getPath();
            if ("/".equals(path) || path.isEmpty()) path = "/index.html";

            File f = new File("web" + path);
            if (!f.exists() || f.isDirectory()) f = new File("web/index.html");

            String ct = "text/html; charset=utf-8";
            if (path.endsWith(".css")) ct = "text/css";
            if (path.endsWith(".js"))  ct = "application/javascript";
            if (path.endsWith(".png")) ct = "image/png";
            if (path.endsWith(".ico")) ct = "image/x-icon";

            ex.getResponseHeaders().add("Content-Type", ct);
            byte[] data = java.nio.file.Files.readAllBytes(f.toPath());
            ex.sendResponseHeaders(200, data.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(data); }
        }
    }
}
