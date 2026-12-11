package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
@Entity @Table(name="telefone",uniqueConstraints=@UniqueConstraint(columnNames={"cliente_id","numero"}))
public class Telefone {
    public enum Tipo { CELULAR,RESIDENCIAL,COMERCIAL }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Cliente cliente;
    @Column(nullable=false,length=15) private String numero;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Tipo tipo;
    protected Telefone() {}
    public Telefone(Cliente cliente,String numero,Tipo tipo) {
        this.cliente=java.util.Objects.requireNonNull(cliente);
        String n=Regras.texto(numero,"Telefone",30).replaceAll("[ ()+-]","");
        if(!n.matches("[0-9]{10,15}") || tipo==null) throw new IllegalArgumentException("Telefone: de 10 a 15 dígitos e tipo obrigatório.");
        this.numero=n;this.tipo=tipo;
    }
    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public Tipo getTipo() { return tipo; }
}
