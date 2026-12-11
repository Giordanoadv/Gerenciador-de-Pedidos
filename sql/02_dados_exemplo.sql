-- Dados exclusivamente didáticos. Logins de demonstração usam Demo@2026.

-- Senhas em hash PBKDF2; nunca usar essas contas em um serviço publicado.

-- Executar após 01_schema.sql no PostgreSQL. Script reexecutável.

BEGIN;

INSERT INTO usuario(nome,login,senha_hash,ativo) SELECT 'Admin Demonstração','admin.demo','210000:WZW1sLf1qlEgqnwI9VhMow==:mC3oaDCtYDGV/rP0/+sPU0NCaXaBSdB1ECzqmDPY688=',TRUE WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login='admin.demo');

INSERT INTO administrador(id) SELECT id FROM usuario u WHERE login='admin.demo' AND NOT EXISTS (SELECT 1 FROM administrador t WHERE t.id=u.id);

INSERT INTO usuario(nome,login,senha_hash,ativo) SELECT 'Ana Demonstração','ana.demo','210000:ZduV5zjjAEZFN+t9Lw/zbA==:cimSwac+RTwdI+8cOPTj1tUee52zccI7fjz+Xn+Bky4=',TRUE WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login='ana.demo');

INSERT INTO cliente(id,cpf) SELECT id, '11144477735' FROM usuario u WHERE login='ana.demo' AND NOT EXISTS (SELECT 1 FROM cliente t WHERE t.id=u.id);

INSERT INTO usuario(nome,login,senha_hash,ativo) SELECT 'Bruno Demonstração','bruno.demo','210000:FQkKGq2eIRs4GTn+sZ4Z8Q==:d+Z6TIkkXrwx5rH1FXLKfs/JJTso3bG1ON6lYWQ6Qa0=',TRUE WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login='bruno.demo');

INSERT INTO cliente(id,cpf) SELECT id, '52998224725' FROM usuario u WHERE login='bruno.demo' AND NOT EXISTS (SELECT 1 FROM cliente t WHERE t.id=u.id);

INSERT INTO usuario(nome,login,senha_hash,ativo) SELECT 'Carla Demonstração','carla.demo','210000:8tBaFnlVmO1Kd5JcShg9zw==:1Mk3vrI4nt1wh5JyY3ikqZ7CZO9ftapyEEzYmSXOlGA=',TRUE WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login='carla.demo');

INSERT INTO funcionario(id,cargo) SELECT id, 'Atendente' FROM usuario u WHERE login='carla.demo' AND NOT EXISTS (SELECT 1 FROM funcionario t WHERE t.id=u.id);

INSERT INTO usuario(nome,login,senha_hash,ativo) SELECT 'Diego Demonstração','diego.demo','210000:b++UzfWLeFCME0McBzi/MQ==:JEC84Fg0PnY0Mri6Jcc0DypvRaFeFkVXmmXexVQrpM8=',TRUE WHERE NOT EXISTS (SELECT 1 FROM usuario WHERE login='diego.demo');

INSERT INTO funcionario(id,cargo) SELECT id, 'Consultor' FROM usuario u WHERE login='diego.demo' AND NOT EXISTS (SELECT 1 FROM funcionario t WHERE t.id=u.id);

INSERT INTO telefone(cliente_id,numero,tipo) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'98900000001','CELULAR' WHERE NOT EXISTS (SELECT 1 FROM telefone WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND numero='98900000001');

INSERT INTO telefone(cliente_id,numero,tipo) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'9830000001','RESIDENCIAL' WHERE NOT EXISTS (SELECT 1 FROM telefone WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND numero='9830000001');

INSERT INTO email(cliente_id,endereco) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'ana@example.com' WHERE NOT EXISTS (SELECT 1 FROM email WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND endereco='ana@example.com');

INSERT INTO email(cliente_id,endereco) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'ana.alternativo@example.com' WHERE NOT EXISTS (SELECT 1 FROM email WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND endereco='ana.alternativo@example.com');

INSERT INTO conta_bancaria(cliente_id,banco,agencia,numero,saldo,data_saldo) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'Banco Exemplo','0001','100-1',1500.00,CURRENT_DATE WHERE NOT EXISTS (SELECT 1 FROM conta_bancaria WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND banco='Banco Exemplo' AND agencia='0001' AND numero='100-1');

INSERT INTO investimento(cliente_id,tipo,valor_investido) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'CDB',1000.10 WHERE NOT EXISTS (SELECT 1 FROM investimento WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND tipo='CDB' AND valor_investido=1000.10);

INSERT INTO investimento(cliente_id,tipo,valor_investido) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),'TESOURO_DIRETO',2000.20 WHERE NOT EXISTS (SELECT 1 FROM investimento WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND tipo='TESOURO_DIRETO' AND valor_investido=2000.20);

INSERT INTO contato(cliente_id,funcionario_id,forma,data_contato,produto_assunto,status) SELECT (SELECT id FROM usuario WHERE login='ana.demo'),(SELECT id FROM usuario WHERE login='carla.demo'),'EMAIL',CURRENT_DATE,'Apresentação da carteira de demonstração','REALIZADO' WHERE NOT EXISTS (SELECT 1 FROM contato WHERE cliente_id=(SELECT id FROM usuario WHERE login='ana.demo') AND funcionario_id=(SELECT id FROM usuario WHERE login='carla.demo') AND produto_assunto='Apresentação da carteira de demonstração');

COMMIT;
