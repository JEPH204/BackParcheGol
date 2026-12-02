package com.parcheGol.parcheGolBack.dto;

import com.parcheGol.parcheGolBack.model.EstadoReserva;
import com.parcheGol.parcheGolBack.model.Reserva;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

// Datos que devuelve el backend como respuesta JSON
public record ReservaResponse(
        Integer codigoReserva, // ID de la reserva
        Integer idUsuario, // ID del usuario
        Integer idCancha, // ID de la cancha
        String nombreCancha, // Nombre de la cancha
        String nombreUsuario, // Nombre registrado
        String telefono, // Telefono registrado
        LocalDate fechaReserva, // Fecha reservada
        LocalTime horaInicio, // Hora de inicio
        Integer duracion, // Duracion en horas
        BigDecimal costo, // Costo total calculado
        EstadoReserva estadoReserva // Estado actual de la reserva
) {

    // Convierte una entidad Reserva a ReservaResponse
    public static ReservaResponse desde(Reserva reserva) {

        // Si la reserva tiene un Usuario asignado, saca su ID, si llega a ser null se deja null
        Integer idUsuario = reserva.getUsuario() != null ? reserva.getUsuario().getIdUsuario() : null;

        // Si tiene una Cancha asignada, saca su ID, si no, deja null
        Integer idCancha = reserva.getCancha() != null ? reserva.getCancha().getIdCancha() : null;

        // Saca el nombre de la cancha asignada para que el cliente sepa cual cancha tiene su reserva
        String nombreCancha = reserva.getCancha() != null ? reserva.getCancha().getNombreCancha() : null;

        // Crea y retorna la nueva instancia de ReservaResponse con todos los datos
        return new ReservaResponse(
                reserva.getCodigoReserva(),
                idUsuario,
                idCancha,
                nombreCancha,
                reserva.getNombreUsuario(),
                reserva.getTelefono(),
                reserva.getFechaReserva(),
                reserva.getHoraInicio(),
                reserva.getDuracion(),
                reserva.getCosto(),
                reserva.getEstadoReserva()
        );
    }
}