package com.hector.library.controllers.reponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserStatistics {
    private Integer totalPrestamos;
    private Integer prestamosActivos;
    private Integer prestamosVencidos;
    private LocalDateTime ultimoPrestamo;
    private LocalDateTime fechaRegistro;
    private Integer totalActividades;
}
