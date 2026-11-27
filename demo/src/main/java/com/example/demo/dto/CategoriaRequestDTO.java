
package com.example.demo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaRequestDTO(

    @NotBlank(message = "El nombre de la categoría es obligatorio")
    String nombre,

    @Size(max = 1000, message = "La descripción es demasiado larga")
    String descripcion,

    String tipo,
    String icono,
    String imagenNavbar

) {
}
