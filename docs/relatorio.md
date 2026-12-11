# Gestão de Investimentos e Contatos

Projeto Integrador: Modelagem de Dados e UML - Fase 2

**Discente:** Giordano Bruno Carvalho Alencar  
**Curso:** Ciência da Computação - Gran Faculdade  
**Base técnica:** repositório Gerenciador-de-Pedidos  
**Versão:** 11 de dezembro de 2026 - São José de Ribamar/MA

<!-- pagebreak -->

## 1. Contexto, objetivo e origem

O projeto propõe um sistema acadêmico para organizar clientes, meios de contato, contas bancárias, investimentos e interações realizadas por funcionários. Seu objetivo é demonstrar modelagem relacional, normalização e UML, apoiadas por um protótipo Java que permite cadastrar, consultar e relacionar essas informações.

A referência acadêmica disponível é o documento **Projeto Integrador: Modelagem de Dados e UML - Gabarito da Fase 2**, da Gran Faculdade, com sete páginas. Ele apresenta uma possível solução para o cenário de investimentos. Este relatório utiliza esse cenário como referência; não presume acesso ao enunciado completo, às entregas anteriores ou à rubrica de avaliação.

O ponto de partida técnico foi o projeto de estudo **Gerenciador de Pedidos**, mantido pelo discente no GitHub durante a aprendizagem na Alura. Foram aproveitados o uso de Java, Maven, Spring Boot, entidades JPA e interfaces de repositório. A estrutura inicial de Produto, Pedido e Categoria foi substituída, nesta versão separada, pelo domínio financeiro e de atendimento. Não se trata apenas de trocar nomes de classes: as entidades, associações, consultas, regras e documentação foram elaboradas para o novo problema.

A adaptação do código, a elaboração dos diagramas e da documentação e a preparação dos testes receberam assistência do ChatGPT. O discente deve revisar, compreender e apresentar a solução. A origem do projeto e a assistência utilizada são registradas para não atribuir ao trabalho uma autoria ou um processo de elaboração diferente do que ocorreu.

**Objetivo geral:** construir e justificar um modelo de dados consistente e representá-lo por diagramas UML, demonstrando sua aplicação em um programa local.

**Objetivos específicos:** identificar entidades e atributos; estabelecer PKs, FKs e cardinalidades; analisar dependências funcionais e multivaloradas; elaborar casos de uso e classes; produzir SQL executável; e verificar integridade, permissões e comportamento dos principais fluxos.

**Limite do domínio:** contas e investimentos são registros informados para estudo. O protótipo não movimenta dinheiro, não consulta bancos reais e não calcula rendimentos. Os nomes e dados usados na demonstração são fictícios e não correspondem a cadastros fornecidos por clientes reais.

## 1.1 Organização da entrega

| Componente | Local no projeto |
|---|---|
| Estrutura do banco | `sql/01_schema.sql` |
| Dados fictícios e consultas | `sql/02_dados_exemplo.sql` e `sql/03_consultas.sql` |
| Código e testes Java | `src/main/java` e `src/test/java` |
| Diagramas editáveis e imagens | `docs/diagramas` |
| Relatório e roteiro de apresentação | `docs/relatorio.md` e `docs/guia_apresentacao.md` |
| Correspondência com o material | `docs/rastreabilidade.md` |

<!-- pagebreak -->

## 2. Requisitos e regras de negócio

O levantamento abaixo traduz o cenário do gabarito em regras explícitas para esta solução. Onde o documento não define uma condição, a escolha adotada é apresentada como decisão de projeto.

