package com.rohit.contractiq.service;

import com.rohit.contractiq.model.ContractTerms;
import com.rohit.contractiq.model.Payment;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaymentValidatorTest {

    private final PaymentValidator validator = new PaymentValidator();

    private ContractTerms sampleTerms() {
        return new ContractTerms(
                "Acme Retail Pvt Ltd",
                "Veridian Cloud Labs",
                new BigDecimal("500000.00"),
                "INR",
                LocalDate.of(2026, 5, 15),
                30,
                new BigDecimal("2"),
                "[]"
        );
    }

    @Test
    void onTimeExactPaymentPassesAllChecks() {
        Payment payment = new Payment(new BigDecimal("500000.00"), "INR", LocalDate.of(2026, 5, 15));
        ValidationReport report = validator.validate(1L, sampleTerms(), payment);

        assertTrue(report.valid());
        assertEquals(3, report.checks().size());
        assertTrue(report.checks().stream().allMatch(c -> c.status() == ValidationReport.Status.PASS));
    }

    @Test
    void amountWithinOneCentTolerancePasses() {
        Payment payment = new Payment(new BigDecimal("500000.01"), "INR", LocalDate.of(2026, 5, 10));
        ValidationReport report = validator.validate(1L, sampleTerms(), payment);

        assertTrue(report.valid());
    }

    @Test
    void currencyMismatchFails() {
        Payment payment = new Payment(new BigDecimal("500000.00"), "USD", LocalDate.of(2026, 5, 10));
        ValidationReport report = validator.validate(1L, sampleTerms(), payment);

        assertFalse(report.valid());
        assertEquals(ValidationReport.Status.FAIL, findCheck(report, "CURRENCY_MATCH").status());
    }

    @Test
    void latePaymentWithoutLateFeeFailsOnTimeAndLateFee() {
        Payment payment = new Payment(new BigDecimal("500000.00"), "INR", LocalDate.of(2026, 5, 25));
        ValidationReport report = validator.validate(1L, sampleTerms(), payment);

        assertFalse(report.valid());
        assertEquals(ValidationReport.Status.FAIL, findCheck(report, "ON_TIME").status());
        assertEquals(ValidationReport.Status.FAIL, findCheck(report, "LATE_FEE").status());
    }

    @Test
    void latePaymentWithCorrectLateFeePassesAmountAndLateFeeChecks() {
        // 500,000 + 2% = 510,000
        Payment payment = new Payment(new BigDecimal("510000.00"), "INR", LocalDate.of(2026, 5, 25));
        ValidationReport report = validator.validate(1L, sampleTerms(), payment);

        assertFalse(report.valid());
        assertEquals(ValidationReport.Status.FAIL, findCheck(report, "ON_TIME").status());
        assertEquals(ValidationReport.Status.PASS, findCheck(report, "AMOUNT_MATCH").status());
        assertEquals(ValidationReport.Status.PASS, findCheck(report, "LATE_FEE").status());
    }

    @Test
    void underpaymentFailsAmountCheck() {
        Payment payment = new Payment(new BigDecimal("495000.00"), "INR", LocalDate.of(2026, 5, 1));
        ValidationReport report = validator.validate(1L, sampleTerms(), payment);

        assertFalse(report.valid());
        assertEquals(ValidationReport.Status.FAIL, findCheck(report, "AMOUNT_MATCH").status());
    }

    private ValidationReport.Check findCheck(ValidationReport report, String name) {
        return report.checks().stream()
                .filter(c -> c.name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing check: " + name));
    }
}
