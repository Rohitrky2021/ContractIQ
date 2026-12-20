package com.rohit.contractiq.ai;

import com.rohit.contractiq.model.ContractTerms;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExtractedTerms(
        String partyA,
        String partyB,
        BigDecimal totalAmount,
        String currency,
        LocalDate dueDate,
        Integer paymentTermsDays,
        BigDecimal lateFeePercent,
        String milestones
) {
    public ContractTerms toContractTerms() {
        return new ContractTerms(
                partyA,
                partyB,
                totalAmount,
                currency,
                dueDate,
                paymentTermsDays,
                lateFeePercent,
                milestones
        );
    }
}
