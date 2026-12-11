# Roteiro de estudo e apresentação

## Ideia central, em suas palavras

“O projeto organiza clientes, seus meios de contato, contas e investimentos, e mantém o histórico dos atendimentos feitos pelos funcionários. Usei a estrutura de Java e JPA que estudei no Gerenciador de Pedidos e adaptei o domínio ao cenário de investimentos da disciplina.”

Esta frase descreve a origem. Não afirme que a versão integral foi construída sem apoio: a documentação registra a assistência utilizada.

## Demonstração de aproximadamente 8 minutos

1. **Objetivo (1 minuto).** Explique o problema de misturar cliente, telefones, emails e atendimentos em uma planilha única.
2. **Modelo ER (2 minutos).** Mostre Cliente e suas coleções. Cada telefone tem um dono. Cada contato tem um cliente e um funcionário. O mesmo par pode aparecer em datas diferentes.
3. **Classes e banco (1 minuto).** Mostre a herança de Usuario e o mapeamento JOINED. Compare o CPF único com a PK interna.
4. **Programa (3 minutos).** Entre como `ana.demo`, consulte a ficha e solicite um contato com o ID de Carla exibido pelo sistema. Saia da conta. Entre como `carla.demo`, consulte o histórico de Ana (`11144477735`), agende esse ID e conclua o contato. Consulte o relatório. Os IDs dependem do banco: leia-os no menu em vez de presumir números fixos.
5. **Qualidade e limites (1 minuto).** Mostre os testes, explique por que usamos BigDecimal e por que inativamos usuários para preservar o histórico. Indique que é um protótipo acadêmico, sem transações financeiras reais.

## O que você deve conseguir responder

| Pergunta | Caminho para construir sua resposta |
|---|---|
| Por que separar Telefone e Email? | Cada coleção pode crescer independentemente; juntar ambas multiplica registros sem necessidade. |
| O que é chave estrangeira? | É a referência ao identificador de um registro existente em outra tabela. |
| Por que Contato tem ID próprio? | É um evento; o mesmo cliente pode ser atendido várias vezes pelo mesmo funcionário. |
| Cliente-Contato é N:N? | Não. Cada contato tem um cliente; Cliente-Contato é 1:N. Cliente-Funcionário é N:N por intermédio dos eventos. |
| Por que não usar CPF como número? | Pode começar com zero e não é usado em operações aritméticas. |
| Por que não usar double para dinheiro? | BigDecimal representa valores decimais e evita aproximações binárias em somas monetárias. |
| UML e ER são o mesmo desenho? | ER descreve os dados e suas restrições; UML de classes inclui estrutura e comportamento dos objetos. |
| Onde está a regra de permissão? | No SistemaService, não apenas na exibição das opções do menu. |
| O que faz @ManyToOne? | Mapeia vários registros da entidade atual para um registro da entidade referenciada. |
| Por que um ID e também CPF? | O ID é compartilhado na herança; CPF é a chave candidata de negócio, protegida por UNIQUE. |

## Percurso no IntelliJ

Abra nesta ordem: `Cliente.java`, `Contato.java`, `SistemaService.java`, `InvestimentoRepository.java`, `src/main/resources/db/schema.sql` e `SistemaIntegrationTest.java`.

Faça você mesmo três experimentos antes da entrega: adicionar um terceiro telefone; registrar dois contatos para o mesmo par; entrar com outro cliente e tentar acessar dados alheios pelo teste correspondente. Observe o efeito e explique o motivo.
