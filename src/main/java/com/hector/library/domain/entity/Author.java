package com.hector.library.domain.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "authors")
@Schema(description = "Entidad que representa a un autor y los libros que ha escrito")
public class Author {

    @Id
    private String id;

    @NotBlank(message = "El nombre del autor es obligatorio")
    @Indexed(unique = true)
    @Schema(description = "Nombre completo del autor", example = "Gabriel García Márquez")
    private String name;

    @Schema(description = "Breve biografía del autor")
    private String biography;

    @Builder.Default
    @Schema(description = "Lista de libros escritos por el autor (datos redundantes para optimizar lecturas)")
    private List<BookSummary> books = new ArrayList<>();

    /**
     * Clase interna para almacenar un resumen del libro dentro de la colección de autores.
     * Esto es un ejemplo de desnormalización para optimizar consultas de lectura.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Resumen de un libro para ser incrustado en la colección de autores")
    public static class BookSummary {
        @Schema(description = "ID del libro", example = "60c72b2f9b1d8c001f8e4a3c")
        private String bookId;

        @Schema(description = "Título del libro", example = "Cien años de soledad")
        private String title;

        @Schema(description = "URL de la portada del libro", example = "https://ejemplo.com/portada.jpg")
        private String coverImageUrl;
    }
}
