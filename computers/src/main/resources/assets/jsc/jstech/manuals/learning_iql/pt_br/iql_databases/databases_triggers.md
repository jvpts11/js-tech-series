---
section: iql_databases
order: 384
---
# Gatilhos e transações

Um gatilho roda instruções suas a cada vez que linhas de uma tabela são escritas, mudadas ou tiradas. Uma transação segura várias mudanças de linhas juntas, para que todas fiquem ou todas saiam.

```iql trigger.iql
CREATE TRIGGER log_sales AFTER INSERT ON sales AS { INSERT INTO history QUERY item, qty FROM inserted };
DROP TRIGGER log_sales;
```

1. Digite CREATE TRIGGER, um nome, AFTER INSERT, UPDATE ou DELETE, ON e a tabela.
2. Escreva AS e as instruções entre chaves.
3. Nessas instruções, a tabela inserted guarda as linhas recém-escritas ou mudadas, e deleted as linhas tiradas ou como eram.

Quando uma instrução do gatilho falha, a instrução que o disparou é desfeita, e a resposta diz por quê. Um gatilho que dispara outro vai no máximo 32 níveis de profundidade. Uma tabela de itens dispara os seus gatilhos quando itens entram ou saem.

## Transações

```iql transaction.iql
BEGIN TRANSACTION;
UPDATE prices SET price = price * 2;
ROLLBACK;
```

BEGIN TRANSACTION abre uma transação para você; COMMIT mantém todas as mudanças desde então, e ROLLBACK põe todas as linhas de volta como estavam. Uma transação segura só linhas: um verbo de itens dentro de uma é recusado, pois itens movidos de verdade não podem ser postos de volta.

> [!PROBLEM] A resposta é "A solicitação não tem um BEGIN TRANSACTION correspondente".
> Você não tem nenhuma transação aberta. Digite BEGIN TRANSACTION primeiro.

> [!SEE] jsc:databases_tables, jsc:databases_procedures
