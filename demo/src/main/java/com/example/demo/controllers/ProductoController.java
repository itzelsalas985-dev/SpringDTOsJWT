
package com.example.demo.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;

import com.example.demo.dto.ProductoRequestDTO;
import com.example.demo.dto.ProductoResponseDTO;
import com.example.demo.dto.ProductoPatchDTO;
import com.example.demo.model.Producto;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
public class ProductoController {

    @Autowired
    productoRepo repo;

    // Convertir entidad a DTO de respuesta
    private ProductoResponseDTO convertirDTO(Producto producto) {
        return new ProductoResponseDTO(
            producto.getId(),
            producto.getNombre(),
            producto.getDescripcion(),
            producto.getLote(),
            producto.getPrecioUnitario(),
            producto.getFechaCaducidad()
        );
    }

    // Convertir DTO de entrada a entidad
    private Producto convertirEntidad(ProductoRequestDTO dto) {
        return Producto.builder()
            .nombre(dto.nombre())
            .descripcion(dto.descripcion())
            .lote(dto.lote())
            .precioUnitario(dto.precioUnitario())
            .fechaCaducidad(dto.fechaCaducidad())
            .build();
    }

    // Consultar todos los productos: PÚBLICO
    @Operation(summary = "Consultar todos los productos")
    @GetMapping("/productos")
    public ResponseEntity<List<ProductoResponseDTO>> findAllProductos() {

        List<ProductoResponseDTO> productos = repo.findAll()
            .stream()
            .map(this::convertirDTO)
            .toList();

        return ResponseEntity.ok(productos);
    }

    // Registrar un producto: SOLO ADMIN
    @Operation(summary = "Registrar un producto")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/producto")
    public ResponseEntity<ProductoResponseDTO> addProducto(
            @Valid @RequestBody ProductoRequestDTO dto) {

        Producto producto = convertirEntidad(dto);
        Producto guardado = repo.save(producto);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirDTO(guardado));
    }

    // Consultar un producto por ID: PÚBLICO
    @Operation(summary = "Consultar un producto por ID")
    @GetMapping("/producto/{id}")
    public ResponseEntity<ProductoResponseDTO> getById(
            @PathVariable String id) {

        return repo.findById(id)
            .map(producto -> ResponseEntity.ok(convertirDTO(producto)))
            .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar completamente un producto: SOLO ADMIN
    @Operation(summary = "Actualizar completamente un producto")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/producto/{id}")
    public ResponseEntity<ProductoResponseDTO> putProduct(
            @PathVariable String id,
            @Valid @RequestBody ProductoRequestDTO dto) {

        return repo.findById(id)
            .map(producto -> {

                Producto actualizado = Producto.builder()
                    .id(producto.getId())
                    .nombre(dto.nombre())
                    .descripcion(dto.descripcion())
                    .lote(dto.lote())
                    .precioUnitario(dto.precioUnitario())
                    .fechaCaducidad(dto.fechaCaducidad())
                    .comentarios(producto.getComentarios())
                    .imagenes(producto.getImagenes())
                    .deparments(producto.getDeparments())
                    .build();

                Producto guardado = repo.save(actualizado);

                return ResponseEntity.ok(convertirDTO(guardado));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar parcialmente un producto: SOLO ADMIN
    @Operation(summary = "Actualizar parcialmente un producto")
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/producto/{id}")
    public ResponseEntity<ProductoResponseDTO> patchProducto(
            @PathVariable String id,
            @Valid @RequestBody ProductoPatchDTO dto) {

        if (dto.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        if (dto.nombre() != null && dto.nombre().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        return repo.findById(id)
            .map(producto -> {

                Producto actualizado = Producto.builder()
                    .id(producto.getId())
                    .nombre(dto.nombre() != null
                        ? dto.nombre()
                        : producto.getNombre())
                    .descripcion(dto.descripcion() != null
                        ? dto.descripcion()
                        : producto.getDescripcion())
                    .lote(dto.lote() != null
                        ? dto.lote()
                        : producto.getLote())
                    .precioUnitario(dto.precioUnitario() != null
                        ? dto.precioUnitario()
                        : producto.getPrecioUnitario())
                    .fechaCaducidad(dto.fechaCaducidad() != null
                        ? dto.fechaCaducidad()
                        : producto.getFechaCaducidad())
                    .comentarios(producto.getComentarios())
                    .imagenes(producto.getImagenes())
                    .deparments(producto.getDeparments())
                    .build();

                Producto guardado = repo.save(actualizado);

                return ResponseEntity.ok(convertirDTO(guardado));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar un producto: SOLO ADMIN
    @Operation(summary = "Eliminar un producto")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/producto/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable String id) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
