package com.gerenciador_pedidos.integrador;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Regras e permissões ficam aqui, para o menu não acessar os repositórios diretamente. */
@Service
@Transactional
public class SistemaService {
    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final FuncionarioRepository funcionarios;
    private final ContaRepository contas;
    private final InvestimentoRepository investimentos;
    private final ContatoRepository contatos;

    public SistemaService(UsuarioRepository usuarios, ClienteRepository clientes,
            FuncionarioRepository funcionarios, ContaRepository contas,
            InvestimentoRepository investimentos, ContatoRepository contatos) {
        this.usuarios=usuarios;this.clientes=clientes;this.funcionarios=funcionarios;
        this.contas=contas;this.investimentos=investimentos;this.contatos=contatos;
    }

    @Transactional(readOnly=true)
    public Usuario entrar(String login,String senha) {
        Usuario u=usuarios.findByLogin(Regras.login(login))
            .orElseThrow(()->new IllegalArgumentException("Credenciais inválidas ou usuário inativo."));
        if(!u.autenticar(senha)) throw new IllegalArgumentException("Credenciais inválidas ou usuário inativo.");
        return u;
    }

    public Cliente cadastrarCliente(String nome,String cpf,String login,String senha) {
        String documento=Regras.cpf(cpf);loginLivre(login);
        if(clientes.existsByCpf(documento)) throw new IllegalArgumentException("CPF já cadastrado.");
        return clientes.save(new Cliente(nome,documento,login,senha));
    }

    public Funcionario cadastrarFuncionario(Usuario ator,String nome,String login,String senha,String cargo) {
        administrador(ator);loginLivre(login);
        return funcionarios.save(new Funcionario(nome,login,senha,cargo));
    }

    public void atualizarNome(Usuario ator,String cpf,String nome) { clientePermitido(ator,cpf).atualizarNome(nome); }
    public void atualizarSenha(Usuario ator,String atual,String nova) {
        Usuario u=ativo(ator);
        if(!u.autenticar(atual)) throw new IllegalArgumentException("Senha atual incorreta.");
        u.atualizarSenha(nova);
    }
    public void definirAtivo(Usuario ator,Long id,boolean valor) {
        Usuario admin=administrador(ator);
        if(admin.getId().equals(id)) throw new IllegalArgumentException("Não é possível alterar o próprio status.");
        usuarios.findById(id).orElseThrow(()->new IllegalArgumentException("Usuário não encontrado.")).definirAtivo(valor);
    }
    public void adicionarTelefone(Usuario ator,String cpf,String numero,Telefone.Tipo tipo) {
        clientePermitido(ator,cpf).adicionarTelefone(numero,tipo);
    }
    public void adicionarEmail(Usuario ator,String cpf,String endereco) { clientePermitido(ator,cpf).adicionarEmail(endereco); }
    public void removerTelefone(Usuario ator,String cpf,Long id) { clientePermitido(ator,cpf).removerTelefone(id); }
    public void removerEmail(Usuario ator,String cpf,Long id) { clientePermitido(ator,cpf).removerEmail(id); }

    public ContaBancaria cadastrarConta(Usuario ator,String cpf,String banco,String agencia,String numero,BigDecimal saldo) {
        equipe(ator);
        return contas.save(new ContaBancaria(clientePermitido(ator,cpf),banco,agencia,numero,saldo,LocalDate.now()));
    }
    public void atualizarSaldo(Usuario ator,Long id,BigDecimal saldo,LocalDate data) {
        equipe(ator);
        contas.findById(id).orElseThrow(()->new IllegalArgumentException("Conta não encontrada.")).atualizarSaldo(saldo,data);
    }
    public Investimento cadastrarInvestimento(Usuario ator,String cpf,Investimento.Tipo tipo,BigDecimal valor) {
        equipe(ator);
        return investimentos.save(new Investimento(clientePermitido(ator,cpf),tipo,valor));
    }

