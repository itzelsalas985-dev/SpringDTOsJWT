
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

import com.example.demo.dto.CategoriaRequestDTO;
import com.example.demo.dto.CategoriaResponseDTO;
import com.example.demo.model.Department;
import com.example.demo.repo.categoriaRepo;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
public class CategoriaController {

    @Autowired
    categoriaRepo repo;

    @Autowired
    productoRepo repoProducto;

    // Convertir entidad a DTO
    private CategoriaResponseDTO convertirDTO(Department categoria) {
        return new CategoriaResponseDTO(
            categoria.getId(),
            categoria.getNombre(),
            categoria.getDescripcion(),
            categoria.getTipo(),
            categoria.getIcono(),
            categoria.getImagenNavbar()
        );
    }

    // Convertir DTO a entidad
    private Department convertirEntidad(CategoriaRequestDTO dto) {
        return Department.builder()
            .nombre(dto.nombre())
            .descripcion(dto.descripcion())
            .tipo(dto.tipo())
            .icono(dto.icono())
            .imagenNavbar(dto.imagenNavbar())
            .build();
    }

    // Consultar todas las categorías: PÚBLICO
    @Operation(summary = "Consultar todas las categorías")
    @GetMapping("/categorias")
    public ResponseEntity<List<CategoriaResponseDTO>> findAllcategoria() {

        List<CategoriaResponseDTO> categorias = repo.findAll()
            .stream()
            .map(this::convertirDTO)
            .toList();

        return ResponseEntity.ok(categorias);
    }

    // Registrar una categoría: SOLO ADMIN
    @Operation(summary = "Registrar una categoría")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/categoria")
    public ResponseEntity<CategoriaResponseDTO> addcategoria(
            @Valid @RequestBody CategoriaRequestDTO dto) {

        Department categoria = convertirEntidad(dto);
        Department guardada = repo.save(categoria);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirDTO(guardada));
    }

    // Asociar un producto con una categoría: SOLO ADMIN
    @Operation(summary = "Asociar un producto con una categoría")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/addProductoCategoria/{productId}/{categoriaId}")
    public ResponseEntity<CategoriaResponseDTO> addcategoria(
            @PathVariable String productId,
            @PathVariable String categoriaId) {

        var producto = repoProducto.findById(productId);
        var categoria = repo.findById(categoriaId);

        if (producto.isEmpty() || categoria.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        categoria.get().getProductos().add(producto.get());

        Department guardada = repo.save(categoria.get());

        return ResponseEntity.ok(convertirDTO(guardada));
    }

    // Consultar categorías relacionadas con un producto: PÚBLICO
    @Operation(summary = "Consultar categorías de un producto")
    @GetMapping("/categoria/producto/{productId}")
    public ResponseEntity<Set<CategoriaResponseDTO>> getDepartmentsByProduct(
            @PathVariable String productId) {

        var producto = repoProducto.findById(productId);

        if (producto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Set<CategoriaResponseDTO> categorias = producto.get()
            .getDeparments()
            .stream()
            .map(this::convertirDTO)
            .collect(Collectors.toSet());

        return ResponseEntity.ok(categorias);
    }

    // Consultar una categoría por ID: PÚBLICO
    @Operation(summary = "Consultar una categoría por ID")
    @GetMapping("/categoria/{id}")
    public ResponseEntity<CategoriaResponseDTO> getById(
            @PathVariable String id) {

        return repo.findById(id)
            .map(categoria -> ResponseEntity.ok(convertirDTO(categoria)))
            .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar una categoría: SOLO ADMIN
    @Operation(summary = "Actualizar una categoría")
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/categoria/{id}")
    public ResponseEntity<CategoriaResponseDTO> putDepartment(
            @PathVariable String id,
            @Valid @RequestBody CategoriaRequestDTO dto) {

        return repo.findById(id)
            .map(categoria -> {

                Department actualizada = Department.builder()
                    .id(categoria.getId())
                    .nombre(dto.nombre())
                    .descripcion(dto.descripcion())
                    .tipo(dto.tipo())
                    .icono(dto.icono())
                    .imagenNavbar(dto.imagenNavbar())
                    .productos(categoria.getProductos())
                    .build();

                Department guardada = repo.save(actualizada);

                return ResponseEntity.ok(convertirDTO(guardada));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar una categoría: SOLO ADMIN
    @Operation(summary = "Eliminar una categoría")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/categoria/{id}")
    public ResponseEntity<Void> deleteDeparment(
            @PathVariable String id) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
