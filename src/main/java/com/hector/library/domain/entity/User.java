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
import com.hector.library.domain.entity.Favorites;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
@Schema(description = "Entidad que representa a un usuario de la biblioteca")
public class User {

    @Id
    private String id;

    @NotBlank(message = "El nombre es obligatorio")
    @Schema(description = "Nombre completo del usuario", example = "Héctor Pérez")
    private String nombre;

    @NotBlank(message = "El email es obligatorio")
    @Schema(description = "Correo electrónico del usuario", example = "hector@gmail.com")
    private String email;


    // DATOS DESNORMALIZADOS PARA CONSULTAS EFICIENTES
    private List<PrestamoResumen> ultimosPrestamos;
    private LocalDateTime fechaRegistro;

    // Estadísticas desnormalizadas del usuario
    private Integer totalPrestamos;
    private Integer prestamosActivos;
    private Integer prestamosVencidos;
    private LocalDateTime ultimoPrestamo;

    // Resumen de actividad reciente (últimos 30 días)
    private List<ActividadReciente> actividadReciente;

    // Géneros favoritos del usuario (basado en préstamos)
    private List<String> generosFavoritos;

    // Autores favoritos del usuario (basado en préstamos)
    private List<String> autoresFavoritos;

    // Libros favoritos desnormalizados (se mantiene en sincronía con la colección "favorites")
    private List<Favorites.LibroFavorito> favoritos;

    // Reseñas hechas por el usuario (desnormalizadas para consultas rápidas)
    private List<ReviewSummary> reseñas;

    @Data
    @AllArgsConstructor
    public static class PrestamoResumen {
        private String libroId;
        private String tituloLibro;
        private String autorLibro;
        private LocalDateTime fechaPrestamo;
        private LocalDateTime fechaDevolucionEsperada;
        private String estado; // ACTIVE, RETURNED, OVERDUE
    }

    @Data
    @AllArgsConstructor
    public static class ActividadReciente {
        private String tipoActividad; // PRESTAMO, DEVOLUCION, RESENA, FAVORITO
        private String libroId;
        private String tituloLibro;
        private LocalDateTime fechaActividad;
        private String descripcion;
    }

    @Data
    @AllArgsConstructor
    public static class ReviewSummary {
        private String bookId;
        private String bookTitle;
        private Integer rating;
        private String comment;
        private LocalDateTime reviewDate;
    }
}
