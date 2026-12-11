package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
@Entity @Table(name="administrador")
public class Administrador extends Usuario {
    protected Administrador() {}
    public Administrador(String nome,String login,String senha) { super(nome,login,senha); }
    @Override public String getPerfil() { return "ADMINISTRADOR"; }
}
