package com.rohit.contractiq.ai;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RegexTermExtractorTest {

    private final RegexTermExtractor extractor = new RegexTermExtractor();

    @Test
    void extractsInrAmountNetTermsLateFeeAndParties() {
        String text = """
                This Services Agreement is entered into between Acme Retail Pvt Ltd ("Client") and Veridian Cloud Labs ("Vendor").
                The total fee for the services shall be INR 5,00,000.
                Payment terms are Net 30. Due date: 2026-05-15.
                Overdue balances are subject to a late fee of 2%.
                """;

        ExtractedTerms terms = extractor.extract(text);

        assertEquals("Acme Retail Pvt Ltd", terms.partyA());
        assertEquals("Veridian Cloud Labs", terms.partyB());
        assertEquals(0, new BigDecimal("500000").compareTo(terms.totalAmount()));
        assertEquals("INR", terms.currency());
        assertEquals(30, terms.paymentTermsDays());
        assertEquals(0, new BigDecimal("2").compareTo(terms.lateFeePercent()));
        assertEquals(LocalDate.of(2026, 5, 15), terms.dueDate());
    }

    @Test
    void extractsUsdAmountAndTextDueDate() {
        String text = """
                Agreement between Northstar Inc and Meridian Studio.
                Total compensation is USD 12,500.50 payable Net 45.
                Due on June 30, 2026. Late fee: 1.5% per month.
                """;

        ExtractedTerms terms = extractor.extract(text);

        assertEquals("USD", terms.currency());
        assertEquals(0, new BigDecimal("12500.50").compareTo(terms.totalAmount()));
        assertEquals(45, terms.paymentTermsDays());
        assertEquals(0, new BigDecimal("1.5").compareTo(terms.lateFeePercent()));
        assertEquals(LocalDate.of(2026, 6, 30), terms.dueDate());
    }

    @Test
    void handlesBlankContractGracefully() {
        ExtractedTerms terms = extractor.extract("   ");

        assertNull(terms.partyA());
        assertNull(terms.totalAmount());
        assertNull(terms.currency());
        assertEquals("[]", terms.milestones());
    }
}
