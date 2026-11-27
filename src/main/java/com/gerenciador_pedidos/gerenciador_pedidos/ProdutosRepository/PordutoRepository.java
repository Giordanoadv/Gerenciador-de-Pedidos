package com.gerenciador_pedidos.gerenciador_pedidos.ProdutosRepository;

import com.gerenciador_pedidos.gerenciador_pedidos.Categoria;
import com.gerenciador_pedidos.gerenciador_pedidos.Pedido;
import com.gerenciador_pedidos.gerenciador_pedidos.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface PordutoRepository extends JpaRepository<Produto, Long> {


    List<Produto> findByNome(String nome);

    List<Categoria> findByCategoriaNome(String CategoriaNome);

    @Query("SELECT p FROM Produto p WHERE p.preco > :preco")
    List<Produto> buscarPorPrecoMaior(@Param("preco") Double preco);

    List<Produto> findByPrecoLessThan(Double preco);

    List<Produto> findByNomeContaining(String termo);

    Long countByCategoriaNome(String CategoriaNome);

    Long countByPrecoGreaterThan(Double preco);

    Long countByPrecoLessThanOrNomeContaining(Double preco, String termo);

    @Query(value = "SELECT * FROM produto ORDER BY preco DESC LIMIT 5", nativeQuery = true)
    List<Produto> buscarTop5ProdutosMaisCaros();

    @Query("SELECT p FROM produto p ORDER BY p.preco ASC")
    List<Produto> buscarOrdenadoPorPrecoAsc();

    @Query("SELECT p FROM produto p ORDER BY p.preco DESC")
    List<Produto> buscarOrdenadoPorPrecoDesc();

    @Query("SELECT p FROM produto p WHERE p.nome LIKE :letra%")
    List<Produto> buscarProdutosPorLetraInicial(@Param("letra") String letra);


    @Query("SELECT AVG(p.preco) FROM produto p")
    Double calcularMediaPrecoProdutos();


    @Query("SELECT MAX(p.preco) FROM Produto p WHERE p.categoria.nome = :categoria")
    Double buscarPrecoMaximoPorCategoria(@Param("categoria") String categoria);




}
