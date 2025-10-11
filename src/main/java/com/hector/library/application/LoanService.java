package com.hector.library.application;

import com.hector.library.domain.entity.Book;
import com.hector.library.domain.entity.Loan;
import com.hector.library.domain.entity.User;
import com.hector.library.domain.repository.BookRepository;
import com.hector.library.domain.repository.LoanRepository;
import com.hector.library.domain.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanService {
    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public Loan registerLoan(String userId, String bookId) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        if (book.isLoaned()) {
            throw new IllegalStateException("Book is already loaned");
        }
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        Loan loan = Loan.builder()
                .bookId(bookId)
                .userId(userId)
                .loanDate(LocalDateTime.now())
                .expectedReturnDate(LocalDateTime.now().plusDays(14))
                .status(Loan.LoanStatus.ACTIVE)
                .bookTitle(book.getTitle())
                .userName(user.getNombre())
                .build();
        book.setLoaned(true);
        bookRepository.save(book);
        return loanRepository.save(loan);
    }

    public Loan registerReturn(String loanId) {
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new IllegalArgumentException("Loan not found"));
        if (loan.getStatus() != Loan.LoanStatus.ACTIVE) {
            throw new IllegalStateException("Loan is not active");
        }
        Book book = bookRepository.findById(loan.getBookId())
            .orElseThrow(() -> new IllegalArgumentException("Book not found"));
        loan.setActualReturnDate(LocalDateTime.now());
        loan.setStatus(Loan.LoanStatus.RETURNED);
        book.setLoaned(false);
        bookRepository.save(book);
        return loanRepository.save(loan);
    }

    public List<Loan> findLoansByUser(String userId) {
        return loanRepository.findByUserId(userId);
    }

    public List<Loan> findLoansByStatus(Loan.LoanStatus status) {
        return loanRepository.findByStatus(status);
    }

    public List<Loan> findOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDateTime.now());
    }
}

