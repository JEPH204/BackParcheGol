package com.parcheGol.parcheGolBack.controller;

import com.parcheGol.parcheGolBack.dto.CanchaRequest;
import com.parcheGol.parcheGolBack.dto.CanchaResponse;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.service.CanchaService;
import com.parcheGol.parcheGolBack.service.SesionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/canchas")
@CrossOrigin
public class CanchaController {

    private final CanchaService canchaService;
    private final SesionService sesionService;

    public CanchaController(CanchaService canchaService, SesionService sesionService) {
        this.canchaService = canchaService;
        this.sesionService = sesionService;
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

    // POST /api/canchas -> Solo admin. El dueño se toma del token.
    @PostMapping
    public ResponseEntity<CanchaResponse> crear(@Valid @RequestBody CanchaRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        Usuario admin = sesionService.usuario(jwt);
        CanchaResponse nuevaCancha = canchaService.crear(request, admin.getIdUsuario().longValue());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevaCancha);
    }

    // PUT /api/canchas/{id} -> Solo admin.
    @PutMapping("/{id}")
    public ResponseEntity<CanchaResponse> actualizar(@PathVariable Long id,
                                                     @Valid @RequestBody CanchaRequest request) {
        return ResponseEntity.ok(canchaService.actualizar(id, request));
    }

    // DELETE /api/canchas/{id} -> Solo admin.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        canchaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
