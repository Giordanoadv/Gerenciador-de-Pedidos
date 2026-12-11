package com.gerenciador_pedidos.integrador;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestimentoRepository extends JpaRepository<Investimento,Long> {
    java.util.List<Investimento> findByClienteIdOrderByIdAsc(Long id);
    @org.springframework.data.jpa.repository.Query("select coalesce(sum(i.valorInvestido),0) from Investimento i where i.cliente.id = :id")
    java.math.BigDecimal totalPorCliente(@org.springframework.data.repository.query.Param("id") Long id);
}
