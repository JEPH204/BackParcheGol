package com.parcheGol.parcheGolBack.controller;

import com.parcheGol.parcheGolBack.dto.ReservaRequest;
import com.parcheGol.parcheGolBack.dto.ReservaResponse;
import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

// Controlador REST que expone los endpoints de reservas bajo /api/reservas
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    // Inyección del servicio por constructor
    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // POST /api/reservas -> Crea una nueva reserva y devuelve HTTP 201
    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody ReservaRequest request) {
        ReservaResponse creada = reservaService.crearReserva(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    // GET /api/reservas -> Lista todas las reservas
    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listarTodas() {
        return ResponseEntity.ok(reservaService.listarTodas());
    }

    // GET /api/reservas/{id} -> Busca una reserva por su código
    @GetMapping("/{id}")
    public ResponseEntity<ReservaResponse> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(reservaService.obtenerPorId(id));
    }

    // GET /api/reservas/usuario/{idUsuario} -> Lista las reservas de un usuario
    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<ReservaResponse>> listarPorUsuario(@PathVariable Integer idUsuario) {
        return ResponseEntity.ok(reservaService.listarPorUsuario(idUsuario));
    }

    // GET /api/reservas/cancha/{idCancha}?fecha=2026-12-05 -> Lista reservas por cancha y fecha
    @GetMapping("/cancha/{idCancha}")
    public ResponseEntity<List<ReservaResponse>> listarPorCanchaYFecha(
            @PathVariable Integer idCancha,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(reservaService.listarPorCanchaYFecha(idCancha, fecha));
    }

    // PATCH /api/reservas/{id}/estado?estado=ANTICIPO_PAGADO -> Cambia el estado de una reserva
    @PatchMapping("/{id}/estado")
    public ResponseEntity<ReservaResponse> actualizarEstado(
            @PathVariable Integer id,
            @RequestParam EstadoReserva estado) {
        return ResponseEntity.ok(reservaService.actualizarEstado(id, estado));
    }

    // PATCH /api/reservas/{id}/cancelar -> Cancela una reserva
    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<ReservaResponse> cancelar(@PathVariable Integer id) {
        return ResponseEntity.ok(reservaService.cancelarReserva(id));
    }
}