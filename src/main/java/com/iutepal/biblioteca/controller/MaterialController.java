package com.iutepal.biblioteca.controller;

import com.iutepal.biblioteca.dto.MaterialRequest;
import com.iutepal.biblioteca.dto.MaterialResponse;
import com.iutepal.biblioteca.dto.PrestamoRequest;
import com.iutepal.biblioteca.dto.PrestamoResponse;
import com.iutepal.biblioteca.model.TipoMaterial;
import com.iutepal.biblioteca.service.MaterialService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/materiales")
public class MaterialController {

    private final MaterialService materialService;

    public MaterialController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping
    public ResponseEntity<List<MaterialResponse>> listar(
            @RequestParam(required = false) TipoMaterial tipo,
            @RequestParam(required = false) Integer desde,
            @RequestParam(required = false) Integer hasta,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean disponible) {
        List<MaterialResponse> materiales = materialService.listar(tipo, desde, hasta, q, disponible);
        return ResponseEntity.ok(materiales);
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<MaterialResponse> obtener(@PathVariable String codigo) {
        return ResponseEntity.ok(materialService.obtenerPorCodigo(codigo));
    }

    @PostMapping
    public ResponseEntity<MaterialResponse> crear(@Valid @RequestBody MaterialRequest request) {
        MaterialResponse creado = materialService.crear(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codigo}")
                .buildAndExpand(creado.codigo())
                .toUri();
        return ResponseEntity.created(location).body(creado);
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<MaterialResponse> actualizar(@PathVariable String codigo,
                                                       @Valid @RequestBody MaterialRequest request) {
        MaterialResponse actualizado = materialService.actualizar(codigo, request);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> eliminar(@PathVariable String codigo) {
        materialService.eliminar(codigo);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{codigo}/prestamo")
    public ResponseEntity<PrestamoResponse> prestar(@PathVariable String codigo,
                                                    @Valid @RequestBody PrestamoRequest request) {
        PrestamoResponse prestamo = materialService.prestar(codigo, request);
        return ResponseEntity.ok(prestamo);
    }

    @PostMapping("/{codigo}/devolucion")
    public ResponseEntity<PrestamoResponse> devolver(@PathVariable String codigo) {
        PrestamoResponse prestamo = materialService.devolver(codigo);
        return ResponseEntity.ok(prestamo);
    }
}
