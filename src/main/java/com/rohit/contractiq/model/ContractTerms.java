package com.rohit.contractiq.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Embeddable
public class ContractTerms {

    @Column(name = "party_a")
    private String partyA;

    @Column(name = "party_b")
    private String partyB;

    @Column(name = "total_amount", precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "currency", length = 10)
    private String currency;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "payment_terms_days")
    private Integer paymentTermsDays;

    @Column(name = "late_fee_percent", precision = 9, scale = 4)
    private BigDecimal lateFeePercent;

    @Column(name = "milestones", columnDefinition = "TEXT")
    private String milestones;

    public ContractTerms() {
    }

    public ContractTerms(
            String partyA,
            String partyB,
            BigDecimal totalAmount,
            String currency,
            LocalDate dueDate,
            Integer paymentTermsDays,
            BigDecimal lateFeePercent,
            String milestones
    ) {
        this.partyA = partyA;
        this.partyB = partyB;
        this.totalAmount = totalAmount;
        this.currency = currency;
        this.dueDate = dueDate;
        this.paymentTermsDays = paymentTermsDays;
        this.lateFeePercent = lateFeePercent;
        this.milestones = milestones;
    }

    public String getPartyA() {
        return partyA;
    }

    public void setPartyA(String partyA) {
        this.partyA = partyA;
    }

    public String getPartyB() {
        return partyB;
    }

    public void setPartyB(String partyB) {
        this.partyB = partyB;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Integer getPaymentTermsDays() {
        return paymentTermsDays;
    }

    public void setPaymentTermsDays(Integer paymentTermsDays) {
        this.paymentTermsDays = paymentTermsDays;
    }

    public BigDecimal getLateFeePercent() {
        return lateFeePercent;
    }

    public void setLateFeePercent(BigDecimal lateFeePercent) {
        this.lateFeePercent = lateFeePercent;
    }

    public String getMilestones() {
        return milestones;
    }

    public void setMilestones(String milestones) {
        this.milestones = milestones;
    }
}
