package com.gerenciador_pedidos.gerenciador_pedidos.PedidosRepository;

import com.gerenciador_pedidos.gerenciador_pedidos.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PedidosRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByDataEntregaIsNull();
    List<Pedido> findByDataEntregaIsNotNull();
    List<Pedido> findByCategoriaNomeOrderByPrecoAsc(String CategoriaNome);
    List<Pedido> findByCategoriaNomeOrderByPrecoDesc(String CategoriaNome);
    List<Pedido> findByDataPedidoAfter(LocalDate data);
    List<Pedido> findByDataPedidoBefore(LocalDate data);

    @Query("SELECT p FROM pedido WHERE p.dataPedido BETWEEN :inicio AND :fim ")
    List<Pedido> buscarPedidosPorPeriodo(@Param("inicio") LocalDate inicio, @Param("fim") LocalDate fim);

}
