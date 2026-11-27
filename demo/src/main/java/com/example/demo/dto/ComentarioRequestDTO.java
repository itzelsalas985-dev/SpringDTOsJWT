
package com.example.demo.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ComentarioRequestDTO(

    @NotBlank(message = "El nombre de usuario es obligatorio")
    String username,

    @Size(max = 255)
    String comentario_corto,

    @Min(value = 1, message = "La calificación mínima es 1")
    @Max(value = 5, message = "La calificación máxima es 5")
    Short estrellas,

    String comentario_largo,
    String imagen1,
    String imagen2

) {
}
