package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="contato")
public class Contato {
    public enum Forma { TELEFONE,EMAIL,PRESENCIAL,VIDEO }
    public enum Status { SOLICITADO,AGENDADO,REALIZADO }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Cliente cliente;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="funcionario_id",nullable=false) private Funcionario funcionario;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Forma forma;
    @Column(name="data_contato",nullable=false) private LocalDate dataContato;
    @Column(name="produto_assunto",nullable=false,length=200) private String produtoAssunto;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status;
    @Column(name="data_agendada") private LocalDate dataAgendada;
    protected Contato() {}
    public Contato(Cliente cliente,Funcionario funcionario,Forma forma,String assunto,boolean realizado) {
        this.cliente=java.util.Objects.requireNonNull(cliente);this.funcionario=java.util.Objects.requireNonNull(funcionario);
        this.forma=java.util.Objects.requireNonNull(forma);this.produtoAssunto=Regras.texto(assunto,"Assunto",200);
        this.dataContato=LocalDate.now();this.status=realizado?Status.REALIZADO:Status.SOLICITADO;
    }
    public void agendar(LocalDate data) {
        if(status==Status.REALIZADO) throw new IllegalArgumentException("Contato já realizado.");
        if(data==null || data.isBefore(LocalDate.now())) throw new IllegalArgumentException("Agende para hoje ou data futura.");
        dataAgendada=data;status=Status.AGENDADO;
    }
    public void concluir() {
        if(status==Status.REALIZADO) throw new IllegalArgumentException("Contato já realizado.");
        status=Status.REALIZADO;dataContato=LocalDate.now();
    }
    public Long getId() { return id; }
    public Cliente getCliente() { return cliente; }
    public Funcionario getFuncionario() { return funcionario; }
    public Forma getForma() { return forma; }
    public LocalDate getDataContato() { return dataContato; }
    public String getProdutoAssunto() { return produtoAssunto; }
    public Status getStatus() { return status; }
    public LocalDate getDataAgendada() { return dataAgendada; }
}
