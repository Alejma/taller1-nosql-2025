package com.hector.library.controllers.reponse;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class LoanResponse {
    private String id;
    private String bookId;
    private String userId;
    private String bookTitle;
    private String userName;
    private LocalDateTime loanDate;
    private LocalDateTime expectedReturnDate;
    private LocalDateTime actualReturnDate;
    private String status;
}

