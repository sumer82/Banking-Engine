package com.bank.positionservice.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bank.positionservice.entity.LoanScheme;
import com.bank.positionservice.repository.LoanSchemeRepository;

@Service
public class LoanSchemeService {

	@Autowired
	private LoanSchemeRepository loanSchemeRepository;

	public List<LoanScheme> getAllSchemes() {
		return loanSchemeRepository.findAll();
	}

	public Optional<LoanScheme> getSchemeById(Long id) {
		return loanSchemeRepository.findById(id);
	}

	public LoanScheme createScheme(LoanScheme scheme) {
		return loanSchemeRepository.save(scheme);
	}

	public LoanScheme updateScheme(Long id, LoanScheme scheme) {
		return loanSchemeRepository.findById(id).map(existing -> {
			existing.setName(scheme.getName());
			existing.setInterestRate(scheme.getInterestRate());
			existing.setTenure(scheme.getTenure());
			existing.setKycRequired(scheme.getKycRequired());
			existing.setBgColor(scheme.getBgColor());
			existing.setIcon(scheme.getIcon());
			return loanSchemeRepository.save(existing);
		}).orElseThrow(() -> new RuntimeException("Loan Scheme not found with id " + id));
	}

	public void deleteScheme(Long id) {
		loanSchemeRepository.deleteById(id);
	}

}
