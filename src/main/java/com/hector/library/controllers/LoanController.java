package com.hector.library.controllers;

import com.hector.library.application.LoanService;
import com.hector.library.domain.entity.Loan;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/loans")
@Tag(name = "Loans", description = "API para la gestión de Loans")
@RequiredArgsConstructor
public class LoanController {
    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<Loan> registerLoan(@RequestParam String userId, @RequestParam String bookId) {
        return ResponseEntity.ok(loanService.registerLoan(userId, bookId));
    }

    @GetMapping
    public ResponseEntity<List<Loan>> getAllLoans() {
        return ResponseEntity.ok(loanService.findAllLoans());
    }

    @PutMapping("/{loanId}/return")
    public ResponseEntity<Loan> registerReturn(@PathVariable String loanId) {
        return ResponseEntity.ok(loanService.registerReturn(loanId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Loan>> getLoansByUser(@PathVariable String userId) {
        return ResponseEntity.ok(loanService.findLoansByUser(userId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Loan>> getLoansByStatus(@PathVariable Loan.LoanStatus status) {
        return ResponseEntity.ok(loanService.findLoansByStatus(status));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<Loan>> getOverdueLoans() {
        return ResponseEntity.ok(loanService.findOverdueLoans());
    }
}

