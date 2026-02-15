package com.bank.positionservice.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.service.annotation.GetExchange;

import com.bank.positionservice.entity.LoanScheme;
import com.bank.positionservice.service.LoanSchemeService;

@RestController
@RequestMapping("/api/position/loanschemes")
public class LoanSchemeController {

	@Autowired
	private LoanSchemeService loanSchemeService;

	@GetMapping
	public List<LoanScheme> getAllSchemes() {
		return loanSchemeService.getAllSchemes();
	}

	@GetMapping("/{id}")
	public ResponseEntity<LoanScheme> getSchemeById(@PathVariable Long id) {
		return loanSchemeService.getSchemeById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<LoanScheme> createScheme(@RequestBody LoanScheme scheme) {
		return ResponseEntity.ok(loanSchemeService.createScheme(scheme));
	}

	@PutMapping("/{id}")
	public ResponseEntity<LoanScheme> updateScheme(@PathVariable Long id, @RequestBody LoanScheme scheme) {
		return ResponseEntity.ok(loanSchemeService.updateScheme(id, scheme));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteScheme(@PathVariable Long id) {
		loanSchemeService.deleteScheme(id);
		return ResponseEntity.noContent().build();
	}
}
