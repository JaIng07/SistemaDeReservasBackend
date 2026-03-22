package com.unimagdalena.reservas.domain.entity;

import com.unimagdalena.reservas.domain.enums.Rol;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario implements UserDetails {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(nullable = false)
        private String nombre;

        @Column(nullable = false)
        private String apellido;

        @Column(nullable = false, unique = true)
        private String email;

        @Column(nullable = false)
        private String password;

        @Enumerated(EnumType.STRING)
        @Column(nullable = false)
        private Rol rol;

        // UserDetails --------------------------------------------------------------------------
        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            // Spring Security espera el prefijo "ROLE_"
            return List.of(new SimpleGrantedAuthority("ROLE_" + rol.name()));
        }

        // El 'username' de Spring Security es el email
        @Override
        public String getUsername() {
            return email;
        }

        // Lombok genera getPassword() automáticamente para satisfacer a UserDetails

        @Override
        public boolean isAccountNonExpired() {
            return true;
        }

        @Override
        public boolean isAccountNonLocked() {
            return true;
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return true;
        }

        @Override
        public boolean isEnabled() {
            return true;
        }
}
