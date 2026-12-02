package com.parcheGol.parcheGolBack.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name = "canchas")
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // serial en PostgreSQL
    @Column(name = "id_cancha")
    private Integer idCancha;

    @Column(name = "nombre_cancha", length = 120)
    private String nombreCancha;

    @Column(name = "hora_apertura")
    private LocalTime horaApertura; // Mapea el tipo 'time without time zone'

    @Column(name = "hora_cierre")
    private LocalTime horaCierre;

    @Column(name = "precio", precision = 12, scale = 2) // Mapea numeric(12,2)
    private BigDecimal precio;

    public Cancha() {
    }

    public Integer getIdCancha() {
        return idCancha;
    }

    public void setIdCancha(Integer idCancha) {
        this.idCancha = idCancha;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public void setNombreCancha(String nombreCancha) {
        this.nombreCancha = nombreCancha;
    }

    public LocalTime getHoraApertura() {
        return horaApertura;
    }

    public void setHoraApertura(LocalTime horaApertura) {
        this.horaApertura = horaApertura;
    }

    public LocalTime getHoraCierre() {
        return horaCierre;
    }

    public void setHoraCierre(LocalTime horaCierre) {
        this.horaCierre = horaCierre;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}