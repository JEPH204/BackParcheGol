package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.PagoRequest;
import com.parcheGol.parcheGolBack.dto.PagoResponse;
import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Pago;
import com.parcheGol.parcheGolBack.model.Reserva;
import com.parcheGol.parcheGolBack.repository.PagoRepository;
import com.parcheGol.parcheGolBack.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;

    public PagoService(PagoRepository pagoRepository, ReservaRepository reservaRepository) {
        this.pagoRepository = pagoRepository;
        this.reservaRepository = reservaRepository;
    }

    public List<PagoResponse> listarTodosLosPagos() {
        return pagoRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public List<PagoResponse> listarPagosPorReserva(Integer codigoReserva) {
        return pagoRepository.findByReservaCodigoReserva(codigoReserva)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional
    public PagoResponse registrarPago(PagoRequest request) {
        if (request.codigoReserva() == null) {
            throw new IllegalArgumentException("El código de reserva es obligatorio");
        }

        if (request.monto() == null || request.monto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }

        Reserva reserva = reservaRepository.findById(request.codigoReserva())
                .orElseThrow(() -> new IllegalArgumentException("No existe una reserva con el código: " + request.codigoReserva()));

        Pago nuevoPago = new Pago();
        nuevoPago.setReserva(reserva);
        nuevoPago.setEstadoPago(request.estadoPago() != null ? request.estadoPago() : true);
        nuevoPago.setTipoPago(request.tipoPago());
        nuevoPago.setMonto(request.monto());
        nuevoPago.setMetodoPago(request.metodoPago());
        nuevoPago.setFechaPago(LocalDateTime.now());

        Pago pagoGuardado = pagoRepository.save(nuevoPago);

        if (Boolean.TRUE.equals(pagoGuardado.getEstadoPago())) {
            if (reserva.getCosto() != null && pagoGuardado.getMonto().compareTo(reserva.getCosto()) >= 0) {
                reserva.setEstadoReserva(EstadoReserva.PAGO_COMPLETO);
            } else {
                reserva.setEstadoReserva(EstadoReserva.ANTICIPO_PAGADO);
            }
            reservaRepository.save(reserva);
        }

        return convertirAResponse(pagoGuardado);
    }

    private PagoResponse convertirAResponse(Pago pago) {
        return new PagoResponse(pago.getIdPago(), pago.getReserva().getCodigoReserva(), pago.getEstadoPago(), pago.getTipoPago(), pago.getMonto(), pago.getMetodoPago(), pago.getFechaPago()
        );
    }
}


