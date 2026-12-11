package com.gerenciador_pedidos.integrador;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="cliente")
public class Cliente extends Usuario {
    @Column(nullable=false,unique=true,length=11) private String cpf;
    @OneToMany(mappedBy="cliente",cascade=CascadeType.ALL,orphanRemoval=true)
    private List<Telefone> telefones=new ArrayList<>();
    @OneToMany(mappedBy="cliente",cascade=CascadeType.ALL,orphanRemoval=true)
    private List<Email> emails=new ArrayList<>();
    protected Cliente() {}
    public Cliente(String nome,String cpf,String login,String senha) { super(nome,login,senha); this.cpf=Regras.cpf(cpf); }
    public String getCpf() { return cpf; }
    @Override public String getPerfil() { return "CLIENTE"; }
    public List<Telefone> getTelefones() { return List.copyOf(telefones); }
    public List<Email> getEmails() { return List.copyOf(emails); }
    public void adicionarTelefone(String numero,Telefone.Tipo tipo) {
        Telefone novo=new Telefone(this,numero,tipo);
        if(telefones.stream().anyMatch(t->t.getNumero().equals(novo.getNumero()))) throw new IllegalArgumentException("Telefone já cadastrado para este cliente.");
        telefones.add(novo);
    }
    public void adicionarEmail(String endereco) {
        Email novo=new Email(this,endereco);
        if(emails.stream().anyMatch(e->e.getEndereco().equals(novo.getEndereco()))) throw new IllegalArgumentException("Email já cadastrado para este cliente.");
        emails.add(novo);
    }
    public void removerTelefone(Long id) { if(!telefones.removeIf(t->t.getId().equals(id))) throw new IllegalArgumentException("Telefone não encontrado neste cliente."); }
    public void removerEmail(Long id) { if(!emails.removeIf(e->e.getId().equals(id))) throw new IllegalArgumentException("Email não encontrado neste cliente."); }
}