| Código | Regra adotada |
|---|---|
| RN01 | Cada cliente tem CPF único, armazenado como texto de 11 dígitos. A aplicação valida os dígitos verificadores. |
| RN02 | Um cliente pode ter zero ou vários telefones, emails, contas, investimentos e contatos. |
| RN03 | Cada telefone, email, conta e investimento pertence a exatamente um cliente. Contas conjuntas ficam fora do modelo. |
| RN04 | Um contato relaciona exatamente um cliente e um funcionário. O mesmo par pode aparecer em vários eventos. |
| RN05 | Cada usuário da aplicação pertence a um único perfil: cliente, funcionário ou administrador. |
| RN06 | O cliente consulta e altera apenas os próprios dados pessoais e solicita contatos para si. |
| RN07 | Funcionários e administradores cadastram dados financeiros e consultam o relatório de clientes. |
| RN08 | Um funcionário registra atendimentos em seu nome e agenda/conclui os contatos atribuídos a ele. O administrador pode coordenar contatos da equipe. |
| RN09 | Somente o administrador cadastra funcionários e ativa ou inativa usuários. Ele não altera o próprio status. |
| RN10 | Investimentos têm valor positivo e até duas casas decimais. Saldo bancário pode ser negativo, pois representa um valor informado. |
| RN11 | Contatos podem estar solicitados, agendados ou realizados. Um contato realizado não pode ser reagendado. |
| RN12 | Usuários são inativados para preservar o histórico. FKs bloqueiam a exclusão de clientes/funcionários com vínculos históricos protegidos. |

### 2.1 Requisitos funcionais

O sistema permite cadastro e autenticação de clientes, manutenção de telefones e emails, consulta da carteira, solicitação de contatos, cadastro de contas e investimentos pela equipe, registro de atendimentos, agendamento, conclusão de contatos e emissão de relatório consolidado. A administração cobre cadastro de funcionários e gerenciamento do status dos usuários.

### 2.2 Requisitos de qualidade

Valores monetários usam `BigDecimal` no Java e `NUMERIC(15,2)` no banco. As operações de serviço são transacionais. Senhas são armazenadas como derivação PBKDF2 com salt aleatório; a senha em texto não é gravada. As configurações PostgreSQL usam variáveis de ambiente. Regras de acesso ficam no serviço, e não somente na exibição das opções do menu.

O H2 em arquivo permite executar a demonstração sem instalar um servidor. O perfil PostgreSQL utiliza o mesmo DDL e foi testado separadamente. A aplicação valida o esquema existente, sem depender da geração automática de tabelas pelo Hibernate.

<!-- landscape -->

## 3. Modelo entidade-relacionamento

![Modelo ER completo](diagramas/01_modelo_er.svg)

As sete entidades principais do material foram preservadas. `usuario` e `administrador` completam o mapeamento da herança apresentada na parte UML. As subclasses compartilham a chave da tabela `usuario`. O asterisco identifica campo obrigatório; PK, FK e UQ representam chave primária, estrangeira e restrição de unicidade. A página seguinte detalha as decisões e o dicionário.

<!-- portrait -->

## 3.1 Chaves, cardinalidades e decisões

| Relação | Cardinalidade | Efeito no banco |
|---|---|---|
| Cliente - Telefone / Email | 1 para 0..N | FK obrigatória no dependente; exclusão em cascata. |
| Cliente - ContaBancaria / Investimento | 1 para 0..N | FK obrigatória; exclusão do pai restrita. |
| Cliente - Contato | 1 para 0..N | Cada evento referencia um cliente. |
| Funcionario - Contato | 1 para 0..N | Cada evento referencia um funcionário. |
| Cliente - Funcionario | N:N por Contato | Atendimentos repetidos têm IDs diferentes. |
| Usuario - cada especialização | 1 para 0..1 | PK da subclasse também é FK para Usuario. |

**Identidade do cliente.** O exemplo usa CPF como chave primária. Nesta solução, a PK é um ID interno compartilhado na herança `JOINED`, enquanto CPF permanece único e obrigatório. CPF continua sendo chave candidata e identificador de negócio. Essa diferença está documentada, sem afirmar que as estruturas são idênticas.

**Identidade do contato.** Um ID independente identifica cada evento. Não há restrição de unicidade para o par cliente/funcionário, pois ela impediria registrar mais de um atendimento entre as mesmas pessoas. A relação N:N existe entre cliente e funcionário; cada ligação com Contato é 1:N.

**Herança.** A aplicação cria um usuário em exatamente uma subclasse. O SQL com FKs individuais não garante, isoladamente, a exclusividade e a totalidade dessa especialização. Manipulações SQL externas devem respeitar a regra; uma implementação que expusesse escrita direta exigiria proteção adicional para essa condição.

