package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="investimento")
public class Investimento {
    public enum Tipo { CDB,TESOURO_DIRETO,ACOES,FUNDOS,OUTRO }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Cliente cliente;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private Tipo tipo;
    @Column(name="valor_investido",nullable=false,precision=15,scale=2) private BigDecimal valorInvestido;
    protected Investimento() {}
    public Investimento(Cliente cliente,Tipo tipo,BigDecimal valor) {
        this.cliente=java.util.Objects.requireNonNull(cliente);this.tipo=java.util.Objects.requireNonNull(tipo);
        this.valorInvestido=Regras.dinheiro(valor,true);
    }
    public Long getId() { return id; }
    public Tipo getTipo() { return tipo; }
    public BigDecimal getValorInvestido() { return valorInvestido; }
}
