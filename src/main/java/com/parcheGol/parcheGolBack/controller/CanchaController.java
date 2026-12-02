package com.parcheGol.parcheGolBack.controller;



import com.parcheGol.parcheGolBack.dto.CanchaRequest;
import com.parcheGol.parcheGolBack.dto.CanchaResponse;
import com.parcheGol.parcheGolBack.service.CanchaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/canchas")
@CrossOrigin
public class CanchaController {

    private final CanchaService canchaService;

    public CanchaController(CanchaService canchaService) {
        this.canchaService = canchaService;
    }

    @GetMapping
    public ResponseEntity<List<CanchaResponse>> listar() {
        List<CanchaResponse> canchas = canchaService.listar();
        return ResponseEntity.ok(canchas);
    }

    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<CanchaResponse>> listarPorCategoria(@PathVariable String categoria) {
        List<CanchaResponse> cancha = canchaService.listarPorcategoria(categoria);
        return ResponseEntity.ok(cancha);
    }

    @GetMapping("/admin/{idUsuarioAdmin}")
    public ResponseEntity<List<CanchaResponse>> listarPorAdmin(@PathVariable Long idUsuarioAdmin) {
        List<CanchaResponse> cancha = canchaService.listarPorAdmin(idUsuarioAdmin);
        return ResponseEntity.ok(cancha);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CanchaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(canchaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CanchaResponse> crear(@Valid @RequestBody CanchaRequest request) {
        CanchaResponse nuevaCancha = canchaService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCancha);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CanchaResponse> actualizar(@PathVariable Long id, @Valid @RequestBody CanchaRequest request) {
        return ResponseEntity.ok(canchaService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        canchaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