    public Contato solicitarContato(Usuario ator,Long funcionarioId,Contato.Forma forma,String assunto) {
        Usuario u=ativo(ator);
        if(!(u instanceof Cliente c)) throw new IllegalArgumentException("Esta operação é do cliente.");
        return contatos.save(new Contato(c,funcionarioAtivo(funcionarioId),forma,assunto,false));
    }
    public Contato registrarContato(Usuario ator,String cpf,Long funcionarioId,Contato.Forma forma,String assunto) {
        Usuario u=equipe(ator);
        if(u instanceof Funcionario && !u.getId().equals(funcionarioId))
            throw new IllegalArgumentException("Registre o atendimento com seu próprio ID de funcionário.");
        return contatos.save(new Contato(clientePermitido(u,cpf),funcionarioAtivo(funcionarioId),forma,assunto,true));
    }
    public void agendarContato(Usuario ator,Long id,LocalDate data) { contatoPermitido(ator,id).agendar(data); }
    public void concluirContato(Usuario ator,Long id) { contatoPermitido(ator,id).concluir(); }

    @Transactional(readOnly=true)
    public String ficha(Usuario ator,String cpf) {
        Cliente c=clientePermitido(ator,cpf);
        StringBuilder s=new StringBuilder("Cliente "+c.getId()+": "+c.getNome()+" | CPF "+c.getCpf()+"\n");
        c.getTelefones().forEach(t->s.append("Telefone ").append(t.getId()).append(": ").append(t.getNumero()).append(" (").append(t.getTipo()).append(")\n"));
        c.getEmails().forEach(e->s.append("Email ").append(e.getId()).append(": ").append(e.getEndereco()).append("\n"));
        contas.findByClienteIdOrderByIdAsc(c.getId()).forEach(b->s.append("Conta ").append(b.getId()).append(": ").append(b.getBanco()).append(" / ").append(b.getAgencia()).append(" / ").append(b.getNumero()).append(" | saldo R$ ").append(b.getSaldo()).append(" em ").append(b.getDataSaldo()).append("\n"));
        investimentos.findByClienteIdOrderByIdAsc(c.getId()).forEach(i->s.append("Investimento ").append(i.getId()).append(": ").append(i.getTipo()).append(" | R$ ").append(i.getValorInvestido()).append("\n"));
        s.append("Total investido: R$ ").append(investimentos.totalPorCliente(c.getId()));
        return s.toString();
    }
    @Transactional(readOnly=true)
    public String historico(Usuario ator,String cpf) {
        Cliente c=clientePermitido(ator,cpf);
        List<Contato> lista=contatos.findByClienteIdOrderByDataContatoDescIdDesc(c.getId());
        if(lista.isEmpty()) return "Nenhum contato registrado.";
        StringBuilder s=new StringBuilder();
        lista.forEach(t->s.append(t.getId()).append(" | ").append(t.getStatus()).append(" | ").append(t.getDataContato())
            .append(" | ").append(t.getFuncionario().getNome()).append(" | ").append(t.getForma()).append(" | ")
            .append(t.getProdutoAssunto()).append(t.getDataAgendada()==null?"":" | agendado: "+t.getDataAgendada()).append("\n"));
        return s.toString();
    }
    @Transactional(readOnly=true)
    public String listarFuncionarios(Usuario ator) {
        ativo(ator);StringBuilder s=new StringBuilder();
        funcionarios.findByAtivoTrueOrderByNomeAsc().forEach(f->s.append(f.getId()).append(" | ").append(f.getNome()).append(" | ").append(f.getCargo()).append("\n"));
        return s.isEmpty()?"Nenhum funcionário ativo.":s.toString();
    }
    public record ResumoCliente(Long id,String cpf,String nome,BigDecimal totalInvestido,long contatos) {}
    @Transactional(readOnly=true)
    public List<ResumoCliente> relatorio(Usuario ator) {
        equipe(ator);
        // Agregações independentes evitam multiplicar valores ao juntar telefones, contas e contatos.
        return clientes.findAllByOrderByNomeAsc().stream().map(c->new ResumoCliente(c.getId(),c.getCpf(),c.getNome(),
            investimentos.totalPorCliente(c.getId()),contatos.countByClienteId(c.getId()))).toList();
    }
    @Transactional(readOnly=true)
    public String listarUsuarios(Usuario ator) {
        administrador(ator);StringBuilder s=new StringBuilder();
        usuarios.findAll().forEach(u->s.append(u.getId()).append(" | ").append(u.getNome()).append(" | ").append(u.getPerfil()).append(" | ativo=").append(u.isAtivo()).append("\n"));
        return s.toString();
    }

