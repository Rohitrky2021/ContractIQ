package com.rohit.contractiq.service;

import com.rohit.contractiq.model.ContractTerms;
import com.rohit.contractiq.model.Payment;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentValidator {

    private static final BigDecimal TOLERANCE = new BigDecimal("0.01");
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public ValidationReport validate(Long contractId, ContractTerms terms, Payment payment) {
        List<ValidationReport.Check> checks = new ArrayList<>();

        // 1. Currency check
        if (terms.getCurrency() == null || terms.getCurrency().isBlank()) {
            checks.add(new ValidationReport.Check(
                    "CURRENCY_MATCH",
                    ValidationReport.Status.FAIL,
                    "Contract currency is missing"
            ));
        } else if (terms.getCurrency().equalsIgnoreCase(payment.currency())) {
            checks.add(new ValidationReport.Check(
                    "CURRENCY_MATCH",
                    ValidationReport.Status.PASS,
                    "Currency matches (" + payment.currency().toUpperCase() + ")"
            ));
        } else {
            checks.add(new ValidationReport.Check(
                    "CURRENCY_MATCH",
                    ValidationReport.Status.FAIL,
                    "Expected currency " + terms.getCurrency() + " but got " + payment.currency()
            ));
        }

        // 2. On-time check
        boolean isLate = false;
        if (terms.getDueDate() == null) {
            checks.add(new ValidationReport.Check(
                    "ON_TIME",
                    ValidationReport.Status.FAIL,
                    "Contract due date is missing"
            ));
        } else if (!payment.paidOn().isAfter(terms.getDueDate())) {
            checks.add(new ValidationReport.Check(
                    "ON_TIME",
                    ValidationReport.Status.PASS,
                    "Paid on " + payment.paidOn() + " (due " + terms.getDueDate() + ")"
            ));
        } else {
            isLate = true;
            checks.add(new ValidationReport.Check(
                    "ON_TIME",
                    ValidationReport.Status.FAIL,
                    "Late payment: paid on " + payment.paidOn() + ", due " + terms.getDueDate()
            ));
        }

        // 3. Amount & Late Fee checks
        BigDecimal contractAmount = terms.getTotalAmount();
        if (contractAmount == null) {
            checks.add(new ValidationReport.Check(
                    "AMOUNT_MATCH",
                    ValidationReport.Status.FAIL,
                    "Contract total amount is missing"
            ));
        } else if (isLate && terms.getLateFeePercent() != null && terms.getLateFeePercent().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal lateFee = contractAmount
                    .multiply(terms.getLateFeePercent())
                    .divide(HUNDRED, 2, RoundingMode.HALF_UP);
            BigDecimal expectedWithFee = contractAmount.add(lateFee);
            BigDecimal diff = payment.amount().subtract(expectedWithFee).abs();
            boolean matchesWithFee = diff.compareTo(TOLERANCE) <= 0;

            checks.add(new ValidationReport.Check(
                    "AMOUNT_MATCH",
                    payment.amount().subtract(contractAmount).abs().compareTo(TOLERANCE) <= 0
                            ? ValidationReport.Status.PASS
                            : (matchesWithFee ? ValidationReport.Status.PASS : ValidationReport.Status.FAIL),
                    matchesWithFee
                            ? "Payment covers base amount " + scale(contractAmount) + " plus late fee " + scale(lateFee)
                            : "Expected " + scale(expectedWithFee) + " (incl. late fee) but got " + scale(payment.amount())
            ));

            checks.add(new ValidationReport.Check(
                    "LATE_FEE",
                    matchesWithFee ? ValidationReport.Status.PASS : ValidationReport.Status.FAIL,
                    matchesWithFee
                            ? "Late fee of " + terms.getLateFeePercent() + "% (" + scale(lateFee) + ") applied correctly"
                            : "Late fee of " + terms.getLateFeePercent() + "% (" + scale(lateFee) + ") missing or incorrect; expected total " + scale(expectedWithFee)
            ));
        } else {
            BigDecimal diff = payment.amount().subtract(contractAmount).abs();
            if (diff.compareTo(TOLERANCE) <= 0) {
                checks.add(new ValidationReport.Check(
                        "AMOUNT_MATCH",
                        ValidationReport.Status.PASS,
                        "Paid amount " + scale(payment.amount()) + " matches contract amount " + scale(contractAmount)
                ));
            } else {
                checks.add(new ValidationReport.Check(
                        "AMOUNT_MATCH",
                        ValidationReport.Status.FAIL,
                        "Expected " + scale(contractAmount) + " but got " + scale(payment.amount())
                ));
            }
        }

        boolean allPassed = checks.stream().allMatch(c -> c.status() == ValidationReport.Status.PASS);
        return new ValidationReport(contractId, allPassed, checks);
    }

    private String scale(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
