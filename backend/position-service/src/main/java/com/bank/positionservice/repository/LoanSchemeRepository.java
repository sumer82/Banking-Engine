package com.bank.positionservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bank.positionservice.entity.LoanScheme;

@Repository
public interface LoanSchemeRepository extends JpaRepository<LoanScheme,Long>{

}
