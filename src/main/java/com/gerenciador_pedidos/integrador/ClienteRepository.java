package com.gerenciador_pedidos.integrador;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente,Long> {
    java.util.Optional<Cliente> findByCpf(String cpf);
    boolean existsByCpf(String cpf);
    java.util.List<Cliente> findAllByOrderByNomeAsc();
}
