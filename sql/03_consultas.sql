-- 1. Relatório de clientes. Agregações independentes impedem multiplicação de valores.
SELECT c.cpf, u.nome,
       COALESCE(i.total,0) AS total_investido,
       COALESCE(k.quantidade,0) AS total_contatos
FROM cliente c
JOIN usuario u ON u.id=c.id
LEFT JOIN (SELECT cliente_id,SUM(valor_investido) AS total FROM investimento GROUP BY cliente_id) i ON i.cliente_id=c.id
LEFT JOIN (SELECT cliente_id,COUNT(*) AS quantidade FROM contato GROUP BY cliente_id) k ON k.cliente_id=c.id
ORDER BY u.nome;

-- 2. Histórico de interações: cliente e funcionário são identificados em cada evento.
SELECT k.id,c.cpf,uc.nome AS cliente,uf.nome AS funcionario,
       k.forma,k.data_contato,k.produto_assunto,k.status,k.data_agendada
FROM contato k
JOIN cliente c ON c.id=k.cliente_id
JOIN usuario uc ON uc.id=c.id
JOIN usuario uf ON uf.id=k.funcionario_id
ORDER BY k.data_contato DESC,k.id DESC;

-- 3. Contas de um cliente de demonstração. Substituir CPF pelo parâmetro da aplicação.
SELECT b.banco,b.agencia,b.numero,b.saldo,b.data_saldo
FROM conta_bancaria b JOIN cliente c ON c.id=b.cliente_id
WHERE c.cpf='11144477735';

-- 4. Agenda pendente da equipe.
SELECT k.id,u.nome AS funcionario,k.data_agendada,k.produto_assunto
FROM contato k JOIN usuario u ON u.id=k.funcionario_id
WHERE k.status='AGENDADO' ORDER BY k.data_agendada,k.id;

-- 5. Telefones e emails são consultados separadamente, sem produto cartesiano.
SELECT c.cpf,t.numero,t.tipo FROM telefone t JOIN cliente c ON c.id=t.cliente_id ORDER BY c.cpf,t.id;
SELECT c.cpf,e.endereco FROM email e JOIN cliente c ON c.id=e.cliente_id ORDER BY c.cpf,e.id;
