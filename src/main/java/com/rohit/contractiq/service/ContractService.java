package com.rohit.contractiq.service;

import com.rohit.contractiq.ai.TermExtractor;
import com.rohit.contractiq.model.Contract;
import com.rohit.contractiq.model.Payment;
import com.rohit.contractiq.repository.ContractRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ContractService {

    private final ContractRepository contractRepository;
    private final TermExtractor termExtractor;
    private final PaymentValidator paymentValidator;

    public ContractService(
            ContractRepository contractRepository,
            TermExtractor termExtractor,
            PaymentValidator paymentValidator
    ) {
        this.contractRepository = contractRepository;
        this.termExtractor = termExtractor;
        this.paymentValidator = paymentValidator;
    }

    @Transactional
    public Contract createContract(String title, String text) {
        TermExtractor.ExtractionResult result = termExtractor.extract(text);
        Contract contract = new Contract(
                title,
                text,
                Instant.now(),
                result.source(),
                result.terms().toContractTerms()
        );
        return contractRepository.save(contract);
    }

    @Transactional(readOnly = true)
    public Contract getContract(Long id) {
        return contractRepository.findById(id)
                .orElseThrow(() -> new ContractNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public ValidationReport validatePayment(Long id, Payment payment) {
        Contract contract = getContract(id);
        return paymentValidator.validate(contract.getId(), contract.getTerms(), payment);
    }
}
