package com.rohit.contractiq.service;

import java.util.List;

public record ValidationReport(
        Long contractId,
        boolean valid,
        List<Check> checks
) {
    public record Check(String name, Status status, String detail) {
    }

    public enum Status {
        PASS,
        FAIL
    }
}
