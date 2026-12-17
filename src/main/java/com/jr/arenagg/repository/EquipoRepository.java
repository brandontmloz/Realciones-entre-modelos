package com.jr.arenagg.repository;

import com.jr.arenagg.model.Equipo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipoRepository extends JpaRepository<Equipo, Integer> {

    // ¿Ya hay OTRO equipo (distinto al que se guarda) con este entrenador?
    boolean existsByEntrenadorIdAndIdNot(int entrenadorId, int id);
}
