package com.parcheGol.parcheGolBack.dto;
import java.math.BigDecimal;

public record PagoRequest(Integer codigoReserva, Boolean estadoPago, String tipoPago, BigDecimal monto, String metodoPago) {

}
