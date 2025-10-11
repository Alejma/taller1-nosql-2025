package com.hector.library.domain.repository;

import com.hector.library.domain.entity.Loan;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface LoanRepository extends MongoRepository<Loan, String> {
    List<Loan> findByUserId(String userId);
    List<Loan> findByStatus(Loan.LoanStatus status);
    @Query("{'status': 'ACTIVE', 'expectedReturnDate': {$lt: ?0}}")
    List<Loan> findOverdueLoans(LocalDateTime now);
    boolean existsByBookIdAndStatus(String bookId, Loan.LoanStatus status);
}
