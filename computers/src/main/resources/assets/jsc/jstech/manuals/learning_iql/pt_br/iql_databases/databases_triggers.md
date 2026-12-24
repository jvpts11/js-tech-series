---
section: iql_databases
order: 384
---
# Gatilhos e transações

Um gatilho roda instruções suas toda vez que as linhas de uma tabela são escritas, mudadas ou tiradas. Serve, por exemplo, para anotar cada venda em uma segunda tabela. Já uma transação junta várias mudanças de linhas em uma só: ou ficam todas, ou não fica nenhuma. Os dois funcionam com as tabelas que você criou ([](jsc:databases_tables)), e nunca com as da própria rede.

> [!DEFINE] transação
> Um grupo de mudanças em linhas que você mantém ou desfaz de uma vez.

```iql trigger.iql
CREATE TRIGGER log_sales AFTER INSERT ON sales AS { INSERT INTO history QUERY item, qty FROM inserted };
DROP TRIGGER log_sales;
```

1. Digite CREATE TRIGGER, um nome, AFTER INSERT, UPDATE ou DELETE, e então ON e a tabela. Cada gatilho serve para um dos três. Se precisar de outro, crie outro gatilho.
2. Escreva AS e as instruções entre chaves, com ponto e vírgula entre elas.
3. Dentro delas, a tabela inserted tem as linhas que acabaram de ser escritas ou mudadas, e a deleted, as que saíram ou como elas eram antes.

A resposta diz o nome do gatilho e da tabela. Se uma instrução do gatilho falhar, a instrução que disparou ele é desfeita, e a resposta diz por quê. Um gatilho pode disparar outro, até 32 níveis. Numa tabela de itens, os gatilhos disparam quando itens entram ou saem: entrar conta como INSERT, e sair, como DELETE. Só que, nesse caso, os itens que já foram levados não voltam, mesmo que o gatilho falhe.

## Transações

```iql transaction.iql
BEGIN TRANSACTION;
UPDATE prices SET price = price * 2;
ROLLBACK;
```

O BEGIN TRANSACTION abre uma transação para você. Depois, o COMMIT mantém tudo o que você mudou desde então, e o ROLLBACK desfaz. Use quando não tiver certeza de uma mudança: faça, leia a tabela, e então decida se ela fica. Você só tem uma transação aberta por vez em cada rede, e cada job tem a dele. A {{table}} mostra o que um ROLLBACK faz.

Table: O que um ROLLBACK desfaz

| O que foi feito na transação | Depois do ROLLBACK |
| --- | --- |
| Você escreveu, mudou ou tirou linhas | Elas voltam a ser como eram. |
| Você criou uma tabela | Ela some, a não ser que outra pessoa tenha colocado algo nela. |
| Você apagou uma tabela | Ela volta, com os índices e os gatilhos. |
| Você criou um banco de dados, um índice ou um gatilho | Continua lá. |
| Outra pessoa mudou uma linha que você tinha mudado | Fica como ela deixou, e a resposta diz quantas foram. |

Uma transação só vale para linhas. Um verbo de itens dentro dela é recusado, porque um item que foi levado de verdade não tem como voltar atrás, e os que você levou antes de abrir ela ficam onde estão. DROP DATABASE, TRUNCATE DATABASE e ALTER TABLE também são recusados.

Os outros jogadores veem as suas linhas assim que você escreve, antes mesmo do COMMIT. Se você sair do mundo com uma transação aberta, ela é desfeita, e a de um job é desfeita quando ele termina de rodar. Uma linha GO; num script só separa um bloco de instruções do outro, então a transação continua aberta depois dela.

## Se algo der errado

> [!PROBLEM] A resposta é "A solicitação não tem um BEGIN TRANSACTION correspondente".
> Você não tem nenhuma transação aberta. Digite BEGIN TRANSACTION antes.

> [!PROBLEM] A resposta é "Já há uma transação aberta: faça COMMIT ou ROLLBACK dela primeiro".
> Você abriu uma e nunca fechou. Digite COMMIT para manter as mudanças, ou ROLLBACK para desfazer.

> [!PROBLEM] A resposta diz que um verbo "move itens de verdade e não pode ser desfeito".
> Você pediu itens com uma transação aberta. Digite COMMIT ou ROLLBACK, e peça de novo.

> [!PROBLEM] A resposta é "escreva CREATE TRIGGER nome AFTER INSERT, UPDATE ou DELETE ON tabela AS { instruções }".
> Faltou uma palavra, ou você escreveu mais de um evento. Cada gatilho leva uma das três palavras.

> [!PROBLEM] A resposta diz que a instrução foi desfeita, porque um gatilho parou.
> O gatilho dessa tabela está falhando. Corrija a instrução que a resposta mostra, ou tire o gatilho com DROP TRIGGER.

> [!SEE] jsc:databases_tables, jsc:databases_procedures
