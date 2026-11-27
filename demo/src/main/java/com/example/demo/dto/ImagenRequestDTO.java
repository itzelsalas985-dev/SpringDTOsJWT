
package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

public record ImagenRequestDTO(

    @NotBlank(message = "La URL de la imagen es obligatoria")
    String url,

    @PositiveOrZero(message = "La prioridad no puede ser negativa")
    Short prioridad,

    String tamanio,
    boolean responsiva

) {
}
