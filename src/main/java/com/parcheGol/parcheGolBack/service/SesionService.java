package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.RolUsuario;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.repository.UsuarioRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class SesionService {

    private final UsuarioRepository usuarioRepository;

    public SesionService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Usuario usuario(Jwt jwt) {
        String correo = jwt.getSubject();
        return usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe una cuenta con el correo " + correo));
    }

    public boolean esAdmin(Jwt jwt) {
        return RolUsuario.admin.name().equals(jwt.getClaimAsString("rol"));
    }
}
