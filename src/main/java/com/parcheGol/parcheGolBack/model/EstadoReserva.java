package com.parcheGol.parcheGolBack.model;

// Enumeración (Enum) que restringe los valores posibles de estado_reserva
// para evitar que se guarden textos inválidos o con errores de ortografía.
public enum EstadoReserva {
    PENDIENTE_ANTICIPO, // Estado inicial cuando se crea la reserva y aún no hay pago
    ANTICIPO_PAGADO,    // Cuando el usuario ya abonó el anticipo de la cancha
    PAGO_COMPLETO,      // Cuando se liquidó el 100% del valor de la reserva
    CANCELADA           // Cuando la reserva fue anulada (libera el horario para otros)
}
