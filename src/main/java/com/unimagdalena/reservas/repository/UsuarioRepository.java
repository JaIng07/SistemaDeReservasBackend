package com.unimagdalena.reservas.repository;

import com.unimagdalena.reservas.domain.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca un usuario por email. Usado en login y validación de duplicados
    Optional<Usuario> findByEmail(String email);

    // Verifica si ya existe un usuario con ese email (registro)
    boolean existsByEmail(String email);
}