**Unicidades.** Login e CPF são únicos. Um telefone ou email não se repete para o mesmo cliente. A combinação cliente, banco, agência e número da conta também é única. Esses critérios não impedem que clientes diferentes compartilhem um telefone familiar ou um email, conforme a regra adotada.

**Preservação do histórico.** Telefones e emails são partes do cadastro e podem ser removidos individualmente. Contas, investimentos e contatos são registros preservados. As referências a esses registros bloqueiam a exclusão do cliente; a operação disponível no menu é inativação do usuário.

**Datas dos contatos.** Antes da realização, `data_contato` indica a abertura da solicitação. Ao concluir o atendimento, passa a representar sua realização. `data_agendada` guarda a data combinada e é conservada na conclusão. Este modelo não mantém a data de abertura separada após a conclusão; isso seria uma extensão para auditoria detalhada.

<!-- pagebreak -->

## 3.2 Dicionário de dados

Todos os IDs são `BIGINT`. O ID de Usuario e os IDs dos registros dependentes são gerados por identidade. Nos subtipos, o ID é herdado. Campos são obrigatórios salvo `contato.data_agendada`.

### usuario

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK gerada por identidade. |
| nome | VARCHAR(100) | Nome de exibição. |
| login | VARCHAR(60) | Único; normalizado em minúsculas. |
| senha_hash | VARCHAR(200) | Iterações, salt e derivação PBKDF2. |
| ativo | BOOLEAN | Define se o acesso está habilitado. |

### cliente

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK e FK para Usuario. |
| cpf | VARCHAR(11) | Único; texto sem máscara. |

### funcionario

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK e FK para Usuario. |
| cargo | VARCHAR(60) | Cargo informado no cadastro. |

### administrador

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK e FK para Usuario. |

### telefone

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK gerada. |
| cliente_id | BIGINT | FK obrigatória para Cliente. |
| numero | VARCHAR(15) | 10 a 15 dígitos; único por cliente. |
| tipo | VARCHAR(20) | CELULAR, RESIDENCIAL ou COMERCIAL. |

### email

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK gerada. |
| cliente_id | BIGINT | FK obrigatória para Cliente. |
| endereco | VARCHAR(150) | Único por cliente; normalizado em minúsculas. |

### conta_bancaria

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK gerada. |
| cliente_id | BIGINT | FK obrigatória; exclusão restrita. |
| banco | VARCHAR(60) | Nome do banco informado. |
| agencia | VARCHAR(10) | Identificador textual da agência. |
| numero | VARCHAR(20) | Identificador textual da conta. |
| saldo | NUMERIC(15,2) | Saldo informado, inclusive negativo. |
| data_saldo | DATE | Data de referência, não futura na aplicação. |

### investimento

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK gerada. |
| cliente_id | BIGINT | FK obrigatória; exclusão restrita. |
| tipo | VARCHAR(30) | CDB, TESOURO_DIRETO, ACOES, FUNDOS ou OUTRO. |
| valor_investido | NUMERIC(15,2) | Valor estritamente positivo. |

### contato

| Campo | Tipo | Significado / restrição |
|---|---|---|
| id | BIGINT | PK gerada por evento. |
| cliente_id | BIGINT | FK obrigatória para Cliente. |
| funcionario_id | BIGINT | FK obrigatória para Funcionario. |
| forma | VARCHAR(20) | TELEFONE, EMAIL, PRESENCIAL ou VIDEO. |
| data_contato | DATE | Abertura; recebe a data de realização ao concluir. |
| produto_assunto | VARCHAR(200) | Descrição do assunto. |
| status | VARCHAR(20) | SOLICITADO, AGENDADO ou REALIZADO. |
| data_agendada | DATE | Opcional; obrigatória para AGENDADO. |


<!-- pagebreak -->

## 4. Normalização dos dados

O gabarito não fornece a tabela original não normalizada. Para explicar o processo, utiliza-se uma relação hipotética construída para este relatório, sem atribuí-la ao enunciado da instituição:

`AtendimentoBruto(CPF, NomeCliente, {Telefones}, {Emails}, {Contas}, {Investimentos}, {Contatos e Funcionários})`.

As expressões entre chaves representam coleções, não valores atômicos. Em uma planilha, esse formato tenderia a gerar colunas como telefone1/telefone2 ou listas separadas por vírgula. Um limite fixo de colunas dificultaria cadastrar novos meios de contato.

