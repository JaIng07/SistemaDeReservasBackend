package com.unimagdalena.reservas.repository;

import com.unimagdalena.reservas.domain.entity.Reserva;
import com.unimagdalena.reservas.domain.entity.Usuario;
import com.unimagdalena.reservas.domain.enums.EstadoReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Historial completo de reservas de un solicitante
    List<Reserva> findBySolicitanteOrderByFechaDescHoraInicioDesc(Usuario solicitante);

    // Historial filtrado por estado
    List<Reserva> findBySolicitanteAndEstadoOrderByFechaDesc(Usuario solicitante, EstadoReserva estado);

    // Lista de solicitudes PENDIENTES para el admin
    List<Reserva> findByEstadoOrderByFechaAscHoraInicioAsc(EstadoReserva estado);

    /**
     Verifica si ya existe una reserva APROBADA que se solape con el horario pedido.
     Usado en PBI-022 y PBI-023 para prevenir conflictos.

     El bloqueo pesimista (SELECT FOR UPDATE) se aplica en la capa de servicio
     con @Transactional + @Lock para el control de concurrencia (PBI-023).
     */
    @Query("""
        SELECT COUNT(r) > 0 FROM Reserva r
        WHERE r.espacio.id = :espacioId
        AND r.fecha = :fecha
        AND r.estado = :estadoAprobada
        AND r.horaInicio < :horaFin
        AND r.horaFin > :horaInicio
    """)
    boolean existeConflicto(
            @Param("espacioId")      Long espacioId,
            @Param("fecha")          LocalDate fecha,
            @Param("horaInicio")     LocalTime horaInicio,
            @Param("horaFin")        LocalTime horaFin,
            @Param("estadoAprobada") EstadoReserva estadoAprobada
    );
}
