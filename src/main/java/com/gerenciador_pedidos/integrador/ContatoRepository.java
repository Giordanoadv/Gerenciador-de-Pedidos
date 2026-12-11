package com.gerenciador_pedidos.integrador;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContatoRepository extends JpaRepository<Contato,Long> {
    java.util.List<Contato> findByClienteIdOrderByDataContatoDescIdDesc(Long id);
    long countByClienteId(Long id);
}
