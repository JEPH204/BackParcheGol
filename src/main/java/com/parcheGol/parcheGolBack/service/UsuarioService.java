package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.UsuarioRequest;
import com.parcheGol.parcheGolBack.exception.BadRequestException;
import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario buscarPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    public Usuario crear(UsuarioRequest request) {
        String correo = request.correo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreo(correo)) {
            throw new BadRequestException("Ya existe un usuario con el correo " + correo);
        }

        return usuarioRepository.save(request.aEntidad());
    }

    public Usuario actualizar(Integer id, UsuarioRequest request) {
        Usuario usuario = buscarPorId(id);
        String correo = request.correo().trim().toLowerCase();

        if (usuarioRepository.existsByCorreoAndIdUsuarioNot(correo, id)) {
            throw new BadRequestException("Ya existe un usuario con el correo " + correo);
        }

        usuario.setNombreCompleto(request.nombreCompleto().trim());
        usuario.setTelefono(request.telefono().trim());
        usuario.setCorreo(correo);
        usuario.setContrasena(request.contrasena());

        if (request.rol() != null) {
            usuario.setRol(request.rol());
        }

        return usuarioRepository.save(usuario);
    }

    public void eliminar(Integer id) {
        if (!usuarioRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("No existe el usuario con id " + id);
        }
        usuarioRepository.deleteById(id);
    }
}