### 4.1 Primeira Forma Normal - 1FN

Cada atributo deve armazenar um valor do domínio escolhido e cada registro precisa ser identificável. Telefones, emails, contas, investimentos e contatos são transformados em registros próprios. Um campo de email contém um endereço; uma linha de investimento contém um investimento.

CPF, telefone, agência e número de conta são textos, pois representam identificadores e podem conter zeros à esquerda. Guardar um CPF como texto não viola atomicidade. A atomicidade depende do domínio do atributo, e não de o tipo ser numérico.

### 4.2 Segunda Forma Normal - 2FN

Após tornar os valores atômicos, ainda seria possível produzir uma grande relação com uma chave composta que combinasse cliente, telefone, email, conta e contato. Nesse caso, o nome do cliente dependeria somente do identificador do cliente, e não de toda a chave composta; os dados da conta dependeriam somente do identificador da conta.

Essas dependências parciais motivam a separação por entidade. No modelo final, os atributos não chave de Telefone dependem do seu ID; os de ContaBancaria dependem do ID da conta; e os de Contato dependem do ID do evento. Colocar um ID artificial em uma tabela única, sem analisar as dependências do domínio, não resolveria automaticamente a redundância.

### 4.3 Terceira Forma Normal - 3FN

Evita-se armazenar em Contato o nome do cliente e do funcionário. Esses nomes são obtidos por suas referências a Usuario. Assim, atualizar o nome de um funcionário não exige alterar todas as linhas do histórico. Em Investimento, não se repetem CPF, login ou nome do cliente.

Os campos da tabela Usuario dependem de seu ID, e login é também único. Em Cliente, ID e CPF são identificadores candidatos. Tipo de investimento, forma de contato e status são valores de domínio controlados, não descrições duplicadas de outras entidades cadastráveis.

<!-- pagebreak -->

### 4.4 Quarta Forma Normal - 4FN

Telefones e emails são coleções independentes do cliente. Em uma relação que misturasse CPF, telefone e email, um cliente com dois telefones e três emails poderia exigir seis combinações para representar as mesmas informações. A inclusão de um terceiro telefone exigiria repetir cada email para esse novo número.

As dependências multivaloradas consideradas são `Cliente ->> Telefone` e `Cliente ->> Email`. Como telefone e email não dependem um do outro, a decomposição em tabelas separadas evita esse produto de combinações: são duas linhas em Telefone e três em Email, além do cadastro do cliente.

O mesmo cuidado é aplicado a contas, investimentos e eventos de contato. Não se produz uma tabela de combinações entre essas coleções. Sob as regras assumidas, não se identificam dependências multivaloradas não triviais remanescentes cujo determinante não seja uma superchave. Essa conclusão se limita às regras explicitadas; novos requisitos podem exigir revisar a normalização.

### 4.5 Dependências e anomalias evitadas

| Dependência principal | Onde fica | Anomalia evitada |
|---|---|---|
| IDUsuario determina nome, login, senha e status | Usuario | Repetir dados de acesso em cada atendimento. |
| IDCliente e CPF identificam o cliente | Cliente | Duplicar uma pessoa pelo mesmo CPF. |
| IDConta determina banco, agência, número, saldo e data | ContaBancaria | Repetir saldo em cada contato. |
| IDInvestimento determina cliente, tipo e valor | Investimento | Multiplicar valores ao combinar coleções. |
| IDContato determina cliente, funcionário, forma, data e assunto | Contato | Sobrescrever atendimentos anteriores. |
| Cliente possui vários telefones e vários emails independentes | Telefone e Email | Repetir combinações entre telefone e email. |

**Inserção:** um cliente pode ser cadastrado antes de possuir conta ou investimento. **Atualização:** um telefone é alterado por manutenção do seu registro, sem repetir a modificação em todos os contatos. **Exclusão:** retirar um email do cadastro não elimina a pessoa ou seu histórico financeiro.

O relatório agregado consulta totais de investimentos e quantidades de contatos separadamente. Uma junção indiscriminada entre investimentos, telefones e contatos multiplicaria linhas e poderia apresentar valores incorretos, mesmo com tabelas normalizadas.

