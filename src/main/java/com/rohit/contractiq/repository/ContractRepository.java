package com.rohit.contractiq.repository;

import com.rohit.contractiq.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractRepository extends JpaRepository<Contract, Long> {
}
