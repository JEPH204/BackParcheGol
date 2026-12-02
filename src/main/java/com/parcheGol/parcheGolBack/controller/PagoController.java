package com.parcheGol.parcheGolBack.controller;


import com.parcheGol.parcheGolBack.dto.PagoRequest;
import com.parcheGol.parcheGolBack.dto.PagoResponse;
import com.parcheGol.parcheGolBack.service.PagoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pagos")
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }
    @GetMapping
    public ResponseEntity<List<PagoResponse>> obtenerTodosLosPagos() {
        return ResponseEntity.ok(pagoService.listarTodosLosPagos());
    }

    @GetMapping("/reserva/{codigo}")
    public ResponseEntity<List<PagoResponse>> obtenerPagosPorReserva(@PathVariable Integer codigo) {
        return ResponseEntity.ok(pagoService.listarPagosPorReserva(codigo));
    }
    @PostMapping
    public ResponseEntity<PagoResponse> crearPago(@RequestBody PagoRequest request) {
        PagoResponse pagoCreado = pagoService.registrarPago(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(pagoCreado);
    }
}