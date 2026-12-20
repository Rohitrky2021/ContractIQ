package com.rohit.contractiq.web;

import com.rohit.contractiq.model.Contract;
import com.rohit.contractiq.model.Payment;
import com.rohit.contractiq.service.ContractService;
import com.rohit.contractiq.service.ValidationReport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/contracts")
public class ContractController {

    private final ContractService contractService;

    public ContractController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PostMapping
    public ResponseEntity<Contract> createContract(@Valid @RequestBody CreateContractRequest request) {
        Contract saved = contractService.createContract(request.title(), request.text());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}")
    public Contract getContract(@PathVariable Long id) {
        return contractService.getContract(id);
    }

    @PostMapping("/{id}/validate")
    public ValidationReport validatePayment(@PathVariable Long id, @Valid @RequestBody Payment payment) {
        return contractService.validatePayment(id, payment);
    }

    public record CreateContractRequest(
            @NotBlank String title,
            @NotBlank String text
    ) {
    }
}
