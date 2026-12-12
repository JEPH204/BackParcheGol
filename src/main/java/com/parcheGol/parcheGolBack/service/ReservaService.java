package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.ReservaRequest;
import com.parcheGol.parcheGolBack.dto.ReservaResponse;
import com.parcheGol.parcheGolBack.exception.AccesoDenegadoException;
import com.parcheGol.parcheGolBack.exception.BadRequestException;
import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.Cancha;
import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Reserva;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.repository.CanchaRepository;
import com.parcheGol.parcheGolBack.repository.PagoRepository;
import com.parcheGol.parcheGolBack.repository.ReservaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// Lógica de negocio para crear, consultar y actualizar reservas.
// La identidad del usuario sale del token; aquí solo se valida la propiedad.
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final CanchaRepository canchaRepository;
    private final PagoRepository pagoRepository;

    public ReservaService(ReservaRepository reservaRepository,
                          CanchaRepository canchaRepository,
                          PagoRepository pagoRepository) {
        this.reservaRepository = reservaRepository;
        this.canchaRepository = canchaRepository;
        this.pagoRepository = pagoRepository;
    }

    // Crea una reserva a nombre del usuario autenticado.
    // Solo es posible si la cancha existe y está libre en ese horario.
    public ReservaResponse crearReserva(ReservaRequest request, Usuario usuario) {
        Cancha cancha = canchaRepository.findById(request.idCancha())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cancha no encontrada con ID: " + request.idCancha()));

        // Se trabaja en minutos para que sumar horas no "dé la vuelta" a medianoche
        int inicio = aMinutos(request.horaInicio());
        int fin = inicio + request.duracion() * 60;

        if (inicio < aMinutos(cancha.getHoraApertura()) || fin > aMinutos(cancha.getHoraCierre())) {
            throw new BadRequestException("La reserva está fuera del horario de la cancha");
        }

        // Hay cruce si la nueva empieza antes de que termine otra y termina después de que esa empiece
        boolean ocupada = reservaRepository
                .findByCanchaIdCanchaAndFechaReserva(request.idCancha(), request.fechaReserva())
                .stream()
                .filter(r -> r.getEstadoReserva() != EstadoReserva.CANCELADA)
                .anyMatch(r -> {
                    int otroInicio = aMinutos(r.getHoraInicio());
                    int otroFin = otroInicio + r.getDuracion() * 60;
                    return inicio < otroFin && fin > otroInicio;
                });
        if (ocupada) {
            throw new BadRequestException("La cancha ya está reservada en ese horario");
        }

        BigDecimal costoTotal = cancha.getPrecio().multiply(BigDecimal.valueOf(request.duracion()));

        Reserva nuevaReserva = new Reserva();
        nuevaReserva.setUsuario(usuario);
        nuevaReserva.setCancha(cancha);
        nuevaReserva.setNombreUsuario(request.nombreUsuario());
        nuevaReserva.setTelefono(request.telefono());
        nuevaReserva.setFechaReserva(request.fechaReserva());
        nuevaReserva.setHoraInicio(request.horaInicio());
        nuevaReserva.setDuracion(request.duracion());
        nuevaReserva.setCosto(costoTotal);
        nuevaReserva.setEstadoReserva(EstadoReserva.PENDIENTE_ANTICIPO);

        return ReservaResponse.desde(reservaRepository.save(nuevaReserva));
    }

    // El admin ve todas; el usuario solo las suyas.
    public List<ReservaResponse> listar(Usuario actual, boolean admin) {
        List<Reserva> reservas = admin
                ? reservaRepository.findAll()
                : reservaRepository.findByUsuarioIdUsuario(actual.getIdUsuario());

        return reservas.stream()
                .map(ReservaResponse::desde)
                .toList();
    }

    public ReservaResponse obtenerPorId(Integer codigoReserva, Usuario actual, boolean admin) {
        Reserva reserva = buscarReserva(codigoReserva);
        verificarPropietario(reserva, actual, admin);
        return ReservaResponse.desde(reserva);
    }

    public List<ReservaResponse> listarPorUsuario(Integer idUsuario, Usuario actual, boolean admin) {
        if (!admin && !idUsuario.equals(actual.getIdUsuario())) {
            throw new AccesoDenegadoException("Solo puedes consultar tus propias reservas");
        }

        return reservaRepository.findByUsuarioIdUsuario(idUsuario)
                .stream()
                .map(ReservaResponse::desde)
                .toList();
    }

    // Listado de reservas de una cancha en una fecha. Reservado al admin.
    public List<ReservaResponse> listarPorCanchaYFecha(Long idCancha, LocalDate fecha) {
        return reservaRepository.findByCanchaIdCanchaAndFechaReserva(idCancha, fecha)
                .stream()
                .map(ReservaResponse::desde)
                .toList();
    }

    // Solo el admin puede mover el estado (por ejemplo, confirmar anticipo o pago).
    public ReservaResponse actualizarEstado(Integer codigoReserva, EstadoReserva nuevoEstado, boolean admin) {
        if (!admin) {
            throw new AccesoDenegadoException("Solo un administrador puede cambiar el estado de una reserva");
        }

        Reserva reserva = buscarReserva(codigoReserva);

        if (reserva.getEstadoReserva() == EstadoReserva.CANCELADA) {
            throw new BadRequestException("No se puede cambiar el estado de una reserva cancelada");
        }

        reserva.setEstadoReserva(nuevoEstado);
        return ReservaResponse.desde(reservaRepository.save(reserva));
    }

    // El dueño de la reserva o un admin pueden cancelarla.
    public ReservaResponse cancelarReserva(Integer codigoReserva, Usuario actual, boolean admin) {
        Reserva reserva = buscarReserva(codigoReserva);
        verificarPropietario(reserva, actual, admin);

        if (reserva.getEstadoReserva() == EstadoReserva.CANCELADA) {
            throw new BadRequestException("La reserva ya está cancelada");
        }

        reserva.setEstadoReserva(EstadoReserva.CANCELADA);
        return ReservaResponse.desde(reservaRepository.save(reserva));
    }

    // Solo el admin puede eliminar, y únicamente si no hay pagos registrados.
    public void eliminar(Integer codigoReserva) {
        Reserva reserva = buscarReserva(codigoReserva);

        if (pagoRepository.existsByReservaCodigoReserva(codigoReserva)) {
            throw new BadRequestException("No se puede eliminar una reserva que tiene pagos registrados");
        }

        reservaRepository.delete(reserva);
    }

    private int aMinutos(LocalTime hora) {
        return hora.getHour() * 60 + hora.getMinute();
    }

    private Reserva buscarReserva(Integer codigoReserva) {
        return reservaRepository.findById(codigoReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Reserva no encontrada con código: " + codigoReserva));
    }

    private void verificarPropietario(Reserva reserva, Usuario actual, boolean admin) {
        if (!admin && !reserva.getUsuario().getIdUsuario().equals(actual.getIdUsuario())) {
            throw new AccesoDenegadoException("No puedes acceder a una reserva que no te pertenece");
        }
    }
}