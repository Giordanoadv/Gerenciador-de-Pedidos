package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;

@Entity
@Table(name="usuario")
@Inheritance(strategy=InheritanceType.JOINED)
public abstract class Usuario {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false,length=100) private String nome;
    @Column(nullable=false,unique=true,length=60) private String login;
    @Column(name="senha_hash",nullable=false,length=200) private String senhaHash;
    @Column(nullable=false) private boolean ativo=true;
    protected Usuario() {}
    protected Usuario(String nome, String login, String senha) {
        this.nome=Regras.texto(nome,"Nome",100); this.login=Regras.login(login); this.senhaHash=Senhas.criar(senha);
    }
    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getLogin() { return login; }
    public boolean isAtivo() { return ativo; }
    public boolean autenticar(String senha) { return ativo && Senhas.conferir(senha,senhaHash); }
    public void atualizarSenha(String senha) { senhaHash=Senhas.criar(senha); }
    public void atualizarNome(String nome) { this.nome=Regras.texto(nome,"Nome",100); }
    public void definirAtivo(boolean ativo) { this.ativo=ativo; }
    public abstract String getPerfil();
}
