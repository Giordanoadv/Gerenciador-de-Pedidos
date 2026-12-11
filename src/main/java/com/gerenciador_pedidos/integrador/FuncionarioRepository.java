package com.gerenciador_pedidos.integrador;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FuncionarioRepository extends JpaRepository<Funcionario,Long> {
    java.util.List<Funcionario> findByAtivoTrueOrderByNomeAsc();
}
