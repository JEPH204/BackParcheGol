package com.parcheGol.parcheGolBack.controller;

import com.parcheGol.parcheGolBack.dto.ReservaRequest;
import com.parcheGol.parcheGolBack.dto.ReservaResponse;
import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.service.ReservaService;
import com.parcheGol.parcheGolBack.service.SesionService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Controlador REST que expone los endpoints de reservas bajo /api/reservas.
// El usuario dueño se resuelve siempre desde el JWT.
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;
    private final SesionService sesionService;

    public ReservaController(ReservaService reservaService, SesionService sesionService) {
        this.reservaService = reservaService;
        this.sesionService = sesionService;
    }

    // POST /api/reservas -> Solo rol usuario. La reserva queda a nombre del token.
    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        Usuario usuario = sesionService.usuario(jwt);
        ReservaResponse creada = reservaService.crearReserva(request, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // GET /api/reservas -> Admin ve todas; usuario solo las suyas.
    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar(@AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        return ResponseEntity.ok(reservaService.listar(actual, sesionService.esAdmin(jwt)));
    }

    // GET /api/reservas/{id} -> Admin cualquiera; usuario solo la propia.
    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> obtenerPorId(@PathVariable Integer id,
                                                        @AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        return ResponseEntity.ok(reservaService.obtenerPorId(id, actual, sesionService.esAdmin(jwt)));
    }

    // GET /api/reservas/usuario/{idUsuario} -> Admin cualquiera; usuario solo las suyas.
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<ReservaResponse>> listarPorUsuario(@PathVariable Integer idUsuario,
                                                                  @AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        return ResponseEntity.ok(reservaService.listarPorUsuario(idUsuario, actual, sesionService.esAdmin(jwt)));
    }

    // GET /api/reservas/cancha/{idCancha}?fecha=... -> Solo admin.
    @GetMapping("/cancha/{idCancha}")
    public ResponseEntity<List<ReservaResponse>> listarPorCanchaYFecha(
            @PathVariable Long idCancha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(reservaService.listarPorCanchaYFecha(idCancha, fecha));
    }

    // PATCH /api/reservas/{id}/estado?estado=... -> Solo admin.
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ReservaResponse> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam EstadoReserva estado,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(reservaService.actualizarEstado(id, estado, sesionService.esAdmin(jwt)));
    }

    // PATCH /api/reservas/{id}/cancelar -> Admin o dueño de la reserva.
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResponse> cancelar(@PathVariable Integer id,
                                                    @AuthenticationPrincipal Jwt jwt) {
        Usuario actual = sesionService.usuario(jwt);
        return ResponseEntity.ok(reservaService.cancelarReserva(id, actual, sesionService.esAdmin(jwt)));
    }

    // DELETE /api/reservas/{id} -> Solo admin y solo si no tiene pagos.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        reservaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
