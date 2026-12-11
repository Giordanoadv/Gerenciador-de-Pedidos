# Correspondência com o material fornecido

Fonte: Gran Faculdade, Projeto Integrador: Modelagem de Dados e UML, Gabarito da Fase 2, 7 páginas. A coluna “situação” descreve esta solução, não uma aprovação acadêmica.

| Conteúdo do material | Evidência nesta versão | Situação |
|---|---|---|
| Entidades Cliente, Telefone, Email, Conta_Bancaria, Investimento, Funcionario e Contato (p. 1) | Entidades JPA, SQL e diagrama `01_modelo_er` | Implementado |
| PKs e FKs (pp. 1-4) | `sql/01_schema.sql` | Implementado; CPF único e ID interno são uma decisão documentada |
| Relacionamentos 1:N e N:N por Contato (p. 1) | ER, classes e testes de contatos repetidos | Implementado |
| Normalização e justificativa (pp. 1 e 4) | Relatório, seção de normalização de 1FN a 4FN | Documentado sob regras de negócio explicitadas |
| Script SQL (pp. 2-4) | Esquema, carga fictícia e consultas | PostgreSQL; H2 para demonstração local |
| Casos de uso (p. 5) | Vistas cliente/equipe e catálogo UC01-UC14 | Modelado e executável no terminal |
| Usuario e herança de Cliente, Funcionario e Administrador (pp. 5-7) | `Usuario`, JOINED e vista de classes de usuários | Implementado |
| Atributos, métodos e multiplicidades (pp. 5-7) | Duas vistas de classes e dicionário | Modelado; operações de aplicação ficam em SistemaService |
| Composição de telefones/emails (p. 7) | `orphanRemoval`, cascata e teste de remoção | Implementado |
| Associação Funcionario-Contato chamada de agregação no exemplo (p. 7) | Associação simples com FK obrigatória | Decisão justificada: autoria do evento não implica relação todo/parte |
| Configurar sistema e monitorar atividades, citados para Administrador (p. 6) | Não há módulo de configuração ou trilha de auditoria geral | Fora do protótipo; administração cobre usuários e relatórios |
| Lista de endereços citada em Cliente (p. 5) | Não há entidade Endereco no ER/SQL original nem nesta versão | Não implementado; foco nas sete entidades especificadas no banco |
| Atualizar investimento, citado como método (p. 6) | Registro e consulta estão disponíveis | Edição do investimento não incluída; valores cadastrados são preservados |

## Correções conceituais adotadas

- Cliente-Contato é **1:N** e Funcionario-Contato é **1:N**; a relação N:N é entre Cliente e Funcionario. O texto da p. 7 apresenta uma indicação inconsistente para Cliente-Contato.
- Um contato é um evento identificável. Não se usa UNIQUE(cliente_id,funcionario_id), pois isso impediria atendimentos repetidos.
- Agregação UML não é utilizada apenas porque um funcionário participa de contatos. Há associação e preservação do histórico.
- As consultas e gravações são coordenadas por um serviço; entidades mantêm estado e regras do próprio objeto. Isso evita dependência de repositórios dentro de entidades.
- Saldo pode ser negativo, representando um saldo informado. Valor de investimento deve ser positivo. Não há regras reais de crédito ou rentabilidade.

## O que depende de orientações não fornecidas

Formato de envio, extensão do relatório, rubrica de avaliação, requisitos de fases anteriores e aceitação de reaproveitamento/assistência. A falta de resposta do curso não é tratada como autorização formal. O tema de investimentos foi adotado para aproximar a entrega do exemplo disponível.
