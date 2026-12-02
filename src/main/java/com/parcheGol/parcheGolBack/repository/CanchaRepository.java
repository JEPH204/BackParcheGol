package com.parcheGol.parcheGolBack.repository;


import com.parcheGol.parcheGolBack.model.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CanchaRepository extends JpaRepository<Cancha, Long> {

    List<Cancha> findByCategoria(String categoria);

    List<Cancha> findByIdUsuarioAdmin(Long idUsuarioAdmin);
}

