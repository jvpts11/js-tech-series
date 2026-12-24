---
section: iql_databases
order: 382
---
# Tabelas e linhas

Uma tabela sua guarda linhas, e cada linha tem um valor para cada coluna, como numa planilha. Ela serve para tudo o que você quer que a rede lembre: preços, pedidos, quem pegou o que emprestado. Você cria a tabela no banco de dados que está usando ([](jsc:databases_master)) e lê com QUERY.

```iql prices.iql
CREATE TABLE prices (item ITEM PRIMARY KEY, price REAL NOT NULL, note TEXT DEFAULT 'new');
INSERT INTO prices VALUES ('diamond', 8.5, 'rare'), ('iron_ingot', 0.25, 'common');
UPDATE prices SET price = 9 WHERE item = 'diamond';
QUERY item, price FROM prices WHERE price > 1 ORDER BY price DESC;
```

1. Digite CREATE TABLE, um nome e as colunas entre parênteses. Cada coluna tem um nome e um tipo.
2. Se quiser regras para uma coluna, coloque depois dela PRIMARY KEY, NOT NULL, UNIQUE, ou DEFAULT e um valor.
3. Escreva linhas com INSERT INTO, mude com UPDATE ... SET ... WHERE, e tire com DELETE FROM ... WHERE. A resposta diz quantas foram, como "(2 linhas afetadas)".

Cuidado: sem WHERE, o UPDATE muda todas as linhas, e o DELETE FROM tira todas. O PRIMARY KEY marca a coluna que diferencia uma linha da outra, então duas linhas nunca têm o mesmo valor nela. O NOT NULL recusa uma linha com aquela coluna vazia, o UNIQUE recusa um valor que outra linha já tem, e o DEFAULT é o valor que entra quando você não dá nenhum.

A {{table}} mostra os tipos que uma coluna pode ter.

Table: Os tipos de uma coluna

| Tipo | O que guarda |
| --- | --- |
| INT | Um número inteiro. |
| REAL | Um número com casas decimais. |
| TEXT | Um texto, entre aspas. |
| BOOL | Verdadeiro ou falso, escritos como TRUE e FALSE. |
| TIME | Um momento do mundo, em ticks. |
| ITEM | Um tipo de item, pelo id ou pelo nome. |
| FILEPOINTER | Um arquivo inteiro guardado no banco, escrito como FILE e o caminho dele entre aspas. |

ALTER TABLE prices ADD COLUMN stock INT acrescenta uma coluna, e ALTER TABLE prices DROP COLUMN note tira uma. O TRUNCATE TABLE esvazia uma tabela, o DROP TABLE apaga ela, e CREATE INDEX by_price ON prices (price) cria um índice para uma coluna.

Uma tabela como a prices só tem o que você escreve nela. Para guardar itens de verdade em uma tabela, crie ela com AS ITEMS ([](jsc:databases_items)).

## Lendo linhas

O QUERY também lê linhas por inteiro: colunas e contas feitas com elas, JOIN de duas tabelas com uma condição depois de ON, WHERE, GROUP BY com COUNT, SUM, AVG, MIN e MAX, HAVING, ORDER BY, DISTINCT, CASE, WITH e subconsultas. Ele lê as tabelas da própria rede do mesmo jeito, então dá para juntar os seus preços com os itens que a rede tem.

```iql report.iql
QUERY p.item, p.price, i.qty FROM prices p JOIN items i ON i.item = p.item WHERE i.qty > 0
```

Um item é achado pelo id, pelo fim do id ou pelo nome que o jogo mostra: WHERE item = 'Oak Planks' acha as tábuas de carvalho, e WHERE item LIKE '%planks%', todo tipo de tábua. Numa consulta dessas, um texto sempre vai entre aspas, porque uma palavra solta é lida como o nome de uma coluna.

Todos os motores limitam as linhas com LIMIT no fim da consulta. Dois deles também aceitam um jeito próprio, como os bancos de dados de verdade em que se inspiram ({{table}}).

Table: Como cada motor limita um QUERY a 10 linhas

| Motor | Você escreve |
| --- | --- |
| Qualquer um dos quatro | `QUERY * FROM prices LIMIT 10` |
| Midsoft IQL Server, também | `QUERY TOP 10 * FROM prices` |
| Prophet Database, também | `QUERY * FROM prices FETCH FIRST 10 ROWS ONLY` |

A {{table}} mostra as funções que você pode usar em um valor.

Table: As funções de um QUERY

| Funções | O que elas dão |
| --- | --- |
| `ABS, ROUND, FLOOR, CEILING` | Um número sem o sinal, ou arredondado. O ROUND aceita, depois de uma vírgula, quantas casas decimais manter. |
| `UPPER, LOWER, TRIM, LENGTH` | Um texto em maiúsculas ou em minúsculas, sem os espaços das pontas, ou quantas letras ele tem. |
| `SUBSTRING, REPLACE, CONCAT` | Um pedaço de um texto, um texto com um pedaço trocado por outro, ou vários textos juntos. |
| `COALESCE, NULLIF` | O primeiro valor que não estiver vazio, ou nada, quando dois valores são iguais. |

E lembre que o SELECT tira itens da rede: ele nunca lê linhas. Para ler uma tabela, use QUERY.

## Se algo der errado

> [!PROBLEM] A resposta é "Nome de objeto inválido".
> Não tem nenhuma tabela com esse nome no banco que você está usando. Digite USE e o nome do banco, ou coloque o banco na frente, como shop.prices.

> [!PROBLEM] A resposta é "Violação da restrição PRIMARY KEY".
> Já existe uma linha com essa chave. Mude a chave, ou use UPDATE na linha que já está lá.

> [!PROBLEM] A resposta é "Não é possível inserir o valor NULL na coluna".
> Dê um valor para essa coluna: ela é NOT NULL, ou faz parte da chave.

> [!PROBLEM] A resposta é "O nome da coluna ou o número de valores fornecidos não corresponde".
> Dê um valor para cada coluna, na ordem da tabela, ou diga quais colunas você está preenchendo: INSERT INTO prices (item, price) VALUES ('coal', 0.1).

> [!PROBLEM] A resposta é "A conversão falhou para um valor dado à coluna".
> O valor não é do tipo da coluna, como uma palavra numa coluna de números.

> [!PROBLEM] A resposta é "sintaxe: não há coluna", e depois uma palavra.
> Essa palavra não é uma coluna das tabelas depois de FROM. Se ela for um texto, coloque entre aspas.

> [!PROBLEM] A resposta é "SELECT tira itens da rede; para ler linhas, use QUERY."
> Troque o SELECT por QUERY.

> [!SEE] jsc:databases_items, jsc:databases_triggers
