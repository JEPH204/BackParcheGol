
package com.parcheGol.parcheGolBack.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "nombre_completo", length = 120)
    private String nombreCompleto;

    @Column(length = 25)
    private String telefono;

    @Column(length = 150, unique = true)
    private String correo;

    @Column(length = 255)
    private String contrasena;

    @Enumerated(EnumType.STRING)
<<<<<<< Updated upstream
    @Column(name = "rol", length = 20)
=======
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "rol", columnDefinition = "rolusuario")
>>>>>>> Stashed changes
    private RolUsuario rol = RolUsuario.usuario;

    @CreationTimestamp
    @Column(name = "fecha_creacion", updatable = false)
    private OffsetDateTime fechaCreacion;

    // Constructor vacío
    public Usuario() {
    }

    // Constructor parametrizado
    public Usuario(String nombreCompleto, String telefono,
                   String correo, String contrasena) {

        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
        this.contrasena = contrasena;
    }

    // Getters y setters

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }

    public OffsetDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
