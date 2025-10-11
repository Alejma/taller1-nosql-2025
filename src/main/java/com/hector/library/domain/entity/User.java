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


    private List<PrestamoResumen> ultimosPrestamos;
    private LocalDateTime fechaRegistro;


    @Data
    @AllArgsConstructor
    public static class PrestamoResumen {
        private String libroId;
        private String tituloLibro;
        private LocalDateTime fechaPrestamo;
    }
}
