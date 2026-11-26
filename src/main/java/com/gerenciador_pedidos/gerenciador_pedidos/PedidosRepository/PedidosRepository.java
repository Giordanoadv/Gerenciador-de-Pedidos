package com.gerenciador_pedidos.gerenciador_pedidos.PedidosRepository;

import com.gerenciador_pedidos.gerenciador_pedidos.Pedido;
import com.gerenciador_pedidos.gerenciador_pedidos.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PedidosRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByDataEntregaIsNull();
    List<Pedido> findByDataEntregaIsNotNull();
    List<Pedido> findByCategoriaNomeOrderByPrecoAsc(String CategoriaNome);
    List<Pedido> findByCategoriaNomeOrderByPrecoDesc(String CategoriaNome);
    List<Pedido> findByDataPedidoAfter(LocalDate data);
    List<Pedido> findByDataPedidoBefore(LocalDate data);
    List<Pedido> findByDataPedidoBetween(LocalDate dataInicio, LocalDate dataFim);
}
