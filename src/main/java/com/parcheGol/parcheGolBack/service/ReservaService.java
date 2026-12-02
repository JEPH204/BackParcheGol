package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.ReservaRequest;
import com.parcheGol.parcheGolBack.dto.ReservaResponse;
import com.parcheGol.parcheGolBack.exception.BadRequestException;
import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.Cancha;
import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Reserva;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.repository.CanchaRepository;
import com.parcheGol.parcheGolBack.repository.ReservaRepository;
import com.parcheGol.parcheGolBack.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

// Lógica de negocio para crear, consultar y actualizar reservas
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final UsuarioRepository usuarioRepository;
    private final CanchaRepository canchaRepository;

    // Inyección de dependencias por constructor
    public ReservaService(ReservaRepository reservaRepository,
                          UsuarioRepository usuarioRepository,
                          CanchaRepository canchaRepository) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.canchaRepository = canchaRepository;
    }

    // Crea una reserva validando usuario, cancha, horario, disponibilidad y costo
    public ReservaResponse crearReserva(ReservaRequest request) {
        // Verifica que el usuario exista en la BD
        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + request.idUsuario()));

        // Verifica que la cancha exista en la BD
        Cancha cancha = canchaRepository.findById(request.idCancha())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cancha no encontrada con ID: " + request.idCancha()));

        // Valida que la hora de inicio esté dentro del horario de atención de la cancha
        if (request.horaInicio().isBefore(cancha.getHoraApertura()) || !request.horaInicio().isBefore(cancha.getHoraCierre())) {
            throw new BadRequestException("La hora de inicio está fuera del horario de la cancha");
        }

        // Valida que la cancha no esté ocupada en esa fecha y hora (ignorando canceladas)
        boolean ocupada = reservaRepository.existsByCanchaIdCanchaAndFechaReservaAndHoraInicioAndEstadoReservaNot(
                request.idCancha(),
                request.fechaReserva(),
                request.horaInicio(),
                EstadoReserva.CANCELADA
        );
        if (ocupada) {
            throw new BadRequestException("La cancha ya está reservada en esa fecha y hora");
        }

        // Calcula el costo total (precio por hora * duración) - Descomentar cuando Cancha tenga getPrecioPorHora()
        // BigDecimal costoTotal = cancha.getPrecioPorHora().multiply(BigDecimal.valueOf(request.duracion()));
        BigDecimal costoTotal = BigDecimal.valueOf(50000).multiply(BigDecimal.valueOf(request.duracion()));

        // Arma la entidad Reserva con los datos validados
        Reserva nuevaReserva = new Reserva();
        nuevaReserva.setUsuario(usuario);
        nuevaReserva.setCancha(cancha);
        nuevaReserva.setNombreUsuario(request.nombreUsuario());
        nuevaReserva.setTelefono(request.telefono());
        nuevaReserva.setFechaReserva(request.fechaReserva());
        nuevaReserva.setHoraInicio(request.horaInicio());
        nuevaReserva.setDuracion(request.duracion());
        nuevaReserva.setCosto(costoTotal);
        nuevaReserva.setEstadoReserva(EstadoReserva.PENDIENTE_ANTICIPO); // Estado inicial por defecto

        // Guarda en PostgreSQL y devuelve el DTO de respuesta
        Reserva guardada = reservaRepository.save(nuevaReserva);
        return ReservaResponse.desde(guardada);
    }

    // Lista todas las reservas registradas
    public List<ReservaResponse> listarTodas() {
        return reservaRepository.findAll()
                .stream()
                .map(ReservaResponse::desde)
                .toList();
    }

    // Busca una reserva por su código (ID)
    public ReservaResponse obtenerPorId(Integer codigoReserva) {
        Reserva reserva = reservaRepository.findById(codigoReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con código: " + codigoReserva));
        return ReservaResponse.desde(reserva);
    }

    // Lista las reservas de un usuario específico
    public List<ReservaResponse> listarPorUsuario(Integer idUsuario) {
        return reservaRepository.findByUsuarioIdUsuario(idUsuario)
                .stream()
                .map(ReservaResponse::desde)
                .toList();
    }

    // Lista las reservas de una cancha en una fecha puntual
    public List<ReservaResponse> listarPorCanchaYFecha(Integer idCancha, LocalDate fecha) {
        return reservaRepository.findByCanchaIdCanchaAndFechaReserva(idCancha, fecha)
                .stream()
                .map(ReservaResponse::desde)
                .toList();
    }

    // Actualiza el estado de una reserva
    public ReservaResponse actualizarEstado(Integer codigoReserva, EstadoReserva nuevoEstado) {
        Reserva reserva = reservaRepository.findById(codigoReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con código: " + codigoReserva));

        // Impide modificar una reserva ya cancelada
        if (reserva.getEstadoReserva() == EstadoReserva.CANCELADA) {
            throw new BadRequestException("No se puede cambiar el estado de una reserva cancelada");
        }

        reserva.setEstadoReserva(nuevoEstado);
        Reserva actualizada = reservaRepository.save(reserva);
        return ReservaResponse.desde(actualizada);
    }

    // Cancela una reserva cambiando su estado a CANCELADA
    public ReservaResponse cancelarReserva(Integer codigoReserva) {
        return actualizarEstado(codigoReserva, EstadoReserva.CANCELADA);
    }
}