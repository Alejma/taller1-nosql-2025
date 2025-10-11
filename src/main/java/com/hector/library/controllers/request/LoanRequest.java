package com.hector.library.controllers.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoanRequest {
    @NotBlank
    private String userId;
    @NotBlank
    private String bookId;
}

