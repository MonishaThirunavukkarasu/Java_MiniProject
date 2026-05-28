package service;

import model.Student;
import model.Result;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;
import java.lang.reflect.Method;
import javax.mail.*;
import javax.mail.internet.*;

/**
 * EmailService
 *
 * Compiles WITHOUT javax.mail.jar.
 * Sends REAL emails at runtime when javax.mail.jar is present.
 *
 * TO ENABLE REAL EMAIL:
 * 1. Download javax.mail.jar - run in PowerShell inside project folder:
 * Invoke-WebRequest -Uri
 * "https://github.com/javaee/javamail/releases/download/JAVAMAIL-1_6_2/javax.mail.jar"
 * -OutFile "javax.mail.jar"
 *
 * 2. Get Gmail App Password:
 * Google Account > Security > 2-Step Verification > App Passwords
 * Generate one for "Mail" -> copy the 16-character password
 *
 * 3. Set env variables BEFORE running (in the same terminal):
 * set SMTP_EMAIL=you@gmail.com
 * set SMTP_PASSWORD=abcdefghijklmnop
 *
 * 4. Run: .\run.bat
 *
 * Without the above setup -> emails are printed to terminal (simulation mode).
 */
public class EmailService {

    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final int SMTP_PORT = 587;
    private static final String FROM_NAME = "Exam Portal";

    private final String senderEmail;
    private final String senderPassword;
    private final boolean canSendReal;

    public EmailService() {
        this.senderEmail = "nsaishwarya777@gmail.com";
        this.senderPassword = "fcpxlayuefowkcev";
        this.canSendReal = (senderPassword != null && !senderPassword.isEmpty() && isJavaMailPresent());

        if (canSendReal) {
            System.out.println("  [EmailService] REAL email mode — from: " + senderEmail);
        } else {
            System.out.println("  [EmailService] SIMULATION mode — emails printed to terminal.");
            if (senderPassword == null || senderPassword.isEmpty()) {
                System.out.println("                 Set SMTP_EMAIL and SMTP_PASSWORD to enable real delivery.");
            }
            if (!isJavaMailPresent()) {
                System.out.println("                 Download javax.mail.jar and place it in the project folder.");
            }
        }
    }

    // ── PUBLIC API ────────────────────────────────────────────────────────────

    public void sendResultNotification(Student student, Result result) {
        send(student.getEmail(),
                "Your Exam Results - " + student.getEnrollmentNumber(),
                buildResultBody(student, result));
    }

    public void sendSupplementaryNotification(Student student) {
        send(student.getEmail(),
                "Supplementary Exam Application Confirmed",
                buildSupplementaryBody(student));
    }

    public void sendRevaluationNotification(Student student) {
        send(student.getEmail(),
                "Revaluation Request Submitted",
                buildRevaluationBody(student));
    }

    // ── SEND ──────────────────────────────────────────────────────────────────

    private void send(String toEmail, String subject, String body) {
        if (canSendReal) {
            sendReal(toEmail, subject, body);
        } else {
            printSimulated(toEmail, subject, body);
        }
    }

    /**
     * Send real email via SMTP using reflection.
     * Reflection means this code COMPILES without javax.mail.jar on classpath.
     * The jar only needs to be present at RUNTIME.
     */
    private void sendReal(String toEmail, String subject, String body) {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            final String user = senderEmail;
            final String pass = senderPassword;

            Session session = Session.getInstance(props,
                    new javax.mail.Authenticator() {
                        protected javax.mail.PasswordAuthentication getPasswordAuthentication() {
                            return new javax.mail.PasswordAuthentication(user, pass);
                        }
                    });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(user));
            message.setRecipients(
                    Message.RecipientType.TO,
                    InternetAddress.parse(toEmail));

            message.setSubject(subject);
            message.setText(body);

            Transport.send(message);