<!-- pagebreak -->

## 5. UML - casos de uso do cliente

![Casos de uso do cliente](diagramas/02_casos_cliente.svg)

O visitante pode cadastrar um cliente. Após autenticação, o cliente consulta sua carteira, mantém seus meios de contato e solicita atendimento. A aplicação impede que um cliente consulte ou altere a carteira de outro.

Os casos de uso são apresentados em duas vistas para facilitar a leitura. A autenticação é uma precondição dos casos protegidos; não se introduz uma relação `include` ou `extend` apenas para conectar todas as operações a um login.

<!-- pagebreak -->

## 5.1 UML - casos de uso da equipe

![Casos de uso da equipe](diagramas/03_casos_equipe.svg)

A generalização de atores representa permissões: o administrador pode executar as operações da equipe e possui operações adicionais. Isso não significa que a classe Administrador herde de Funcionario. No modelo de classes, ambos herdam diretamente de Usuario.

<!-- pagebreak -->

## 5.2 Catálogo de casos de uso

| Código | Caso de uso e resultado |
|---|---|
| UC01 | Cadastrar cliente: nome, CPF, login e senha válidos geram um cadastro único. |
| UC02 | Entrar e alterar senha: usuário ativo acessa seu perfil; alteração exige a senha atual. |
| UC03 | Atualizar dados pessoais: cliente modifica nome e mantém seus telefones/emails. |
| UC04 | Consultar contas e investimentos: exibe registros e total investido do próprio cliente. |
| UC05 | Consultar histórico: lista eventos, funcionário, forma, assunto, datas e status. |
| UC06 | Solicitar contato: cliente escolhe um funcionário ativo, forma e assunto. |
| UC07 | Gerenciar dados de clientes: equipe consulta cadastros e mantém dados pessoais. |
| UC08 | Cadastrar conta e atualizar saldo: equipe registra conta e data de referência do saldo. |
| UC09 | Cadastrar e consultar investimentos: equipe informa tipo e valor positivo. |
| UC10 | Registrar contato realizado: equipe registra um atendimento com identidade própria. |
| UC11 | Agendar e concluir contato: responsável ou administrador coordena o atendimento. |
| UC12 | Gerar relatório: total investido e número de contatos são agrupados por cliente. |
| UC13 | Cadastrar funcionário: administrador cria usuário de equipe e informa cargo. |
| UC14 | Listar e ativar/inativar usuários: administrador mantém acesso sem apagar o histórico. |

### Exemplo detalhado - UC06 / UC11

**Precondições:** cliente e funcionário estão cadastrados e ativos; o cliente está autenticado. **Entrada:** funcionário escolhido, forma de atendimento e assunto.

**Fluxo principal:** o cliente solicita atendimento; o sistema cria um Contato com status SOLICITADO; o funcionário responsável agenda uma data atual ou futura; o status passa a AGENDADO; após o atendimento, o funcionário conclui o evento e o status passa a REALIZADO. O histórico mantém o registro e o vínculo com os participantes.

**Alternativas:** a equipe pode concluir uma solicitação sem agendamento prévio; um agendamento ainda não realizado pode ser remarcado; o administrador pode coordenar os contatos da equipe.

**Exceções:** funcionário inexistente/inativo, data passada, contato já realizado ou tentativa de alteração por funcionário diferente do responsável. A operação é recusada e a transação correspondente é desfeita.

<!-- pagebreak -->

## 6. UML - classes de usuários e cadastro

![Classes de usuários](diagramas/04_classes_usuarios.svg)

Usuario concentra ID, nome, login, senha derivada e status. Cliente, Funcionario e Administrador especializam essa classe. O JPA usa a estratégia JOINED, com uma tabela para a base e tabelas para os atributos das subclasses.

Cliente mantém coleções de Telefone e Email. O losango preenchido representa composição: cada dependente pertence a um único cliente. A remoção da coleção é acompanhada por `orphanRemoval`, e a FK permite excluir os dependentes quando a exclusão do cadastro é válida.

As operações de consulta e os casos de uso são coordenados por SistemaService. Getters, construtores e detalhes repetitivos foram omitidos dos diagramas para destacar estrutura e comportamento relevantes.

