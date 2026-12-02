package com.parcheGol.parcheGolBack.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;

// Datos que llegan desde el cliente para crear una reserva
public record ReservaRequest(
        @NotNull(message = "El idUsuario es obligatorio")
        Integer idUsuario, // ID del usuario que reserva

        @NotNull(message = "El idCancha es obligatorio")
        Integer idCancha, // ID de la cancha elegida

        @NotBlank(message = "El nombreUsuario es obligatorio")
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
        String nombreUsuario, // Nombre de contacto para la reserva

        @NotBlank(message = "El telefono es obligatorio")
        @Size(max = 20, message = "El teléfono no puede superar los 20 caracteres")
        String telefono, // Teléfono de contacto

        @NotNull(message = "La fechaReserva es obligatoria")
        @FutureOrPresent(message = "La fecha de reserva no puede ser en el pasado")
        LocalDate fechaReserva, // Día de la reserva

        @NotNull(message = "La horaInicio es obligatoria")
        LocalTime horaInicio, // Hora de inicio

        @NotNull(message = "La duracion es obligatoria")
        @Min(value = 1, message = "La duración mínima es 1 hora")
        @Max(value = 8, message = "La duración máxima es 8 horas")
        Integer duracion // Cantidad de horas
) {
}