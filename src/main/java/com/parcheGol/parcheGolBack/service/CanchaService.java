package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.CanchaRequest;
import com.parcheGol.parcheGolBack.dto.CanchaResponse;
import com.parcheGol.parcheGolBack.exception.BadRequestException;
import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.Cancha;
import com.parcheGol.parcheGolBack.model.RolUsuario;
import com.parcheGol.parcheGolBack.model.Usuario;
import com.parcheGol.parcheGolBack.repository.CanchaRepository;
import com.parcheGol.parcheGolBack.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CanchaService {

    private final CanchaRepository canchaRepository;
    private final UsuarioRepository usuarioRepository;

    public CanchaService(CanchaRepository canchaRepository, UsuarioRepository usuarioRepository) {
        this.canchaRepository = canchaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<CanchaResponse> listarPorcategoria(String categoria) {
        return canchaRepository.findByCategoria(categoria)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public List<CanchaResponse> listar() {
        return canchaRepository.findAll()
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public List<CanchaResponse> listarPorAdmin(Long idUsuarioAdmin) {
        return canchaRepository.findByIdUsuarioAdmin(idUsuarioAdmin)
                .stream()
                .map(this::convertirAResponse)
                .toList();
    }

    public CanchaResponse buscarPorId(Long idCancha) {
        return canchaRepository.findById(idCancha)
                .map(this::convertirAResponse)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cancha no encontrada con el ID: " + idCancha
                ));
    }

    public CanchaResponse crear(CanchaRequest request) {
        validarDatosCancha(request);

        Cancha cancha = new Cancha();
        cancha.setFotoCancha(request.fotoCancha());
        cancha.setNombreCancha(request.nombreCancha().trim());
        cancha.setDescripcion(request.descripcion());
        cancha.setCategoria(request.categoria().trim());
        cancha.setPrecio(request.precio());
        cancha.setHoraApertura(request.horaApertura());
        cancha.setHoraCierre(request.horaCierre());
        cancha.setCantidadJugadores(request.cantidadJugadores());
        cancha.setUbicacion(request.ubicacion().trim());
        cancha.setEnlaceUbicacion(request.enlaceUbicacion());
        cancha.setIdUsuarioAdmin(request.idUsuarioAdmin());

        Cancha canchaGuardada = canchaRepository.save(cancha);
        return convertirAResponse(canchaGuardada);
    }

    public CanchaResponse actualizar(Long idCancha, CanchaRequest request) {
        Cancha canchaExistente = canchaRepository.findById(idCancha)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cancha no encontrada con el ID: " + idCancha
                ));

        validarDatosCancha(request);

        canchaExistente.setFotoCancha(request.fotoCancha());
        canchaExistente.setNombreCancha(request.nombreCancha().trim());
        canchaExistente.setDescripcion(request.descripcion());
        canchaExistente.setCategoria(request.categoria().trim());
        canchaExistente.setPrecio(request.precio());
        canchaExistente.setHoraApertura(request.horaApertura());
        canchaExistente.setHoraCierre(request.horaCierre());
        canchaExistente.setCantidadJugadores(request.cantidadJugadores());
        canchaExistente.setUbicacion(request.ubicacion().trim());
        canchaExistente.setEnlaceUbicacion(request.enlaceUbicacion());
        canchaExistente.setIdUsuarioAdmin(request.idUsuarioAdmin());

        Cancha canchaActualizada = canchaRepository.save(canchaExistente);
        return convertirAResponse(canchaActualizada);
    }

    public void eliminar(Long idCancha) {
        Cancha canchaExistente = canchaRepository.findById(idCancha)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Cancha no encontrada con el ID: " + idCancha
                ));

        canchaRepository.delete(canchaExistente);
    }

    private void validarDatosCancha(CanchaRequest request) {
        // 1. Validar que el usuario administrador exista y tenga rol admin
        Usuario usuario = usuarioRepository.findById(request.idUsuarioAdmin().intValue())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario administrador con id " + request.idUsuarioAdmin()
                ));

        if (usuario.getRol() != RolUsuario.admin) {
            throw new BadRequestException("El usuario con id " + request.idUsuarioAdmin() + " no tiene rol de administrador");
        }

        // 2. Validar coherencia de horarios
        if (!request.horaCierre().isAfter(request.horaApertura())) {
            throw new BadRequestException("La hora de cierre debe ser posterior a la hora de apertura");
        }
    }

    private CanchaResponse convertirAResponse(Cancha cancha) {
        return new CanchaResponse(
                cancha.getIdCancha(),
                cancha.getFotoCancha(),
                cancha.getNombreCancha(),
                cancha.getDescripcion(),
                cancha.getCategoria(),
                cancha.getPrecio(),
                cancha.getHoraApertura(),
                cancha.getHoraCierre(),
                cancha.getCantidadJugadores(),
                cancha.getUbicacion(),
                cancha.getEnlaceUbicacion(),
                cancha.getIdUsuarioAdmin()
        );
    }
}

