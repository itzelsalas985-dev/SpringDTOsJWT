
package com.example.demo.dto;

import java.time.LocalDate;

public record ProductoResponseDTO(
    String id,
    String nombre,
    String descripcion,
    String lote,
    float precioUnitario,
    LocalDate fechaCaducidad
) {
}
