package com.parcheGol.parcheGolBack.controller;

import com.parcheGol.parcheGolBack.dto.UsuarioResponse;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.service.SesionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@Tag(name = "Cuentas", description = "Consulta la cuenta dueña del token")
public class UsuarioController {

    private final SesionService sesionService;

    public UsuarioController(SesionService sesionService) {
        this.sesionService = sesionService;
    }

    @GetMapping("/yo")
    @Operation(summary = "Devuelve la cuenta dueña del token")
    public ResponseEntity<UsuarioResponse> yo(@AuthenticationPrincipal Jwt token) {
        Usuario usuario = sesionService.usuario(token);
        return ResponseEntity.ok(UsuarioResponse.desde(usuario));
    }
}
