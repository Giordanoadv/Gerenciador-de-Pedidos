package com.gerenciador_pedidos.integrador;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContaRepository extends JpaRepository<ContaBancaria,Long> {
    java.util.List<ContaBancaria> findByClienteIdOrderByIdAsc(Long id);
}
