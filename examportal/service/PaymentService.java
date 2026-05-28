package service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * PaymentService - Handles supplementary and revaluation fee payments.
 */
public class PaymentService {

    private static final int SUPPLEMENTARY_FEE = 500;
    private static final int REVALUATION_FEE   = 200;

    private List<Map<String, Object>> paymentHistory;

    public PaymentService() {
        paymentHistory = new ArrayList<>();
    }

    /** Process supplementary exam payment for a student. */
    public boolean processSupplementaryPayment(int studentId, String enrollmentNumber) {
        System.out.println("\n========================================");
        System.out.println("         PAYMENT PROCESSING");
        System.out.println("========================================");
        System.out.println("Payment Type : SUPPLEMENTARY EXAMINATION");
        System.out.println("Enrollment   : " + enrollmentNumber);
        System.out.println("Amount       : Rs." + SUPPLEMENTARY_FEE);
        System.out.println("\nProcessing...");
        try {
            Thread.sleep(1500);
            recordPayment(studentId, enrollmentNumber, "SUPPLEMENTARY", SUPPLEMENTARY_FEE);
            System.out.println("Payment Successful");
            System.out.println("Transaction ID : TXN" + System.currentTimeMillis());
            System.out.println("Date           : " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("========================================\n");
            return true;
        } catch (InterruptedException e) {
            System.out.println("Payment Failed. Try again.");
            System.out.println("========================================\n");
            return false;
        }
    }

    /** Process revaluation fee payment for a student. */
    public boolean processRevaluationPayment(int studentId, String enrollmentNumber) {
        System.out.println("\n========================================");
        System.out.println("         PAYMENT PROCESSING");
        System.out.println("========================================");
        System.out.println("Payment Type : PAPER REVALUATION");
        System.out.println("Enrollment   : " + enrollmentNumber);
        System.out.println("Amount       : Rs." + REVALUATION_FEE);
        System.out.println("\nProcessing...");
        try {
            Thread.sleep(1500);
            recordPayment(studentId, enrollmentNumber, "REVALUATION", REVALUATION_FEE);
            System.out.println("Payment Successful");
            System.out.println("Transaction ID : TXN" + System.currentTimeMillis());
            System.out.println("Date           : " +
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println("========================================\n");
            return true;
        } catch (InterruptedException e) {
            System.out.println("Payment Failed. Try again.");
            System.out.println("========================================\n");
            return false;
        }
    }

    private void recordPayment(int studentId, String enrollment,
                                String type, int amount) {
        Map<String, Object> payment = new HashMap<>();
        payment.put("studentId",  studentId);
        payment.put("enrollment", enrollment);
        payment.put("type",       type);
        payment.put("amount",     amount);
        payment.put("timestamp",  LocalDateTime.now());
        payment.put("status",     "SUCCESS");
        paymentHistory.add(payment);
    }

    public List<Map<String, Object>> getPaymentHistory() {
        return new ArrayList<>(paymentHistory);
    }

    public int getTotalAmountPaid(int studentId) {
        return paymentHistory.stream()
            .filter(p -> (Integer) p.get("studentId") == studentId)
            .mapToInt(p -> (Integer) p.get("amount"))
            .sum();
    }

    public void displayFeeStructure() {
        System.out.println("\n========================================");
        System.out.println("            FEE STRUCTURE");
        System.out.println("========================================");
        System.out.println("1. Supplementary Examination  : Rs." + SUPPLEMENTARY_FEE);
        System.out.println("2. Paper Revaluation           : Rs." + REVALUATION_FEE);
        System.out.println("\nNote: All fees are non-refundable.\n");
    }
}
