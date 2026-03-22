package com.unimagdalena.reservas.repository;

import com.unimagdalena.reservas.domain.entity.Equipamiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipamientoRepository extends JpaRepository<com.unimagdalena.reservas.domain.entity.Equipamiento, Long> {

    List<Equipamiento> findByEspacioId(Long espacioId);
}
