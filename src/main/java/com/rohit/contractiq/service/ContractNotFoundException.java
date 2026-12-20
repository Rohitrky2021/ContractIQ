package com.rohit.contractiq.service;

public class ContractNotFoundException extends RuntimeException {

    public ContractNotFoundException(Long id) {
        super("Contract not found with id: " + id);
    }
}
