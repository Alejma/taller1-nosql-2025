package com.hector.library.domain.entity;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "loans")
public class Loan {
    @Id
    private String id;
    private String bookId;
    private String userId;
    private LocalDateTime loanDate;
    private LocalDateTime expectedReturnDate;
    private LocalDateTime actualReturnDate;
    private LoanStatus status;

    // Denormalized data
    private String bookTitle;
    private String userName;

    public enum LoanStatus {
        ACTIVE, RETURNED, OVERDUE
    }


}