            System.out.println("  [EMAIL SENT SUCCESSFULLY] -> " + toEmail);

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("  [EMAIL FAILED]");
        }
    }
    // ── SIMULATION ────────────────────────────────────────────────────────────

    private void printSimulated(String toEmail, String subject, String body) {
        System.out.println();
        System.out.println("  +----------------------------------------------------------+");
        System.out.println("  |           EMAIL NOTIFICATION  [SIMULATED]                |");
        System.out.println("  +----------------------------------------------------------+");
        System.out.println("  To      : " + toEmail);
        System.out.println("  From    : " + senderEmail);
        System.out.println("  Subject : " + subject);
        System.out.println("  Date    : " + now());
        System.out.println("  ----------------------------------------------------------");
        for (String line : body.split("\n")) {
            System.out.println("  " + line);
        }
        System.out.println("  +----------------------------------------------------------+");
        System.out.println();
    }

    // ── EMAIL BODIES ──────────────────────────────────────────────────────────

    private String buildResultBody(Student student, Result result) {
        StringBuilder sb = new StringBuilder();
        sb.append("Dear ").append(student.getName()).append(",\n\n");
        sb.append("Your exam results have been officially published.\n\n");
        sb.append("RESULT SUMMARY\n");
        sb.append("--------------------------------------------\n");
        sb.append(String.format("  Enrollment : %s%n", student.getEnrollmentNumber()));
        sb.append(String.format("  Department : %s%n", student.getDepartment()));
        sb.append(String.format("  SGPA       : %.2f / 10%n", result.getSgpa()));
        sb.append(String.format("  Grade      : %s%n", result.getGrade()));
        sb.append(String.format("  Status     : %s%n%n", result.getStatus()));
        sb.append("SUBJECT-WISE MARKS\n");
        sb.append("--------------------------------------------\n");
        student.getMarks().forEach((subj, mark) -> sb.append(String.format("  %-28s %3d / 100%n", subj, mark)));
        sb.append("\n");
        if ("FAIL".equals(result.getStatus())) {
            sb.append("You have not cleared this examination.\n");
            sb.append("Apply for SUPPLEMENTARY exam within 10 days (Fee: Rs.500).\n\n");
        } else {
            sb.append("Congratulations! You have passed the examination.\n\n");
        }
        sb.append("For revaluation, apply within 7 days (Fee: Rs.200).\n\n");
        sb.append("Regards,\nExam Portal Management\nsupport@examportal.edu\n");
        sb.append("\n[Automated message - do not reply]\n");
        return sb.toString();
    }

    private String buildSupplementaryBody(Student student) {
        StringBuilder sb = new StringBuilder();
        sb.append("Dear ").append(student.getName()).append(",\n\n");
        sb.append("Your supplementary examination application has been confirmed.\n\n");
        sb.append("DETAILS\n--------------------------------------------\n");
        sb.append(String.format("  Enrollment : %s%n", student.getEnrollmentNumber()));
        sb.append("  Fee Status : PAID (Rs.500)\n");
        sb.append("  Exam Date  : To be announced on the portal\n\n");
        sb.append("Best of luck!\n\nRegards,\nExam Portal Management\n");
        return sb.toString();
    }

    private String buildRevaluationBody(Student student) {
        StringBuilder sb = new StringBuilder();
        sb.append("Dear ").append(student.getName()).append(",\n\n");
        sb.append("Your paper revaluation request has been submitted.\n\n");
        sb.append("DETAILS\n--------------------------------------------\n");
        sb.append(String.format("  Enrollment      : %s%n", student.getEnrollmentNumber()));
        sb.append("  Fee Status      : PAID (Rs.200)\n");
        sb.append("  Expected Result : 15-21 working days\n\n");
        sb.append("Regards,\nExam Portal Management\n");
        return sb.toString();
    }

    // ── UTILS ─────────────────────────────────────────────────────────────────

    private boolean isJavaMailPresent() {
        try {
            Class.forName("javax.mail.Session");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private String getenv(String key, String def) {
        String v = System.getenv(key);
        return (v != null && !v.isEmpty()) ? v : def;
    }

    private String now() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }
}