<!-- pagebreak -->

## 6.1 UML - classes financeiras e atendimentos

![Classes financeiras e contatos](diagramas/05_classes_financeiro_contatos.svg)

As duas vistas de classes descrevem o mesmo sistema. Cliente e Funcionario reaparecem aqui apenas para contextualizar as associações. Seus atributos herdados estão na vista anterior.

ContaBancaria e Investimento são associados ao cliente; Contato se associa ao cliente e ao funcionário. A identificação própria de cada Contato permite vários eventos entre o mesmo par. Dinheiro usa BigDecimal, e as datas utilizam LocalDate.

Foi adotada associação simples entre Funcionario e Contato. Participar de um atendimento não caracteriza, por si só, uma relação todo/parte. Por isso, não se utiliza agregação de losango vazio somente para reproduzir a terminologia do exemplo. Já a composição de telefones e emails possui regra de ciclo de vida explícita.

### Responsabilidades de aplicação

| Elemento | Responsabilidade |
|---|---|
| MenuConsole | Ler entradas, apresentar opções e informar o resultado. |
| SistemaService | Validar permissões, coordenar entidades e delimitar transações. |
| Entidades | Manter estado e regras locais, como dinheiro e transição de status. |
| Repositórios | Persistir e consultar entidades por JPA/JPQL. |
| Schema SQL | Impor PKs, FKs, unicidades, obrigatoriedade e verificações. |

<!-- pagebreak -->

## 7. Diagrama complementar - estados do contato

![Estados do contato](diagramas/06_estados_contato.svg)

Esta vista complementa os diagramas solicitados no material. Um registro pode nascer como solicitação do cliente ou como atendimento realizado pela equipe. Um contato realizado é terminal para edição de status neste protótipo.

Um atendimento pode ser concluído antes da data agendada se a equipe efetivamente antecipar a interação. A data agendada continua registrada como referência e a data de realização recebe o dia da conclusão. Cancelamento, horário exato e histórico de remarcações não fazem parte deste modelo.

## 7.1 Exemplo rastreável

Na demonstração, Ana possui dois telefones, dois emails, uma conta e dois investimentos. Carla registra um contato com ela. Ana pode solicitar outro atendimento com Carla; esse novo evento recebe outro ID. Nenhum investimento, telefone ou email é duplicado para representar esse contato adicional.

O relatório inicial exibe R$ 3.000,30 investidos, resultado de R$ 1.000,10 mais R$ 2.000,20. O número de meios de contato não altera a soma financeira. O teste de agregação verifica exatamente essa independência.

<!-- landscape -->

## 7.2 Diagrama complementar - sequência de registro

![Sequência de registro](diagramas/07_sequencia_contato.svg)

A sequência destaca a operação de registro e omite consultas auxiliares aos repositórios de usuários/clientes para manter a vista legível. A autenticação já ocorreu. A transação é concluída antes de o serviço devolver o resultado ao menu; falhas de validação ou integridade são apresentadas como recusa da operação.

<!-- portrait -->

## 8. Implementação, execução e validação

O projeto utiliza Java 21, Spring Boot 4.1.2, Maven Wrapper 3.10.0, Spring Data JPA, PostgreSQL e H2. As versões de Boot e Maven mantêm a linha já utilizada na base de estudo e foram verificadas pela compilação desta versão.

O modo padrão utiliza H2 em arquivo para persistir a demonstração local. O perfil PostgreSQL recebe DB_URL, DB_USER e DB_PASSWORD por variáveis de ambiente. O SQL da aplicação é igual ao arquivo de entrega `sql/01_schema.sql`. O Hibernate usa `ddl-auto=validate`, de modo que divergências relevantes de tabelas e colunas são detectadas na inicialização.

### Execução

```bash
./mvnw clean verify
java -jar target/integrador-investimentos-1.0.0.jar
```

Para apresentação sem entrada interativa, acrescente `--app.demonstracao=true` ao comando Java, usando a base fictícia inicial. O README explica o perfil PostgreSQL e as credenciais públicas de demonstração. Nenhuma credencial pessoal do repositório de origem foi incorporada à versão adaptada.

### Resultados observados em 11/12/2026

