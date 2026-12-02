package com.parcheGol.parcheGolBack.repository;

import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

// JpaRepository<Reserva, Integer> conecta la entidad Reserva con su llave primaria Integer (codigo_reserva)
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {

    // Trae el historial de reservas de un usuario específico
    List<Reserva> findByUsuarioIdUsuario(Integer idUsuario);

    // Trae todas las reservas de una cancha en una fecha puntual (para revisar disponibilidad)
    List<Reserva> findByCanchaIdCanchaAndFechaReserva(Integer idCancha, LocalDate fechaReserva);

    // Filtra reservas por su estado (PENDIENTE_ANTICIPO, ANTICIPO_PAGADO, PAGO_COMPLETO o CANCELADA)
    List<Reserva> findByEstadoReserva(EstadoReserva estadoReserva);

    // Verifica si ya existe una reserva activa (que NO esté CANCELADA) en esa misma cancha, fecha y hora
    boolean existsByCanchaIdCanchaAndFechaReservaAndHoraInicioAndEstadoReservaNot(
            Integer idCancha,
            LocalDate fechaReserva,
            LocalTime horaInicio,
            EstadoReserva estadoExcluido
    );
}