    /** Somente para a base acadêmica vazia. Não altera dados já existentes. */
    public boolean prepararDemonstracao() {
        if(usuarios.count()!=0) return false;
        Administrador a=usuarios.save(new Administrador("Admin Demonstração","admin.demo","Demo@2026"));
        Cliente c=cadastrarCliente("Ana Demonstração","11144477735","ana.demo","Demo@2026");
        cadastrarCliente("Bruno Demonstração","52998224725","bruno.demo","Demo@2026");
        Funcionario f=cadastrarFuncionario(a,"Carla Demonstração","carla.demo","Demo@2026","Atendente");
        cadastrarFuncionario(a,"Diego Demonstração","diego.demo","Demo@2026","Consultor");
        c.adicionarTelefone("98900000001",Telefone.Tipo.CELULAR);
        c.adicionarTelefone("9830000001",Telefone.Tipo.RESIDENCIAL);
        c.adicionarEmail("ana@example.com");c.adicionarEmail("ana.alternativo@example.com");
        cadastrarConta(f,c.getCpf(),"Banco Exemplo","0001","100-1",new BigDecimal("1500.00"));
        cadastrarInvestimento(f,c.getCpf(),Investimento.Tipo.CDB,new BigDecimal("1000.10"));
        cadastrarInvestimento(f,c.getCpf(),Investimento.Tipo.TESOURO_DIRETO,new BigDecimal("2000.20"));
        registrarContato(f,c.getCpf(),f.getId(),Contato.Forma.EMAIL,"Apresentação da carteira de demonstração");
        return true;
    }
    private void loginLivre(String login) {
        if(usuarios.existsByLogin(Regras.login(login))) throw new IllegalArgumentException("Login já cadastrado.");
    }
    private Usuario ativo(Usuario ator) {
        if(ator==null || ator.getId()==null) throw new IllegalArgumentException("Entre no sistema.");
        Usuario u=usuarios.findById(ator.getId()).orElseThrow(()->new IllegalArgumentException("Usuário não encontrado."));
        if(!u.isAtivo()) throw new IllegalArgumentException("Usuário inativo.");
        return u;
    }
    private Usuario equipe(Usuario ator) {
        Usuario u=ativo(ator);
        if(u instanceof Cliente) throw new IllegalArgumentException("Operação reservada à equipe.");
        return u;
    }
    private Usuario administrador(Usuario ator) {
        Usuario u=ativo(ator);
        if(!(u instanceof Administrador)) throw new IllegalArgumentException("Operação reservada ao administrador.");
        return u;
    }
    private Cliente clientePermitido(Usuario ator,String cpf) {
        Usuario u=ativo(ator);
        String documento=Regras.cpf(cpf);
        if(u instanceof Cliente proprio && !proprio.getCpf().equals(documento))
            throw new IllegalArgumentException("Você só pode acessar seus próprios dados.");
        return clientes.findByCpf(documento).orElseThrow(()->new IllegalArgumentException("Cliente não encontrado."));
    }
    private Funcionario funcionarioAtivo(Long id) {
        Funcionario f=funcionarios.findById(id).orElseThrow(()->new IllegalArgumentException("Funcionário não encontrado."));
        if(!f.isAtivo()) throw new IllegalArgumentException("Funcionário inativo.");
        return f;
    }
    private Contato contatoPermitido(Usuario ator,Long id) {
        Usuario u=equipe(ator);
        Contato t=contatos.findById(id).orElseThrow(()->new IllegalArgumentException("Contato não encontrado."));
        if(u instanceof Funcionario && !u.getId().equals(t.getFuncionario().getId()))
            throw new IllegalArgumentException("Contato atribuído a outro funcionário.");
        return t;
    }
}
