
package com.example.demo.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ProductoPatchDTO(

    String nombre,

    @Size(max = 1000, message = "La descripción es demasiado larga")
    String descripcion,

    String lote,

    @Positive(message = "El precio debe ser mayor que cero")
    Float precioUnitario,

    LocalDate fechaCaducidad

) {

    // Verificar si no se recibió ningún campo
    public boolean isEmpty() {
        return nombre == null
            && descripcion == null
            && lote == null
            && precioUnitario == null
            && fechaCaducidad == null;
    }
}
