package com.unimagdalena.reservas.domain.entity;

import com.unimagdalena.reservas.domain.enums.EstadoReserva;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reserva")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reserva {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "solicitante_id", nullable = false)
        private Usuario solicitante;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "espacio_id", nullable = false)
        private Espacio espacio;

        @Column(nullable = false)
        private LocalDate fecha;

        @Column(name = "hora_inicio", nullable = false)
        private LocalTime horaInicio;

        @Column(name = "hora_fin", nullable = false)
        private LocalTime horaFin;

        @Column(name = "motivo_solicitud", nullable = false)
        private String motivoSolicitud;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        @Builder.Default
        private EstadoReserva estado = EstadoReserva.PENDIENTE;

        @Column(name = "motivo_rechazo")
        private String motivoRechazo;
}
