package com.hector.library.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "favorites")
public class Favorites {

    @Id
    private String id;

    @NotBlank(message = "El ID de usuario es obligatorio")
    @Schema(description = "ID del usuario al que pertenecen los libros favoritos", example = "user123")
    private String userId;

    private List<LibroFavorito> libros;

    @Data
    @AllArgsConstructor
    public static class LibroFavorito {
        private String bookId;
        private String titulo;
        private String autor;
        private LocalDateTime fechaAgregado;

    }

}
