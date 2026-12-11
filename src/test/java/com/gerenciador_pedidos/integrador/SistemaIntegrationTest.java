package com.gerenciador_pedidos.integrador;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SistemaIntegrationTest {
    @Autowired SistemaService sistema;
    @Autowired UsuarioRepository usuarios;
    @Autowired ClienteRepository clientes;
    @Autowired FuncionarioRepository funcionarios;
    @Autowired ContatoRepository contatos;
    @Autowired InvestimentoRepository investimentos;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;
    Usuario admin,ana,bruno,carla,diego;
    static final String CPF_ANA="11144477735",CPF_BRUNO="52998224725";

    @BeforeEach void dados() {
        sistema.prepararDemonstracao();
        // Recarrega a base como ocorrerá entre duas operações do menu.
        em.flush();em.clear();
        admin=sistema.entrar("admin.demo","Demo@2026");
        ana=sistema.entrar("ana.demo","Demo@2026");
        bruno=sistema.entrar("bruno.demo","Demo@2026");
        carla=sistema.entrar("carla.demo","Demo@2026");
        diego=sistema.entrar("diego.demo","Demo@2026");
    }
    @Test void demonstracaoNaoDuplicaRegistrosAoReiniciar() {
        long quantidade=usuarios.count();
        assertFalse(sistema.prepararDemonstracao());
        assertEquals(quantidade,usuarios.count());
    }
    @Test void autenticacaoNaoArmazenaSenhaAbertaERejeitaSenhaErrada() {
        String hash=jdbc.queryForObject("select senha_hash from usuario where id=?",String.class,ana.getId());
        assertNotEquals("Demo@2026",hash);
        assertThrows(IllegalArgumentException.class,()->sistema.entrar("ana.demo","incorreta"));
        sistema.atualizarSenha(ana,"Demo@2026","Nova@2026");
        assertTrue(sistema.entrar("ana.demo","Nova@2026") instanceof Cliente);
    }
    @Test void clienteNaoConsultaOutraCarteiraNemRegistraInvestimentos() {
        assertThrows(IllegalArgumentException.class,()->sistema.ficha(ana,CPF_BRUNO));
        assertThrows(IllegalArgumentException.class,()->sistema.cadastrarInvestimento(ana,CPF_ANA,Investimento.Tipo.CDB,BigDecimal.TEN));
    }
    @Test void apenasAdministradorCriaFuncionariosEInativaUsuarios() {
        assertThrows(IllegalArgumentException.class,()->sistema.cadastrarFuncionario(carla,"Outro","outro","Senha@2026","Atendente"));
        sistema.definirAtivo(admin,bruno.getId(),false);
        assertThrows(IllegalArgumentException.class,()->sistema.entrar("bruno.demo","Demo@2026"));
        assertThrows(IllegalArgumentException.class,()->sistema.ficha(bruno,CPF_BRUNO));
    }
    @Test void multiplosTelefonesEEmailsSaoIndependentesEComposicaoRemoveOrfao() {
        Cliente c=clientes.findByCpf(CPF_ANA).orElseThrow();
        assertEquals(2,c.getTelefones().size());assertEquals(2,c.getEmails().size());
        Long id=c.getTelefones().getFirst().getId();
        sistema.removerTelefone(ana,CPF_ANA,id);em.flush();
        assertEquals(0,jdbc.queryForObject("select count(*) from telefone where id=?",Integer.class,id));
        assertEquals(2,jdbc.queryForObject("select count(*) from email where cliente_id=?",Integer.class,c.getId()));
    }
    @Test void duplicidadeDeCpfOuLoginNaoCriaNovoUsuario() {
        assertThrows(IllegalArgumentException.class,()->sistema.cadastrarCliente("Duplicado",CPF_ANA,"novo.login","Senha@2026"));
        assertThrows(IllegalArgumentException.class,()->sistema.cadastrarCliente("Duplicado","12345678909","ana.demo","Senha@2026"));
    }
    @Test void valorDecimalEAgregacoesNaoMultiplicamAoJuntarRelacionamentos() {
        sistema.cadastrarInvestimento(carla,CPF_BRUNO,Investimento.Tipo.CDB,new BigDecimal("100.10"));
        sistema.cadastrarInvestimento(carla,CPF_BRUNO,Investimento.Tipo.CDB,new BigDecimal("200.20"));
        em.flush();
        assertEquals(0,new BigDecimal("300.30").compareTo(investimentos.totalPorCliente(bruno.getId())));
        var resumo=sistema.relatorio(carla).stream().filter(r->r.cpf().equals(CPF_ANA)).findFirst().orElseThrow();
        assertEquals(0,new BigDecimal("3000.30").compareTo(resumo.totalInvestido()));
        assertEquals(1,resumo.contatos());
    }
    @Test void mesmoParClienteFuncionarioAceitaVariosContatos() {
        sistema.registrarContato(carla,CPF_ANA,carla.getId(),Contato.Forma.TELEFONE,"Segundo atendimento");
        sistema.registrarContato(carla,CPF_ANA,carla.getId(),Contato.Forma.VIDEO,"Terceiro atendimento");
        em.flush();assertEquals(3,contatos.countByClienteId(ana.getId()));
    }
    @Test void cicloDoContatoExigeFuncionarioResponsavelEConservaAgendamento() {
        Contato c=sistema.solicitarContato(ana,carla.getId(),Contato.Forma.VIDEO,"Dúvida sobre CDB");
        assertEquals(Contato.Status.SOLICITADO,c.getStatus());
        assertThrows(IllegalArgumentException.class,()->sistema.agendarContato(diego,c.getId(),LocalDate.now()));
        sistema.agendarContato(carla,c.getId(),LocalDate.now().plusDays(1));
        assertEquals(Contato.Status.AGENDADO,c.getStatus());
        sistema.concluirContato(carla,c.getId());
        assertEquals(Contato.Status.REALIZADO,c.getStatus());
        assertNotNull(c.getDataAgendada());
        assertThrows(IllegalArgumentException.class,()->sistema.agendarContato(carla,c.getId(),LocalDate.now()));
    }
    @Test void bancoRejeitaInvestimentoSemClienteExistente() {
        assertThrows(DataIntegrityViolationException.class,()->jdbc.update(
            "insert into investimento(cliente_id,tipo,valor_investido) values (?,?,?)",-1L,"CDB",BigDecimal.TEN));
    }
    @Test void bancoBloqueiaExclusaoDeClienteComHistoricoFinanceiro() {
        assertThrows(DataIntegrityViolationException.class,()->jdbc.update("delete from usuario where id=?",ana.getId()));
    }
}
