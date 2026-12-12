package com.parcheGol.parcheGolBack.dto;

import java.math.BigDecimal;
import java.time.LocalTime;

public record CanchaResponse(
        Long idCancha,
        String fotoCancha,
        String nombreCancha,
        String descripcion,
        String categoria,
        BigDecimal precio,
        LocalTime horaApertura,
        LocalTime horaCierre,
        Integer cantidadJugadores,
        String ubicacion,
        String enlaceUbicacion,
        Long idUsuarioAdmin,
        Boolean incluyeHidratacion,
        Boolean incluyePetos,
        Boolean incluyeBalones
) {
}