| Verificação | Resultado |
|---|---|
| Compilação e empacotamento com JDK 21 | Concluídos. |
| Testes automáticos usando H2 | 14 testes; zero falhas, erros ou ignorados. |
| Mesmos testes usando PostgreSQL 16.6 | 14 testes; zero falhas, erros ou ignorados. |
| Esquema SQL executado duas vezes | Nove tabelas; reexecução sem duplicação de estrutura. |
| Carga fictícia SQL executada duas vezes | Cinco usuários; carga de exemplo sem duplicação. |
| Arquivo de consultas SQL | Executado no PostgreSQL. |
| Demonstração automática | Carteira e histórico exibidos; total de R$ 3.000,30. |
| Fluxo do menu | Solicitação, agendamento e conclusão realizados sem erro. |

Os testes cobrem autenticação, acesso a dados próprios, administração, CPF/login duplicados, composição, cálculos decimais, contatos repetidos, responsável pelo contato, FK inválida e proteção contra exclusão de histórico. São verificações do protótipo, não certificação de segurança ou de adequação a um sistema financeiro real.

<!-- pagebreak -->

## 9. Correspondência com o gabarito e limites

As sete entidades do modelo de banco apresentado no material, suas principais relações, o script SQL e as vistas UML estão representados nesta entrega. O documento de rastreabilidade no repositório identifica a localização das evidências e as diferenças adotadas.

As principais adaptações são: PK interna de Cliente com CPF único; inclusão de Usuario e Administrador no esquema para refletir a herança; uso de BigDecimal/NUMERIC; guarda de senhas derivadas; permissões por perfil; e status de atendimento para tornar executáveis a solicitação e o agendamento presentes nos casos de uso.

Alguns elementos citados no exemplo não foram implementados como módulos completos: configuração global e monitoramento de atividades do administrador; lista de endereços de Cliente; e alteração de um investimento já registrado. O administrador implementado gerencia usuários e relatórios; os investimentos são cadastrados e consultados. Essas limitações não são apresentadas como funcionalidades prontas.

O texto da página 7 do gabarito menciona Cliente-Contato como N:N, embora o próprio SQL atribua apenas um cliente a cada contato. Esta solução utiliza a interpretação consistente com as FKs: Cliente-Contato e Funcionario-Contato são 1:N, resultando em N:N entre Cliente e Funcionario por meio dos eventos.

Não foi recebida confirmação institucional sobre aproveitamento de projetos anteriores. A adoção do tema de investimentos aproxima o trabalho do exemplo disponível, mas não equivale a autorização formal ou garantia de nota. Formato de envio, requisitos de outras fases e critérios adicionais devem ser confrontados com as instruções da plataforma quando estiverem disponíveis.

## 10. Referências e materiais consultados

1. GRAN FACULDADE. **Projeto Integrador: Modelagem de Dados e UML - Gabarito da Fase 2.** Material fornecido pelo discente, 7 páginas, sem data editorial identificada. Utilizado como referência; o PDF licenciado não é redistribuído no repositório.

2. ALENCAR, Giordano Bruno Carvalho. **Gerenciador-de-Pedidos.** Projeto de estudo ligado à aprendizagem na Alura. Repositório: https://github.com/Giordanoadv/Gerenciador-de-Pedidos. Base consultada: commit f2c0ba91b19ba9d93c3e7dbb9f24d0074c68a01b.

3. OBJECT MANAGEMENT GROUP. **Unified Modeling Language, versão 2.5.1.** https://www.omg.org/spec/UML/2.5.1. Referência de notação UML.

4. POSTGRESQL GLOBAL DEVELOPMENT GROUP. **PostgreSQL Documentation - Constraints.** https://www.postgresql.org/docs/current/ddl-constraints.html. Referência sobre restrições relacionais.

Código, fontes dos diagramas e relatório editável acompanham esta versão. O roteiro de apresentação foi preparado para que o discente consiga demonstrar os fluxos e justificar as decisões de modelagem.

<!-- pagebreak -->

## Anexo A - Script de criação das tabelas

O DDL a seguir é o mesmo entregue em `sql/01_schema.sql` e carregado pela aplicação. Crie e selecione um banco dedicado antes da execução. As linhas podem ser quebradas apenas visualmente neste PDF; utilize o arquivo SQL para executar.

