
package com.example.demo.dto;

public record ImagenResponseDTO(
    String id,
    String url,
    Short prioridad,
    String tamanio,
    boolean responsiva
) {
}
