package com.unimagdalena.reservas.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "equipamiento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Equipamiento {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "espacio_id", nullable = false)
        private Espacio espacio;

        @Column(nullable = false)
        private String nombre;

        @Column(nullable = false)
        private Integer cantidad;
}
