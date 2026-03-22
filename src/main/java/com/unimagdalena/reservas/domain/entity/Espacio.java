package com.unimagdalena.reservas.domain.entity;

import com.unimagdalena.reservas.domain.enums.TipoEspacio;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "espacio")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Espacio {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private String nombre;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private TipoEspacio tipo;

        @Column(nullable = false)
        private String ubicacion;

        @Column(nullable = false)
        private Integer capacidad;

        @Column(nullable = false)
        @Builder.Default
        private Boolean estaActivo = true;

        @OneToMany(mappedBy = "espacio", cascade = CascadeType.ALL, orphanRemoval = true)
        @Builder.Default
        private List<Equipamiento> equipamiento = new ArrayList<>();
}
