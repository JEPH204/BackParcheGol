package com.parcheGol.parcheGolBack.dto;

import com.parcheGol.parcheGolBack.model.RolUsuario;
import com.parcheGol.parcheGolBack.model.Usuario;

import java.time.OffsetDateTime;

public record UsuarioResponse(
        Integer idUsuario,
        String nombreCompleto,
        String telefono,
        String correo,
        RolUsuario rol,
        OffsetDateTime fechaCreacion) {

    public static UsuarioResponse desde(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getIdUsuario(),
                usuario.getNombreCompleto(),
                usuario.getTelefono(),
                usuario.getCorreo(),
                usuario.getRol(),
                usuario.getFechaCreacion());
    }
}
