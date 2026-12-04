package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.PagoRequest;
import com.parcheGol.parcheGolBack.dto.PagoResponse;
import com.parcheGol.parcheGolBack.exception.AccesoDenegadoException;
import com.parcheGol.parcheGolBack.exception.BadRequestException;
import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Pago;
import com.parcheGol.parcheGolBack.model.Reserva;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.repository.PagoRepository;
import com.parcheGol.parcheGolBack.repository.ReservaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

// Los pagos pertenecen al usuario dueño de la reserva.
@Service
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ReservaRepository reservaRepository;

    public PagoService(PagoRepository pagoRepository, ReservaRepository reservaRepository) {
        this.pagoRepository = pagoRepository;
        this.reservaRepository = reservaRepository;
    }

    // Solo los pagos de las reservas del usuario autenticado.
    public List<PagoResponse> listarPagosDelUsuario(Integer idUsuario) {
        return pagoRepository.findByReservaUsuarioIdUsuario(idUsuario)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public List<PagoResponse> listarPagosPorReserva(Integer codigoReserva, Usuario actual) {
        Reserva reserva = buscarReserva(codigoReserva);
        verificarPropietario(reserva, actual);

        return pagoRepository.findByReservaCodigoReserva(codigoReserva)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    @Transactional
    public PagoResponse registrarPago(PagoRequest request, Usuario actual) {
        if (request.codigoReserva() == null) {
            throw new BadRequestException("El código de reserva es obligatorio");
        }

        if (request.monto() == null || request.monto().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("El monto debe ser mayor a 0");
        }

        Reserva reserva = buscarReserva(request.codigoReserva());
        verificarPropietario(reserva, actual);

        if (reserva.getEstadoReserva() == EstadoReserva.CANCELADA) {
            throw new BadRequestException("No se puede pagar una reserva cancelada");
        }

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

    private Reserva buscarReserva(Integer codigoReserva) {
        return reservaRepository.findById(codigoReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una reserva con el código: " + codigoReserva));
    }

    private void verificarPropietario(Reserva reserva, Usuario actual) {
        if (!reserva.getUsuario().getIdUsuario().equals(actual.getIdUsuario())) {
            throw new AccesoDenegadoException("No puedes operar sobre una reserva que no te pertenece");
        }
    }

    private PagoResponse convertirAResponse(Pago pago) {
        return new PagoResponse(
                pago.getIdPago(),
                pago.getReserva().getCodigoReserva(),
                pago.getEstadoPago(),
                pago.getTipoPago(),
                pago.getMonto(),
                pago.getMetodoPago(),
                pago.getFechaPago()
        );
    }
}
