package com.hector.library.domain.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Document(collection = "reviews")
public class Review {
    @Id
    private String id;
    private String bookId;
    private String userId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
    // Datos denormalizados
    private UserSnapshot user;
    private BookSnapshot book;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class UserSnapshot {
        private String id;
        private String nombre;
        private String email;
        private List<PrestamoResumenSnapshot> ultimosPrestamos;
        private LocalDateTime fechaRegistro;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class PrestamoResumenSnapshot {
        private String libroId;
        private String tituloLibro;
        private LocalDateTime fechaPrestamo;
    }

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class BookSnapshot {
        private String id;
        private String title;
        private String synopsis;
        private String isbn;
        private String author;
        private String publisher;
        private LocalDate publicationDate;
    }

    public enum LoanStatus {
        ACTIVE, RETURNED, OVERDUE
    }
}

