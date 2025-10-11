package com.hector.library.controllers.reponse;

import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
public class FavoriteResponse {
    private String userId;
    private List<FavoriteBookDto> books;

    @Data
    @Builder
    public static class FavoriteBookDto {
        private String bookId;
        private String title;
        private String author;
        private String addedAt;
    }
}

