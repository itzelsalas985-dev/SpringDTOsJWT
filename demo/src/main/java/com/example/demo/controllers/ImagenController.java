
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

import com.example.demo.dto.ImagenRequestDTO;
import com.example.demo.dto.ImagenResponseDTO;
import com.example.demo.model.Image;
import com.example.demo.repo.imagenRepo;
import com.example.demo.repo.productoRepo;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;

@RestController
public class ImagenController {

    @Autowired
    imagenRepo repo;

    @Autowired
    productoRepo repoProducto;

    // Convertir entidad a DTO de respuesta
    private ImagenResponseDTO convertirDTO(Image imagen) {
        return new ImagenResponseDTO(
            imagen.getId(),
            imagen.getUrl(),
            imagen.getPrioridad(),
            imagen.getTamanio(),
            imagen.isResponsiva()
        );
    }

    // Convertir DTO a entidad
    private Image convertirEntidad(ImagenRequestDTO dto) {
        return Image.builder()
            .url(dto.url())
            .prioridad(dto.prioridad())
            .tamanio(dto.tamanio())
            .responsiva(dto.responsiva())
            .build();
    }

    // Consultar todas las imágenes: PÚBLICO
    @Operation(summary = "Consultar todas las imágenes")
    @GetMapping("/imagenes")
    public ResponseEntity<List<ImagenResponseDTO>> findAllimagenes() {

        List<ImagenResponseDTO> imagenes = repo.findAll()
            .stream()
            .map(this::convertirDTO)
            .toList();

        return ResponseEntity.ok(imagenes);
    }

    // Registrar una imagen: USER O ADMIN
    @Operation(summary = "Registrar una imagen")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/imagen")
    public ResponseEntity<ImagenResponseDTO> addimagen(
            @Valid @RequestBody ImagenRequestDTO dto) {

        Image imagen = convertirEntidad(dto);
        Image guardada = repo.save(imagen);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirDTO(guardada));
    }

    // Registrar una imagen asociada a un producto: USER O ADMIN
    @Operation(summary = "Registrar una imagen para un producto")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PostMapping("/imagen/{productId}")
    public ResponseEntity<ImagenResponseDTO> addimagen(
            @Valid @RequestBody ImagenRequestDTO dto,
            @PathVariable String productId) {

        var producto = repoProducto.findById(productId);

        if (producto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Image imagen = convertirEntidad(dto);
        imagen.setProducto(producto.get());

        Image guardada = repo.save(imagen);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(convertirDTO(guardada));
    }

    // Consultar imágenes de un producto: PÚBLICO
    @Operation(summary = "Consultar imágenes de un producto")
    @GetMapping("/imagenes/producto/{productId}")
    public ResponseEntity<Set<ImagenResponseDTO>> getImagensByProduct(
            @PathVariable String productId) {

        var producto = repoProducto.findById(productId);

        if (producto.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Set<ImagenResponseDTO> imagenes = producto.get()
            .getImagenes()
            .stream()
            .map(this::convertirDTO)
            .collect(Collectors.toSet());

        return ResponseEntity.ok(imagenes);
    }

    // Consultar una imagen por ID: PÚBLICO
    @Operation(summary = "Consultar una imagen por ID")
    @GetMapping("/imagen/{id}")
    public ResponseEntity<ImagenResponseDTO> getById(
            @PathVariable String id) {

        return repo.findById(id)
            .map(imagen -> ResponseEntity.ok(convertirDTO(imagen)))
            .orElse(ResponseEntity.notFound().build());
    }

    // Actualizar una imagen: USER O ADMIN
    @Operation(summary = "Actualizar una imagen")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @PutMapping("/imagen/{id}")
    public ResponseEntity<ImagenResponseDTO> putusuari(
            @PathVariable String id,
            @Valid @RequestBody ImagenRequestDTO dto) {

        return repo.findById(id)
            .map(imagen -> {

                Image actualizada = Image.builder()
                    .id(imagen.getId())
                    .url(dto.url())
                    .prioridad(dto.prioridad())
                    .tamanio(dto.tamanio())
                    .responsiva(dto.responsiva())
                    .producto(imagen.getProducto())
                    .build();

                Image guardada = repo.save(actualizada);

                return ResponseEntity.ok(convertirDTO(guardada));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    // Eliminar una imagen: USER O ADMIN
    @Operation(summary = "Eliminar una imagen")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @DeleteMapping("/imagen/{id}")
    public ResponseEntity<Void> deleteMailbox(
            @PathVariable String id) {

        if (!repo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repo.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}
