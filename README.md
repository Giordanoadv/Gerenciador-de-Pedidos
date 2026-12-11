# Projeto Integrador - Gestão de Investimentos e Contatos

Adaptação acadêmica do **Gerenciador de Pedidos**, de Giordano Bruno Carvalho Alencar, para o cenário do material **Projeto Integrador: Modelagem de Dados e UML - Gabarito da Fase 2**, da Gran Faculdade.

O repositório de origem foi usado como base de organização em Java/Spring Data JPA. O domínio foi refeito para clientes, funcionários, contatos, contas e investimentos. A versão original de pedidos permanece no histórico e na branch `master`.

## Comece aqui

- [Relatório editável](docs/relatorio.md): contexto, requisitos, normalização e decisões.
- [Mapa entre o material e a entrega](docs/rastreabilidade.md).
- [Roteiro para estudar e apresentar](docs/guia_apresentacao.md).
- [Validação executada](docs/validacao.md).
- [Diagramas UML e ER](docs/diagramas): fontes PlantUML e imagens SVG.
- [SQL](sql): estrutura, dados fictícios e consultas.
- [Orientações de entrega](INSTRUCOES_DE_ENTREGA.md).

## Executar no Mac, Linux ou Windows

Requisito: **JDK 21**. O Maven Wrapper baixa o Maven na primeira execução; é necessário acesso à internet para as dependências.

```bash
# No diretório que contém pom.xml
chmod +x mvnw
./mvnw clean verify
java -jar target/integrador-investimentos-1.0.0.jar
```

No Windows, use `mvnw.cmd clean verify`. No IntelliJ, abra `pom.xml`, selecione JDK 21 e execute `IntegradorApplication`.

O modo padrão usa **H2 em arquivo**, em `dados/integrador.mv.db`, e mantém os dados entre execuções. Esses arquivos são locais e não são versionados. Ele executa o mesmo DDL utilizado no PostgreSQL em modo compatível. O JPA valida o esquema: não é utilizado `ddl-auto=update`.

Uma base completamente vazia recebe dados fictícios:

| Perfil | Login | Senha de demonstração |
|---|---|---|
| Cliente | `ana.demo` ou `bruno.demo` | `Demo@2026` |
| Funcionário | `carla.demo` ou `diego.demo` | `Demo@2026` |
| Administrador | `admin.demo` | `Demo@2026` |

O menu pede CPF apenas à equipe. O cliente autenticado acessa automaticamente o próprio cadastro. A carga inicial não se repete quando já existem usuários. A senha pode aparecer ao digitar em consoles de IDE que não fornecem `System.console()`; em terminal compatível, ela é ocultada.

Demonstração automática, sem digitar no menu:

```bash
java -jar target/integrador-investimentos-1.0.0.jar --app.demonstracao=true
```

Essa demonstração usa as contas acima; execute-a em uma base didática com a carga inicial preservada. O total inicial de investimentos de Ana é **3000,30**.

## Usar PostgreSQL

1. Crie um banco vazio chamado `integrador_investimentos`, por exemplo em pgAdmin ou com `createdb`.
2. Defina as variáveis para sua instalação. Os valores abaixo são exemplos, não credenciais reais:

```bash
export DB_URL='jdbc:postgresql://localhost:5432/integrador_investimentos'
export DB_USER='seu_usuario'
export DB_PASSWORD='sua_senha_local'
java -jar target/integrador-investimentos-1.0.0.jar --spring.profiles.active=postgres --app.demo=true
```

O perfil PostgreSQL desliga a carga fictícia por padrão. `--app.demo=true` habilita-a explicitamente em uma base dedicada à apresentação. Depois da primeira execução, ela não duplica registros. Esta é uma aplicação acadêmica local; os usuários de demonstração não se destinam a um serviço publicado.

Alternativamente, execute os arquivos em ordem em um editor SQL conectado ao banco:

```text
sql/01_schema.sql
sql/02_dados_exemplo.sql
sql/03_consultas.sql
```

O SQL não cria nem apaga o banco. `CREATE TABLE IF NOT EXISTS` permite reexecução, mas não migra tabelas antigas incompatíveis: utilize um banco próprio para o integrador.

## Funcionalidades

- Cadastro e autenticação de clientes; alteração de senha e dados pessoais.
- Telefones e emails múltiplos, independentes e vinculados ao cliente.
- Cadastro de contas, atualização de saldo e registro de investimentos pela equipe.
- Consulta da carteira e histórico de contatos.
- Solicitação, agendamento e conclusão de contatos.
- Relatório com total investido e quantidade de contatos por cliente.
- Cadastro de funcionários e ativação/inativação de usuários pelo administrador.

Não há movimentação real de dinheiro, integração bancária nem cálculo de rendimento. Uma conta é um registro de banco, agência, número e saldo informado, não uma conta operacional do sistema.

## Organização

`MenuConsole` coleta as entradas. `SistemaService` aplica regras e permissões em transações. As entidades representam o domínio. Os repositórios Spring Data JPA persistem e consultam os dados. `schema.sql` define PKs, FKs, unicidades e verificações.

As três especializações de `Usuario` usam `JOINED`: o mesmo ID aparece na tabela base e em uma única subclasse. CPF é uma chave candidata única de `Cliente`, com 11 dígitos e zeros iniciais preservados. No material ele aparece como PK; aqui o ID facilita a herança e o CPF continua identificando o cliente de forma única.

## Gerar novamente o relatório PDF

O relatório entregue foi gerado a partir de `docs/relatorio.md` e dos diagramas SVG. Para recriá-lo, instale Python 3 e execute na raiz do projeto:

```bash
python3 -m venv .venv
source .venv/bin/activate
python3 -m pip install -r scripts/requirements-relatorio.txt
python3 scripts/gerar_relatorio.py
```

No Windows, ative o ambiente com `.venv\Scripts\activate`. O resultado fica em `output/Projeto_Integrador_Investimentos.pdf`. A fonte DejaVu Sans é usada quando disponível; caso contrário, o gerador utiliza Helvetica. Para editar os diagramas, use os arquivos `.puml` com PlantUML e exporte novamente os SVGs antes de gerar o PDF.

## Origem e elaboração

Base: [Giordanoadv/Gerenciador-de-Pedidos](https://github.com/Giordanoadv/Gerenciador-de-Pedidos), commit `f2c0ba91b19ba9d93c3e7dbb9f24d0074c68a01b`, projeto de estudo realizado durante a aprendizagem na Alura. A adaptação, documentação e preparação dos testes receberam assistência do ChatGPT. Cabe ao aluno revisar, compreender e apresentar a solução e observar as regras de uso de ferramentas da instituição.

Esta versão foi orientada pelo gabarito fornecido. Não houve acesso ao enunciado completo nem confirmação institucional de aceitação do reaproveitamento. Por isso, o domínio do exemplo de investimentos foi seguido, sem tratar a entrega como previamente aprovada.
