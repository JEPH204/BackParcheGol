package com.parcheGol.parcheGolBack.repository;

import com.parcheGol.parcheGolBack.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    List<Pago> findByReservaCodigoReserva(Integer codigoReserva);

    List<Pago> findByReservaUsuarioIdUsuario(Integer idUsuario);

    boolean existsByReservaCodigoReserva(Integer codigoReserva);
}
