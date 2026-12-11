package com.gerenciador_pedidos.integrador;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario,Long> {
    java.util.Optional<Usuario> findByLogin(String login);
    boolean existsByLogin(String login);
}
