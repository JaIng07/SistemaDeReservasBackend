package com.unimagdalena.reservas.repository;

import com.unimagdalena.reservas.domain.entity.Espacio;
import com.unimagdalena.reservas.domain.enums.EstadoReserva;
import com.unimagdalena.reservas.domain.enums.TipoEspacio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface EspacioRepository extends JpaRepository<Espacio, Long> {

    // Todos los espacios activos para el panel del administrador
    List<Espacio> findByEstaActivoTrue();

    /**
     Consulta de disponibilidad.
     Aplica filtros combinados y excluye:
     1. Espacios desactivados (estaActivo = false)
     2. Espacios con reserva APROBADA que se solape con el horario pedido

     Los parámetros de tipo y capacidad son opcionales: si son null, se ignoran.
     Solapamiento de horarios: dos reservas se solapan si horaInicio_A < horaFin_B
     Y horaFin_A > horaInicio_B (lógica de intervalos).
     */

    @Query("""
        SELECT e FROM Espacio e
        WHERE e.estaActivo = true
        AND (:tipo IS NULL OR e.tipo = :tipo)
        AND (:capacidadMin IS NULL OR e.capacidad >= :capacidadMin)
        AND (:capacidadMax IS NULL OR e.capacidad <= :capacidadMax)
        AND e.id NOT IN (
            SELECT r.espacio.id FROM Reserva r
            WHERE r.fecha = :fecha
            AND r.estado = :estadoAprobada
            AND r.horaInicio < :horaFin
            AND r.horaFin > :horaInicio
        )
    """)

    List<Espacio> findEspaciosDisponibles(
            @Param("tipo")          TipoEspacio tipo,
            @Param("fecha")         LocalDate fecha,
            @Param("horaInicio")    LocalTime horaInicio,
            @Param("horaFin")       LocalTime horaFin,
            @Param("capacidadMin")  Integer capacidadMin,
            @Param("capacidadMax")  Integer capacidadMax,
            @Param("estadoAprobada") EstadoReserva estadoAprobada
    );
}
