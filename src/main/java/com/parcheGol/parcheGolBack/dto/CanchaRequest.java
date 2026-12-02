package com.parcheGol.parcheGolBack.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalTime;

public record CanchaRequest(
        String fotoCancha,

        @NotBlank(message = "El nombre de la cancha es obligatorio")
        @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
        String nombreCancha,

        String descripcion,

        @NotBlank(message = "La categoría es obligatoria")
        @Size(max = 60, message = "La categoría no puede superar los 60 caracteres")
        String categoria,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a cero")
        BigDecimal precio,

        @NotNull(message = "La hora de apertura es obligatoria")
        LocalTime horaApertura,

        @NotNull(message = "La hora de cierre es obligatoria")
        LocalTime horaCierre,

        @NotNull(message = "La cantidad de jugadores es obligatoria")
        @Min(value = 2, message = "Debe permitir al menos 2 jugadores")
        Integer cantidadJugadores,

        @NotBlank(message = "La ubicación es obligatoria")
        @Size(max = 200, message = "La ubicación no puede superar los 200 caracteres")
        String ubicacion,

        String enlaceUbicacion,

        @NotNull(message = "El ID del usuario administrador es obligatorio")
        Long idUsuarioAdmin
) {
}


