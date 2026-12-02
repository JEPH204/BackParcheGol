package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.ReservaRequest;
import com.parcheGol.parcheGolBack.dto.ReservaResponse;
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

// Capa de servicio con las reglas de negocio para gestionar reservas
@Service
public class ReservaService {

    private final ReservaRepository reservaRepository; // Acceso a tabla reservas
    private final UsuarioRepository usuarioRepository; // Acceso a tabla usuarios
    private final CanchaRepository canchaRepository; // Acceso a tabla canchas

    // Inyección de dependencias por constructor
    public ReservaService(ReservaRepository reservaRepository,
                          UsuarioRepository usuarioRepository,
                          CanchaRepository canchaRepository) {
        this.reservaRepository = reservaRepository;
        this.usuarioRepository = usuarioRepository;
        this.canchaRepository = canchaRepository;
    }

    // Crea una nueva reserva validando disponibilidad y calculando el costo
    public ReservaResponse crearReserva(ReservaRequest request) {
        // Verifica que el usuario exista en la BD
        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado con ID: " + request.idUsuario()));

        // Verifica que la cancha exista en la BD
        Cancha cancha = canchaRepository.findById(request.idCancha())
                .orElseThrow(() -> new RecursoNoEncontradoException("Cancha no encontrada con ID: " + request.idCancha()));

        // Valida que la hora de inicio esté dentro del horario de la cancha
        if (request.horaInicio().isBefore(cancha.getHoraApertura()) || !request.horaInicio().isBefore(cancha.getHoraCierre())) {
            throw new IllegalArgumentException("La hora de inicio está fuera del horario de la cancha");
        }

        // Valida que la cancha no esté ocupada en esa misma fecha y hora (excluyendo canceladas)
        boolean ocupada = reservaRepository.existsByCanchaIdCanchaAndFechaReservaAndHoraInicioAndEstadoReservaNot(
                request.idCancha(),
                request.fechaReserva(),
                request.horaInicio(),
                EstadoReserva.CANCELADA
        );
        if (ocupada) {
            throw new IllegalArgumentException("La cancha ya está reservada en esa fecha y hora");
        }

        // Calcula el costo total multiplicando el precio por hora por la duración
        BigDecimal costoTotal = cancha.getPrecioPorHora().multiply(BigDecimal.valueOf(request.duracion()));

        // Construye la entidad Reserva con los datos validados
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

        // Guarda en PostgreSQL y convierte la respuesta a DTO
        Reserva guardada = reservaRepository.save(nuevaReserva);
        return ReservaResponse.desde(guardada);
    }

    // Lista todas las reservas registradas
    public List<ReservaResponse> listarTodas() {
        return reservaRepository.findAll()
                .stream()
                .map(ReservaResponse::desde) // Convierte cada entidad a DTO
                .toList();
    }

    // Busca una reserva por su código (ID)
    public ReservaResponse obtenerPorId(Integer codigoReserva) {
        Reserva reserva = reservaRepository.findById(codigoReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con código: " + codigoReserva));
        return ReservaResponse.desde(reserva);
    }

    // Lista el historial de reservas de un usuario específico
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

    // Actualiza el estado de una reserva (ej. ANTICIPO_PAGADO, PAGO_COMPLETO, CANCELADA)
    public ReservaResponse actualizarEstado(Integer codigoReserva, EstadoReserva nuevoEstado) {
        Reserva reserva = reservaRepository.findById(codigoReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada con código: " + codigoReserva));

        // Impide modificar una reserva que ya fue cancelada
        if (reserva.getEstadoReserva() == EstadoReserva.CANCELADA) {
            throw new IllegalArgumentException("No se puede cambiar el estado de una reserva cancelada");
        }

        reserva.setEstadoReserva(nuevoEstado); // Asigna el nuevo estado
        Reserva actualizada = reservaRepository.save(reserva);
        return ReservaResponse.desde(actualizada);
    }

    // Cancela una reserva cambiando su estado a CANCELADA
    public ReservaResponse cancelarReserva(Integer codigoReserva) {
        return actualizarEstado(codigoReserva, EstadoReserva.CANCELADA);
    }
}