package com.parcheGol.parcheGolBack.model;


import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalTime;

@Entity
@Table(name="canchas")
public class Cancha {
    @Id()
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cancha")
    private  Long idCancha;

    @Column(name = "foto_cancha", columnDefinition = "text")
    private String fotoCancha;

    @Column(name = "nombre_cancha", length = 120)
    private String nombreCancha;

    @Column(name = "descripcion", columnDefinition = "text")
    private String descripcion;

    @Column(name = "categoria",length = 60)
    private String categoria;

    @Column(name = "hora_apertura")
    private LocalTime horaApertura;

    @Column(name = "hora_cierre")
    private LocalTime horaCierre;

    @Column(name = "cantidad_jugadores")
    private Integer cantidadJugadores;

    @Column(name = "ubicacion", length = 200)
    private String ubicacion;

    @Column(name = "precio", precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "enlace_ubicacion", columnDefinition = "text")
    private String enlaceUbicacion;

    @Column(name = "id_usuario_admin")
    private Long idUsuarioAdmin;

    @Column(name = "incluye_hidratacion")
    private Boolean incluyeHidratacion;

    @Column(name = "incluye_petos")
    private Boolean incluyePetos;

    @Column(name = "incluye_balones")
    private Boolean incluyeBalones;

    public Cancha() {
    }

    public Long getIdCancha() {
        return idCancha;
    }

    public void setIdCancha(Long idCancha) {
        this.idCancha = idCancha;
    }

    public String getFotoCancha() {
        return fotoCancha;
    }

    public void setFotoCancha(String fotoCancha) {
        this.fotoCancha = fotoCancha;
    }

    public String getNombreCancha() {
        return nombreCancha;
    }

    public void setNombreCancha(String nombreCancha) {
        this.nombreCancha = nombreCancha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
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

    public Integer getCantidadJugadores() {
        return cantidadJugadores;
    }

    public void setCantidadJugadores(Integer cantidadJugadores) {
        this.cantidadJugadores = cantidadJugadores;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }

    public String getEnlaceUbicacion() {
        return enlaceUbicacion;
    }

    public void setEnlaceUbicacion(String enlaceUbicacion) {
        this.enlaceUbicacion = enlaceUbicacion;
    }

    public Long getIdUsuarioAdmin() {
        return idUsuarioAdmin;
    }

    public void setIdUsuarioAdmin(Long idUsuarioAdmin) {
        this.idUsuarioAdmin = idUsuarioAdmin;
    }

    public boolean isIncluyeHidratacion() {
        return Boolean.TRUE.equals(incluyeHidratacion);
    }

    public void setIncluyeHidratacion(Boolean incluyeHidratacion) {
        this.incluyeHidratacion = incluyeHidratacion;
    }

    public boolean isIncluyePetos() {
        return Boolean.TRUE.equals(incluyePetos);
    }

    public void setIncluyePetos(Boolean incluyePetos) {
        this.incluyePetos = incluyePetos;
    }

    public boolean isIncluyeBalones() {
        return Boolean.TRUE.equals(incluyeBalones);
    }

    public void setIncluyeBalones(Boolean incluyeBalones) {
        this.incluyeBalones = incluyeBalones;
    }
}