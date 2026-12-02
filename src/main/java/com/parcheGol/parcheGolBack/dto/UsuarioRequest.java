package com.parcheGol.parcheGolBack.dto;

import com.parcheGol.parcheGolBack.model.RolUsuario;
import com.parcheGol.parcheGolBack.model.Usuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @NotBlank(message = "El nombre completo es obligatorio")
        @Size(max = 120, message = "El nombre completo no puede superar los 120 caracteres")
        String nombreCompleto,

        @NotBlank(message = "El teléfono es obligatorio")
        @Pattern(regexp = "^[0-9+()\\-\\s]{7,25}$", message = "El teléfono debe tener entre 7 y 25 caracteres válidos")
        String telefono,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        @Size(max = 150, message = "El correo no puede superar los 150 caracteres")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 255, message = "La contraseña debe tener entre 8 y 255 caracteres")
        String contrasena,

        RolUsuario rol) {

    public Usuario aEntidad() {
        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombreCompleto.trim());
        usuario.setTelefono(telefono.trim());
        usuario.setCorreo(correo.trim().toLowerCase());
        usuario.setContrasena(contrasena);
        if (rol != null) {
            usuario.setRol(rol);
        }
        return usuario;
    }
}
