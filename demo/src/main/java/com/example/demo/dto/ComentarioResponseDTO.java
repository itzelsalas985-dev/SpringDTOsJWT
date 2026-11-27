
package com.example.demo.dto;

public record ComentarioResponseDTO(
    String id,
    String username,
    String comentario_corto,
    Short estrellas,
    String comentario_largo,
    String imagen1,
    String imagen2
) {
}
