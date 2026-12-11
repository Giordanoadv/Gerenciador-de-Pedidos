package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
@Entity @Table(name="funcionario")
public class Funcionario extends Usuario {
    @Column(nullable=false,length=60) private String cargo;
    protected Funcionario() {}
    public Funcionario(String nome,String login,String senha,String cargo) { super(nome,login,senha); this.cargo=Regras.texto(cargo,"Cargo",60); }
    public String getCargo() { return cargo; }
    @Override public String getPerfil() { return "FUNCIONARIO"; }
}
