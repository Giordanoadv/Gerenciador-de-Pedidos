package com.gerenciador_pedidos.integrador;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Scanner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name="app.console.enabled",havingValue="true",matchIfMissing=true)
public class MenuConsole implements CommandLineRunner {
    private final SistemaService sistema;
    private final Scanner entrada=new Scanner(System.in,StandardCharsets.UTF_8);
    private final java.io.Console terminal=System.console();
    @Value("${app.demo:false}") private boolean demo;
    @Value("${app.demonstracao:false}") private boolean demonstracao;
    public MenuConsole(SistemaService sistema) { this.sistema=sistema; }

    @Override public void run(String... args) {
        if(demo && sistema.prepararDemonstracao())
            System.out.println("Base fictícia criada. Logins: ana.demo, bruno.demo, carla.demo, diego.demo, admin.demo. Senha: Demo@2026");
        if(demonstracao) {
            if(!demo) throw new IllegalArgumentException("Use --app.demo=true com a demonstração automática em base dedicada.");
            Usuario admin=sistema.entrar("admin.demo","Demo@2026");
            System.out.println("DEMONSTRAÇÃO - Gestão de Investimentos e Contatos");
            System.out.println(sistema.ficha(admin,"11144477735"));
            System.out.println(sistema.historico(admin,"11144477735"));
            sistema.relatorio(admin).forEach(System.out::println);return;
        }
        System.out.println("GESTÃO DE INVESTIMENTOS E CONTATOS - Projeto Integrador");
        try {
            while(true) {
                System.out.println("\n1 - Entrar | 2 - Cadastrar cliente | 0 - Sair");
                String opcao=ler("Opção");
                if(opcao.equals("0")) break;
                try {
                    switch(opcao) {
                        case "1" -> sessao(sistema.entrar(ler("Login"),senha("Senha")));
                        case "2" -> { sistema.cadastrarCliente(ler("Nome"),ler("CPF"),ler("Login"),senha("Senha (8 a 128 caracteres)"));System.out.println("Cliente cadastrado."); }
                        default -> System.out.println("Opção inválida.");
                    }
                } catch(IllegalArgumentException | DataIntegrityViolationException ex) { erro(ex); }
            }
        } catch(FimEntrada ex) { System.out.println("Entrada encerrada."); }
        System.out.println("Até logo.");
    }
    private void sessao(Usuario u) {
        System.out.println("Bem-vindo(a), "+u.getNome()+". Perfil: "+u.getPerfil());
        while(true) {
            System.out.println("""

                1 - Consultar ficha, contas e investimentos
                2 - Atualizar nome do cliente
                3 - Adicionar telefone
                4 - Adicionar email
                5 - Remover telefone ou email
                6 - Histórico de contatos
                7 - Listar funcionários
                8 - Alterar minha senha
                """);
            if(u instanceof Cliente) System.out.println("9 - Solicitar contato");
            else System.out.println("""
                10 - Cadastrar conta bancária
                11 - Cadastrar investimento
                12 - Registrar contato realizado
                13 - Agendar contato solicitado
                14 - Concluir contato
                15 - Relatório de clientes
                16 - Atualizar saldo de conta
                """);
            if(u instanceof Administrador) System.out.println("20 - Cadastrar funcionário\n21 - Listar usuários\n22 - Ativar/inativar usuário");
            System.out.println("0 - Sair da conta");
            String opcao=ler("Opção");
            if(opcao.equals("0")) return;
            try {
                switch(opcao) {
                    case "1" -> System.out.println(sistema.ficha(u,cpf(u)));
                    case "2" -> sistema.atualizarNome(u,cpf(u),ler("Novo nome"));
                    case "3" -> sistema.adicionarTelefone(u,cpf(u),ler("Telefone com DDD"),enumerado(Telefone.Tipo.class));
                    case "4" -> sistema.adicionarEmail(u,cpf(u),ler("Email"));
                    case "5" -> {String cpf=cpf(u);String tipo=ler("T para telefone ou E para email");Long id=id("ID");
                        if(tipo.equalsIgnoreCase("T")) sistema.removerTelefone(u,cpf,id);
                        else if(tipo.equalsIgnoreCase("E")) sistema.removerEmail(u,cpf,id);
                        else throw new IllegalArgumentException("Informe T ou E.");}
                    case "6" -> System.out.println(sistema.historico(u,cpf(u)));
                    case "7" -> System.out.println(sistema.listarFuncionarios(u));
                    case "8" -> sistema.atualizarSenha(u,senha("Senha atual"),senha("Nova senha"));
                    case "9" -> {System.out.println(sistema.listarFuncionarios(u));System.out.println("Contato "+sistema.solicitarContato(u,id("ID funcionário"),enumerado(Contato.Forma.class),ler("Assunto")).getId()+" solicitado.");}
                    case "10" -> sistema.cadastrarConta(u,cpf(u),ler("Banco"),ler("Agência"),ler("Número da conta"),valor());
                    case "11" -> sistema.cadastrarInvestimento(u,cpf(u),enumerado(Investimento.Tipo.class),valor());
                    case "12" -> {String cpf=cpf(u);Long f=u instanceof Funcionario?u.getId():id("ID funcionário");
                        sistema.registrarContato(u,cpf,f,enumerado(Contato.Forma.class),ler("Assunto"));}
                    case "13" -> sistema.agendarContato(u,id("ID contato"),data());
                    case "14" -> sistema.concluirContato(u,id("ID contato"));
                    case "15" -> sistema.relatorio(u).forEach(r->System.out.println(r.id()+" | "+r.cpf()+" | "+r.nome()+" | R$ "+r.totalInvestido()+" | contatos: "+r.contatos()));
                    case "16" -> sistema.atualizarSaldo(u,id("ID conta"),valor(),data());
                    case "20" -> sistema.cadastrarFuncionario(u,ler("Nome"),ler("Login"),senha("Senha"),ler("Cargo"));
                    case "21" -> System.out.println(sistema.listarUsuarios(u));
                    case "22" -> {Long id=id("ID usuário");String status=ler("1 para ativar ou 0 para inativar");
                        if(!status.equals("1")&&!status.equals("0")) throw new IllegalArgumentException("Informe 1 ou 0.");
                        sistema.definirAtivo(u,id,status.equals("1"));}
                    default -> throw new IllegalArgumentException("Opção inválida.");
                }
                System.out.println("Operação concluída.");
            } catch(IllegalArgumentException | java.time.DateTimeException | DataIntegrityViolationException ex) { erro(ex); }
        }
    }
    private String cpf(Usuario u) { return u instanceof Cliente c?c.getCpf():ler("CPF do cliente"); }
    private String ler(String prompt) {
        if(terminal!=null) {String linha=terminal.readLine("%s: ",prompt);if(linha==null)throw new FimEntrada();return linha.trim();}
        System.out.print(prompt+": ");if(!entrada.hasNextLine())throw new FimEntrada();return entrada.nextLine().trim();
    }
    private String senha(String prompt) {
        if(terminal!=null) {
            char[] caracteres=terminal.readPassword("%s: ",prompt);
            if(caracteres==null)throw new FimEntrada();
            String valor=new String(caracteres);java.util.Arrays.fill(caracteres,'\0');return valor;
        }
        // Consoles de IDE podem não oferecer ocultação de entrada.
        return ler(prompt);
    }
    private Long id(String prompt) { return Long.valueOf(ler(prompt)); }
    private BigDecimal valor() { return new BigDecimal(ler("Valor (ex.: 1500,50; sem separador de milhar)").replace(',','.')); }
    private LocalDate data() { return LocalDate.parse(ler("Data AAAA-MM-DD")); }
    private <E extends Enum<E>> E enumerado(Class<E> tipo) {
        System.out.println(java.util.Arrays.toString(tipo.getEnumConstants()));
        return Enum.valueOf(tipo,ler("Tipo").toUpperCase(Locale.ROOT));
    }
    private void erro(RuntimeException ex) {
        System.out.println(ex instanceof DataIntegrityViolationException?"Dados duplicados ou relacionamento inválido. Confira o cadastro.":"Não foi possível concluir: "+ex.getMessage());
    }
    private static class FimEntrada extends RuntimeException {}
}
