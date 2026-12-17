package com.iutepal.biblioteca.controller;

import com.iutepal.biblioteca.dto.ResumenResponse;
import com.iutepal.biblioteca.service.MaterialService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reportes")
public class ReporteController {

    private final MaterialService materialService;

    public ReporteController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @GetMapping("/resumen")
    public ResponseEntity<ResumenResponse> resumen() {
        return ResponseEntity.ok(materialService.resumen());
    }
}
