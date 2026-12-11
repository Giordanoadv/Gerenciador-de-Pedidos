package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
import java.util.Locale;
@Entity @Table(name="email",uniqueConstraints=@UniqueConstraint(columnNames={"cliente_id","endereco"}))
public class Email {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="cliente_id",nullable=false) private Cliente cliente;
    @Column(nullable=false,length=150) private String endereco;
    protected Email() {}
    public Email(Cliente cliente,String endereco) {
        this.cliente=java.util.Objects.requireNonNull(cliente);
        String e=Regras.texto(endereco,"Email",150).toLowerCase(Locale.ROOT);
        if(!e.matches("[^ @]+@[^ @]+[.][^ @]+")) throw new IllegalArgumentException("Endereço de email inválido.");
        this.endereco=e;
    }
    public Long getId() { return id; }
    public String getEndereco() { return endereco; }
}
