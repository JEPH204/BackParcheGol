package com.parcheGol.parcheGolBack.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservas") // Tabla principal de tu módulo
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Genera el serial autoincremental (1, 2, 3...)
    @Column(name = "codigo_reserva") // Llave primaria
    private Integer codigoReserva;

    @Column(name = "nombre_usuario", nullable = false, length = 100) // character varying(100) NOT NULL
    private String nombreUsuario;

    @Column(name = "telefono", nullable = false, length = 20) // character varying(20) NOT NULL
    private String telefono;

    @Column(name = "fecha_reserva", nullable = false) // Tipo 'date' en PostgreSQL
    private LocalDate fechaReserva;

    @Column(name = "hora_inicio", nullable = false) // Tipo 'time without time zone' en PostgreSQL
    private LocalTime horaInicio;

    @Column(name = "duracion", nullable = false) // Tipo 'integer' (cantidad de horas reservadas)
    private Integer duracion;

    @Column(name = "costo", nullable = false, precision = 10, scale = 2) // Tipo numeric(10,2)
    private BigDecimal costo;

    @Enumerated(EnumType.STRING) // Guarda el nombre del Enum en texto (ej. "PENDIENTE_ANTICIPO") y no un número
    @Column(name = "estado_reserva", nullable = false, length = 30) // character varying(30)
    private EstadoReserva estadoReserva;

    // Relación Muchos a Uno: Muchas reservas pueden pertenecer a una misma cancha
    @ManyToOne(fetch = FetchType.LAZY) // LAZY evita cargar toda la cancha de la BD si no se pide explícitamente
    @JoinColumn(name = "id_cancha", nullable = false) // Crea la columna Llave Foránea (FK) 'id_cancha'
    private Cancha cancha;

    // Relación Muchos a Uno: Muchas reservas pueden ser hechas por un mismo usuario
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false) // Crea la columna Llave Foránea (FK) 'id_usuario'
    private Usuario usuario;

    // Constructor vacío requerido por JPA
    public Reserva() {
    }

    // Método del ciclo de vida de JPA: se ejecuta automáticamente justo antes de insertar (INSERT) en la BD
    @PrePersist
    public void asignarEstadoInicial() {
        if (this.estadoReserva == null) {
            this.estadoReserva = EstadoReserva.PENDIENTE_ANTICIPO;
        }
    }

    // --- Getters y Setters ---

    public Integer getCodigoReserva() {
        return codigoReserva;
    }

    public void setCodigoReserva(Integer codigoReserva) {
        this.codigoReserva = codigoReserva;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDate getFechaReserva() {
        return fechaReserva;
    }

    public void setFechaReserva(LocalDate fechaReserva) {
        this.fechaReserva = fechaReserva;
    }

    public LocalTime getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(LocalTime horaInicio) {
        this.horaInicio = horaInicio;
    }

    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }

    public BigDecimal getCosto() {
        return costo;
    }

    public void setCosto(BigDecimal costo) {
        this.costo = costo;
    }

    public EstadoReserva getEstadoReserva() {
        return estadoReserva;
    }

    public void setEstadoReserva(EstadoReserva estadoReserva) {
        this.estadoReserva = estadoReserva;
    }

    public Cancha getCancha() {
        return cancha;
    }

    public void setCancha(Cancha cancha) {
        this.cancha = cancha;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
