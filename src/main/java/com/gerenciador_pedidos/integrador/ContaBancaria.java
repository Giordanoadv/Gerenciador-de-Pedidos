package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
@Entity @Table(name="conta_bancaria",uniqueConstraints=@UniqueConstraint(columnNames={"cliente_id","banco","agencia","numero"}))
public class ContaBancaria {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Cliente cliente;
    @Column(nullable=false,length=60) private String banco;
    @Column(nullable=false,length=10) private String agencia;
    @Column(nullable=false,length=20) private String numero;
    @Column(nullable=false,precision=15,scale=2) private BigDecimal saldo;
    @Column(name="data_saldo",nullable=false) private LocalDate dataSaldo;
    protected ContaBancaria() {}
    public ContaBancaria(Cliente cliente,String banco,String agencia,String numero,BigDecimal saldo,LocalDate data) {
        this.cliente=java.util.Objects.requireNonNull(cliente); this.banco=Regras.texto(banco,"Banco",60);
        this.agencia=Regras.texto(agencia,"Agência",10); this.numero=Regras.texto(numero,"Conta",20); atualizarSaldo(saldo,data);
    }
    public void atualizarSaldo(BigDecimal valor,LocalDate data) {
        if(data==null || data.isAfter(LocalDate.now())) throw new IllegalArgumentException("Data do saldo não pode estar no futuro.");
        this.saldo=Regras.dinheiro(valor,false);this.dataSaldo=data;
    }
    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public String getBanco() { return banco; }
    public String getAgencia() { return agencia; }
    public String getNumero() { return numero; }
    public BigDecimal getSaldo() { return saldo; }
    public LocalDate getDataSaldo() { return dataSaldo; }
}
