package com.parcheGol.parcheGolBack.repository;

import com.parcheGol.parcheGolBack.model.Cancha;
import org.springframework.data.jpa.repository.JpaRepository;

// Interfaz mínima para que ReservaService pueda consultar el precio y horario de la cancha
public interface CanchaRepository extends JpaRepository<Cancha, Integer> {
}