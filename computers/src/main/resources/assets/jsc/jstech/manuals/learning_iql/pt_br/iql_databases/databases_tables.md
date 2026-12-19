---
section: iql_databases
order: 382
---
# Tabelas e linhas

Uma tabela sua guarda linhas, cada uma um valor para cada uma das suas colunas. Você a faz no banco de dados que usa, e a lê com QUERY.

```iql prices.iql
CREATE TABLE prices (item ITEM PRIMARY KEY, price REAL NOT NULL, note TEXT DEFAULT 'new');
INSERT INTO prices VALUES ('diamond', 8.5, 'rare'), ('iron_ingot', 0.25, 'common');
UPDATE prices SET price = 9 WHERE item = 'diamond';
QUERY item, price FROM prices WHERE price > 1 ORDER BY price DESC;
```

1. Digite CREATE TABLE, um nome, e as colunas dela entre parênteses: cada uma um nome e um tipo.
2. Acrescente PRIMARY KEY, NOT NULL, UNIQUE ou DEFAULT e um valor depois de uma coluna para prendê-la a isso.
3. Escreva linhas com INSERT INTO, mude-as com UPDATE ... SET ... WHERE, e tire-as com DELETE FROM ... WHERE.

A {{table}} mostra os tipos que uma coluna pode ter.

Table: Os tipos de uma coluna

| Tipo | Guarda |
| --- | --- |
| INT | Um número inteiro. |
| REAL | Um número com fração. |
| TEXT | Palavras, entre aspas. |
| BOOL | Verdadeiro ou falso. |
| TIME | Um momento do mundo, em ticks. |
| ITEM | Um tipo de item, pelo seu id ou pelo seu nome. |
| FILEPOINTER | Um arquivo inteiro guardado no banco de dados. |

ALTER TABLE prices ADD COLUMN stock INT acrescenta uma coluna, e ALTER TABLE prices DROP COLUMN note remove uma. TRUNCATE TABLE esvazia uma tabela, DROP TABLE a descarta, e CREATE INDEX by_price ON prices (price) mantém um índice de uma coluna.

## Lendo linhas

QUERY lê linhas por inteiro: colunas e os valores calculados a partir delas, JOIN de duas tabelas ON uma condição, WHERE, GROUP BY com COUNT, SUM, AVG, MIN e MAX, HAVING, ORDER BY, DISTINCT, CASE, WITH e subconsultas.

```iql report.iql
QUERY p.item, p.price, i.qty FROM prices p JOIN items i ON i.item = p.item WHERE i.qty > 0
```

Um item é encontrado pelo seu id, pelo fim do seu id, ou pelo nome que o jogo mostra: WHERE item = 'Oak Planks' encontra as tábuas de carvalho, e WHERE item LIKE '%planks%' todo tipo de tábua.

Cada motor limita as linhas com as suas próprias palavras ({{table}}).

Table: Como cada motor limita uma QUERY a 10 linhas

| Motor | Você escreve |
| --- | --- |
| Midsoft IQL Server | `QUERY TOP 10 * FROM prices` |
| NextgreIQL ou Prophet YourIQL | `QUERY * FROM prices LIMIT 10` |
| Prophet Database | `QUERY * FROM prices FETCH FIRST 10 ROWS ONLY` |

SELECT tira itens da rede; nunca lê linhas. Use QUERY para ler uma tabela.

## Se algo der errado

> [!PROBLEM] A resposta é "Violação da restrição PRIMARY KEY".
> Já há uma linha com essa chave na tabela. Mude a chave, ou faça UPDATE da linha que está lá.

> [!PROBLEM] A resposta é "Não é possível inserir o valor NULL na coluna".
> Dê um valor a essa coluna; ela é NOT NULL ou parte da chave.

> [!SEE] jsc:databases_items, jsc:databases_triggers
