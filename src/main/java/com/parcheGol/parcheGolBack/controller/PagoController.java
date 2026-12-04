package com.parcheGol.parcheGolBack.controller;

import com.parcheGol.parcheGolBack.dto.PagoRequest;
import com.parcheGol.parcheGolBack.dto.PagoResponse;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.service.PagoService;
import com.parcheGol.parcheGolBack.service.SesionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;
    private final SesionService sesionService;

    public PagoController(PagoService pagoService, SesionService sesionService) {
        this.pagoService = pagoService;
        this.sesionService = sesionService;
    }

    // GET /api/pagos -> Solo los pagos del usuario autenticado.
    @GetMapping
    public ResponseEntity<List<PagoResponse>> obtenerTodosLosPagos(@AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        return ResponseEntity.ok(pagoService.listarPagosDelUsuario(actual.getIdUsuario()));
    }

    // GET /api/pagos/reserva/{codigo} -> Solo si la reserva es del usuario.
    @GetMapping("/reserva/{codigo}")
    public ResponseEntity<List<PagoResponse>> obtenerPagosPorReserva(@PathVariable Integer codigo,
                                                                     @AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        return ResponseEntity.ok(pagoService.listarPagosPorReserva(codigo, actual));
    }

    // POST /api/pagos -> Solo el dueño de la reserva puede pagarla.
    @PostMapping
    public ResponseEntity<PagoResponse> crearPago(@RequestBody PagoRequest request,
                                                  @AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        PagoResponse pagoCreado = pagoService.registrarPago(request, actual);
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoCreado);
    }
}
