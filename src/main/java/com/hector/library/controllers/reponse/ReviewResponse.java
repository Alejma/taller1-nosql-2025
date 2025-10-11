package com.hector.library.controllers.reponse;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponse {
    private String id;
    private String bookId;
    private String userId;
    private String bookTitle;
    private String userName;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}

