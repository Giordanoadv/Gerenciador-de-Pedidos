package com.gerenciador_pedidos.integrador;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RegrasTest {
    @Test void cpfAceitaFormatacaoMasValidaDigitos() {
        assertEquals("11144477735",Regras.cpf("111.444.777-35"));
        assertThrows(IllegalArgumentException.class,()->Regras.cpf("11111111111"));
        assertThrows(IllegalArgumentException.class,()->Regras.cpf("11144477734"));
    }
    @Test void valoresInvalidosNaoSaoArredondadosSilenciosamente() {
        assertThrows(IllegalArgumentException.class,()->Regras.dinheiro(new BigDecimal("1.001"),true));
        assertThrows(IllegalArgumentException.class,()->Regras.dinheiro(BigDecimal.ZERO,true));
        assertThrows(IllegalArgumentException.class,()->Regras.dinheiro(new BigDecimal("10000000000000.00"),false));
        assertEquals(new BigDecimal("-10.00"),Regras.dinheiro(new BigDecimal("-10"),false));
    }
    @Test void agendamentoPassadoEFinalizacaoDuplaSaoRejeitados() {
        Cliente c=new Cliente("Teste","11144477735","teste.cliente","Senha@2026");
        Funcionario f=new Funcionario("Atendente","teste.func","Senha@2026","Atendente");
        Contato contato=new Contato(c,f,Contato.Forma.EMAIL,"Teste",false);
        assertThrows(IllegalArgumentException.class,()->contato.agendar(LocalDate.now().minusDays(1)));
        contato.concluir();
        assertThrows(IllegalArgumentException.class,contato::concluir);
    }
}
