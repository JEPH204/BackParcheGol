package com.parcheGol.parcheGolBack.dto;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoResponse (Integer idPago, Integer codigoReserva, Boolean estadoPago, String tipoPago,  BigDecimal monto, String metodoPago, LocalDateTime fechaPago) {

}
