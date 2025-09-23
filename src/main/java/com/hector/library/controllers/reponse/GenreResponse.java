package com.hector.library.controllers.reponse;

import com.hector.library.domain.model.BookSummary;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class GenreResponse {
    private String id;
    private String name;
    private String description;
    private List<BookSummary> books;
}
