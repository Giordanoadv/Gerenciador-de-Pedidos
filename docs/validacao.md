# Validação da versão acadêmica

Executada em 11/12/2026, com JDK 21.0.13.1 e Maven Wrapper 3.10.0.

| Etapa | Resultado |
|---|---|
| Compilação e empacotamento | Sucesso |
| H2 - testes unitários e integração | 14 testes; 0 falhas, 0 erros, 0 ignorados |
| PostgreSQL 16.6 - mesmos testes | 14 testes; 0 falhas, 0 erros, 0 ignorados |
| SQL de estrutura reexecutado | 9 tabelas; sucesso |
| SQL de dados fictícios reexecutado | 5 usuários; sem duplicação da carga |
| Consultas SQL de exemplo | Executadas |
| Demonstração automática | Total inicial de investimentos: 3000.30 |
| Menu com cliente e funcionário | Solicitação, agendamento e conclusão; saída sem erros |

## Comandos reproduzíveis

```bash
./mvnw clean verify
java -jar target/integrador-investimentos-1.0.0.jar --app.demonstracao=true
```

Para repetir os testes em uma base PostgreSQL dedicada e vazia, ajuste URL e usuário:

```bash
./mvnw test \
  -Dspring.datasource.url=jdbc:postgresql://localhost:5432/integrador_test \
  -Dspring.datasource.username=seu_usuario \
  -Dspring.datasource.password=sua_senha_local \
  -Dspring.datasource.driver-class-name=org.postgresql.Driver
```

O perfil de teste usa H2 em memória por padrão. As propriedades acima substituem a conexão. Os testes de integração criam dados fictícios dentro de transações com rollback. Use uma base de teste, pois o esquema é criado/validado e sequências podem avançar.

## Cobertura

Autenticação e alteração de senha, inativação, acesso a dados próprios, permissão de administrador, CPF/login duplicados, remoção de componente do cadastro, valores decimais, agregação sem multiplicação, múltiplos contatos do mesmo par, controle do responsável, datas inválidas, transição terminal, FK inexistente e proteção do histórico contra exclusão.

Os testes não representam auditoria de segurança, teste de carga nem homologação institucional. PDF e SVG passam por revisão visual separada.
