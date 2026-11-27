
package com.example.demo.controllers;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.example.demo.dto.ComentarioRequestDTO;
import com.example.demo.dto.ComentarioResponseDTO;
import com.example.demo.model.Comment;
import com.example.demo.repo.comentarioRepo;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
public class ComentarioController {

    @Autowired
    comentarioRepo repo;

    @Autowired
    productoRepo repoProducto;

    // Convertir entidad a DTO de respuesta
    private ComentarioResponseDTO convertirDTO(Comment comentario) {
        return new ComentarioResponseDTO(
            comentario.getId(),
            comentario.getUsername(),
            comentario.getComentario_corto(),
            comentario.getEstrellas(),
            comentario.getComentario_largo(),
            comentario.getImagen1(),
            comentario.getImagen2()
        );
    }

    // Convertir DTO a entidad
    private Comment convertirEntidad(ComentarioRequestDTO dto) {
        return Comment.builder()
            .username(dto.username())
            .comentario_corto(dto.comentario_corto())
            .estrellas(dto.estrellas())
            .comentario_largo(dto.comentario_largo())
            .imagen1(dto.imagen1())
            .imagen2(dto.imagen2())
            .build();
    }

    // Consultar todos los comentarios: PÚBLICO
    @Operation(summary = "Consultar todos los comentarios")
    @GetMapping("/comentarios")
    public ResponseEntity<List<ComentarioResponseDTO>> findAllcomentarios() {

        List<ComentarioResponseDTO> comentarios = repo.findAll()
            .stream()
            .map(this::convertirDTO)
            .toList();

        return ResponseEntity.ok(comentarios);
    }

    // Registrar un comentario: USER O ADMIN
    @Operation(summary = "Registrar un comentario")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/comentario")
    public ResponseEntity<ComentarioResponseDTO> addcomentario(
            @Valid @RequestBody ComentarioRequestDTO dto) {

        Comment comentario = convertirEntidad(dto);
        Comment guardado = repo.save(comentario);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirDTO(guardado));
    }

    // Registrar un comentario asociado a un producto: USER O ADMIN
    @Operation(summary = "Registrar un comentario para un producto")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/comentario/{productId}")
    public ResponseEntity<ComentarioResponseDTO> addcomentario(
            @Valid @RequestBody ComentarioRequestDTO dto,
            @PathVariable String productId) {

        var producto = repoProducto.findById(productId);

        if (producto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Comment comentario = convertirEntidad(dto);
        comentario.setProducto(producto.get());

        Comment guardado = repo.save(comentario);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirDTO(guardado));
    }

    // Consultar comentarios de un producto: PÚBLICO
    @Operation(summary = "Consultar comentarios de un producto")
    @GetMapping("/comentarios/{productId}")
    public ResponseEntity<Set<ComentarioResponseDTO>> getCommentsByProduct(
            @PathVariable String productId) {

        var producto = repoProducto.findById(productId);

        if (producto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Set<ComentarioResponseDTO> comentarios = producto.get()
            .getComentarios()
            .stream()
            .map(this::convertirDTO)
            .collect(Collectors.toSet());

        return ResponseEntity.ok(comentarios);
    }

    // Consultar un comentario por ID: PÚBLICO
    @Operation(summary = "Consultar un comentario por ID")
    @GetMapping("/comentario/{id}")
    public ResponseEntity<ComentarioResponseDTO> getById(
            @PathVariable String id) {

        return repo.findById(id)
            .map(comentario -> ResponseEntity.ok(convertirDTO(comentario)))
            .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar un comentario: USER O ADMIN
    @Operation(summary = "Actualizar un comentario")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("/comentario/{id}")
    public ResponseEntity<ComentarioResponseDTO> putusuari(
            @PathVariable String id,
            @Valid @RequestBody ComentarioRequestDTO dto) {

        return repo.findById(id)
            .map(comentario -> {

                Comment actualizado = Comment.builder()
                    .id(comentario.getId())
                    .username(dto.username())
                    .comentario_corto(dto.comentario_corto())
                    .estrellas(dto.estrellas())
                    .comentario_largo(dto.comentario_largo())
                    .imagen1(dto.imagen1())
                    .imagen2(dto.imagen2())
                    .producto(comentario.getProducto())
                    .build();

                Comment guardado = repo.save(actualizado);

                return ResponseEntity.ok(convertirDTO(guardado));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un comentario: USER O ADMIN
    @Operation(summary = "Eliminar un comentario")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/comentario/{id}")
    public ResponseEntity<Void> deleteMailbox(
            @PathVariable String id) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