```sql
-- Projeto Integrador: Gestão de Investimentos e Contatos
-- PostgreSQL 16+; compatível com H2 em MODE=PostgreSQL para demonstração.
-- Executar em banco vazio dedicado. IF NOT EXISTS permite a reexecução;
-- não substitui migrações de alterações futuras de estrutura.
CREATE TABLE IF NOT EXISTS usuario (
 id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 nome VARCHAR(100) NOT NULL CHECK (CHAR_LENGTH(TRIM(nome)) > 0),
 login VARCHAR(60) NOT NULL UNIQUE,
 senha_hash VARCHAR(200) NOT NULL,
 ativo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE IF NOT EXISTS cliente (
 id BIGINT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
 cpf VARCHAR(11) NOT NULL UNIQUE CHECK (CHAR_LENGTH(cpf) = 11)
);
CREATE TABLE IF NOT EXISTS funcionario (
 id BIGINT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE,
 cargo VARCHAR(60) NOT NULL
);
CREATE TABLE IF NOT EXISTS administrador (
 id BIGINT PRIMARY KEY REFERENCES usuario(id) ON DELETE CASCADE
);
CREATE TABLE IF NOT EXISTS telefone (
 id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 cliente_id BIGINT NOT NULL REFERENCES cliente(id) ON DELETE CASCADE,
 numero VARCHAR(15) NOT NULL,
 tipo VARCHAR(20) NOT NULL CHECK (tipo IN ('CELULAR','RESIDENCIAL','COMERCIAL')),
 CONSTRAINT uq_telefone_cliente UNIQUE (cliente_id,numero)
);
CREATE TABLE IF NOT EXISTS email (
 id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 cliente_id BIGINT NOT NULL REFERENCES cliente(id) ON DELETE CASCADE,
 endereco VARCHAR(150) NOT NULL,
 CONSTRAINT uq_email_cliente UNIQUE (cliente_id,endereco)
);
CREATE TABLE IF NOT EXISTS conta_bancaria (
 id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 cliente_id BIGINT NOT NULL REFERENCES cliente(id) ON DELETE RESTRICT,
 banco VARCHAR(60) NOT NULL,
 agencia VARCHAR(10) NOT NULL,
 numero VARCHAR(20) NOT NULL,
 saldo NUMERIC(15,2) NOT NULL,
 data_saldo DATE NOT NULL,
 CONSTRAINT uq_conta_cliente UNIQUE (cliente_id,banco,agencia,numero)
);
CREATE TABLE IF NOT EXISTS investimento (
 id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 cliente_id BIGINT NOT NULL REFERENCES cliente(id) ON DELETE RESTRICT,
 tipo VARCHAR(30) NOT NULL CHECK (tipo IN ('CDB','TESOURO_DIRETO','ACOES','FUNDOS','OUTRO')),
 valor_investido NUMERIC(15,2) NOT NULL CHECK (valor_investido > 0)
);
CREATE TABLE IF NOT EXISTS contato (
 id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
 cliente_id BIGINT NOT NULL REFERENCES cliente(id) ON DELETE RESTRICT,
 funcionario_id BIGINT NOT NULL REFERENCES funcionario(id) ON DELETE RESTRICT,
 forma VARCHAR(20) NOT NULL CHECK (forma IN ('TELEFONE','EMAIL','PRESENCIAL','VIDEO')),
 data_contato DATE NOT NULL,
 produto_assunto VARCHAR(200) NOT NULL,
 status VARCHAR(20) NOT NULL CHECK (status IN ('SOLICITADO','AGENDADO','REALIZADO')),
 data_agendada DATE,
 CONSTRAINT ck_agendamento CHECK (status <> 'AGENDADO' OR data_agendada IS NOT NULL)
);
CREATE INDEX IF NOT EXISTS ix_conta_cliente ON conta_bancaria(cliente_id);
CREATE INDEX IF NOT EXISTS ix_investimento_cliente ON investimento(cliente_id);
CREATE INDEX IF NOT EXISTS ix_contato_cliente_data ON contato(cliente_id,data_contato);
CREATE INDEX IF NOT EXISTS ix_contato_funcionario ON contato(funcionario_id);
```
