package com.parcheGol.parcheGolBack.service;

import com.parcheGol.parcheGolBack.dto.CanchaRequest;
import com.parcheGol.parcheGolBack.dto.CanchaResponse;
import com.parcheGol.parcheGolBack.exception.BadRequestException;
import com.parcheGol.parcheGolBack.exception.RecursoNoEncontradoException;
import com.parcheGol.parcheGolBack.model.Cancha;
import com.parcheGol.parcheGolBack.repository.CanchaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CanchaService {

    private final CanchaRepository canchaRepository;

    public CanchaService(CanchaRepository canchaRepository) {
        this.canchaRepository = canchaRepository;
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

    // El admin dueño de la cancha se toma del token, no del cuerpo de la petición.
    public CanchaResponse crear(CanchaRequest request, Long idUsuarioAdmin) {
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
        cancha.setIdUsuarioAdmin(idUsuarioAdmin);
        cancha.setIncluyeHidratacion(request.incluyeHidratacion());
        cancha.setIncluyePetos(request.incluyePetos());
        cancha.setIncluyeBalones(request.incluyeBalones());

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
        canchaExistente.setIncluyeHidratacion(request.incluyeHidratacion());
        canchaExistente.setIncluyePetos(request.incluyePetos());
        canchaExistente.setIncluyeBalones(request.incluyeBalones());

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
                cancha.getIdUsuarioAdmin(),
                cancha.isIncluyeHidratacion(),
                cancha.isIncluyePetos(),
                cancha.isIncluyeBalones()
        );
    }
}