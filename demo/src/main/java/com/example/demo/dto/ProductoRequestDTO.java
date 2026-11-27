
package com.example.demo.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductoRequestDTO(

    @NotBlank(message = "El nombre es obligatorio")
    String nombre,

    @Size(max = 1000, message = "La descripción es demasiado larga")
    String descripcion,

    String lote,

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor que cero")
    Float precioUnitario,

    LocalDate fechaCaducidad

) {
}
