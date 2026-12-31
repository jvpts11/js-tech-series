---
section: engine_choice
order: 404
icon: jsc:mainframe
---
# Os quatro dialetos lado a lado

Os quatro motores leem o mesmo IQL. Toda instrução dos capítulos anteriores funciona em qualquer um deles, escrita do mesmo jeito. O dialeto é o que sobra: as poucas palavras que um motor tem e os outros não, o jeito como ele responde e os nomes que ele dá aos arquivos.

Esta página é para quando você troca de motor, quando uma instrução copiada de outra rede é recusada, ou quando a resposta não se parece com as deste livro.

## Em qual dialeto você está

O dialeto vem do motor que está rodando no Mainframe, e não do computador em que você digita. Abra o Gerenciador de Rede e vá na aba Serviços: o motor que está rodando diz qual dialeto ele fala ([](jsc:network_manager)).

Se você só tem um prompt por perto, mexa numa tabela que não existe e veja como a recusa começa ({{table}}).

```iql who_answers.iql
DELETE FROM nothing_here
```

Table: Como cada motor começa uma recusa

| Motor | Ele responde |
| --- | --- |
| Midsoft IQL Server | `Msg 208: Invalid object name 'nothing_here'.` |
| NextgreIQL | `ERROR:  Invalid object name 'nothing_here'.` |
| Prophet YourIQL | `ERROR 1146: Invalid object name 'nothing_here'.` |
| Prophet Database | `ORA-00942: Invalid object name 'nothing_here'.` |

O número é o que aquele motor dá para aquele erro. Por isso o mesmo erro tem um número diferente em três deles, e nenhum no NextgreIQL. Com o jogo em português, a frase aparece em português, e o ERROR do NextgreIQL vira ERRO.

## As primeiras linhas de uma consulta

Essa é a diferença que aparece primeiro. A {{table}} pede a cada motor os dez itens que você mais tem.

Table: Os dez itens que você mais tem, em cada motor

| Motor | Você escreve |
| --- | --- |
| Midsoft IQL Server | `QUERY TOP 10 item, qty FROM items ORDER BY qty DESC` |
| NextgreIQL | `QUERY item, qty FROM items ORDER BY qty DESC LIMIT 10` |
| Prophet YourIQL | `QUERY item, qty FROM items ORDER BY qty DESC LIMIT 10` |
| Prophet Database | `QUERY item, qty FROM items ORDER BY qty DESC FETCH FIRST 10 ROWS ONLY` |

O LIMIT funciona nos quatro. Use ele num script ou num programa que você pretende passar para outras pessoas, porque assim ele roda em qualquer rede. Já o TOP só é aceito pelo motor da Midsoft, e o FETCH FIRST, só pelo Prophet Database.

## O que só um motor conhece

Table: As palavras de um motor só

| Palavras | Motor | Para que servem |
| --- | --- | --- |
| `EXPLAIN CRAFT`, `EXPLAIN SELECT`, `EXPLAIN ANALYZE` | NextgreIQL | Ver o plano de um craft ou de uma transferência, antes ou depois de rodar ([](jsc:nextgre_iql)) |
| `PREFER MACHINE` e as outras dicas | NextgreIQL | Mudar o plano de um craft ([](jsc:nextgre_hints)) |
| `CREATE EXTENSION` | NextgreIQL | Acrescentar um recurso ao motor, como o nearscan ([](jsc:near_data)) |
| `KEEP`, `WATCH`, `FORGET`, `SHOW STATES` | Prophet Database | Um nível que o motor mantém sozinho ([](jsc:prophet_database)) |
| `AS OF 10 MINUTES AGO` | Prophet Database | O estoque como ele estava antes ([](jsc:prophet_features)) |
| `CREATE MATERIALIZED VIEW`, `CREATE QUEUE`, `BACKUP DATABASE`, `CREATE BLOCKCHAIN TABLE` | Prophet Database | Os recursos dele, cada um a partir de uma versão ([](jsc:prophet_features)) |
| `CREATE VECTOR INDEX`, `VECTOR_DISTANCE` | Prophet Database | Achar itens parecidos entre si ([](jsc:vector_search)) |

Dois motores mostram como uma consulta em tabelas rodou, e cada um pede do seu jeito: EXPLAIN QUERY no NextgreIQL, e EXPLAIN PLAN FOR QUERY no Prophet Database.

Views e procedimentos existem em todos, com uma exceção: o Prophet YourIQL só guarda os dois a partir da versão 5.0, que é a da Transition ([](jsc:prophet_youriql)).

## O mesmo procedimento, de dois jeitos

Este roda em qualquer motor que guarda procedimentos:

```iql restock.iql
CREATE PROCEDURE restock @item ITEM, @n INT = 64 AS { CRAFT @n @item };
EXEC restock 'torch';
```

O Prophet Database também roda esse, e além dele aceita o PL/IQL, que é o jeito da Prophet de escrever um procedimento:

```iql restock_plsql.iql
CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
BEGIN
  CRAFT n item;
END restock;
BEGIN restock('torch'); END;
```

No primeiro jeito, todo parâmetro leva uma arroba antes do nome, em qualquer lugar em que ele apareça. No PL/IQL, não leva.

## O que cada um diz quando termina

O trabalho feito é o mesmo, mas as palavras não são, e isso faz diferença para um programa em Sigma que lê a resposta. A {{table}} mostra o que cada um responde a um CREATE TABLE e a um INSERT de duas linhas.

Table: A resposta para o mesmo trabalho

| Motor | `CREATE TABLE orders (id INT)` | `INSERT INTO orders VALUES (1), (2)` |
| --- | --- | --- |
| Midsoft IQL Server | `Commands completed successfully: table orders created.` | `(2 rows affected)` |
| NextgreIQL | `CREATE TABLE` | `INSERT 0 2` |
| Prophet YourIQL | `Query OK, 0 rows affected` | `Query OK, 2 rows affected` |
| Prophet Database | `Table created.` | `2 rows created.` |

As respostas do NextgreIQL são iguais em qualquer idioma. As dos outros aparecem no idioma do seu jogo.

## Onde cada um guarda os arquivos

Um banco de dados que você cria é gravado nos discos dos seus servidores, com os nomes que o motor usa. A {{table}} mostra como fica um banco chamado shop num servidor com Linux. No Frames, as pastas ficam dentro de Program Files, de ProgramData ou de `C:\app`.

Table: Os arquivos de um banco de dados chamado shop

| Motor | A pasta | Os dados | O log |
| --- | --- | --- | --- |
| Midsoft IQL Server | `/var/opt/msiql/data` | `shop.mdf` | `shop_log.ldf` |
| NextgreIQL | `/var/lib/nextgreiql/data` | `base/shop/16384.1` | `nx_wal/000000010000000000000001` |
| Prophet YourIQL | `/var/lib/youriql` | `shop/shop.ibd` | `ib_logfile0` |
| Prophet Database | `/u01/app/prophet/oradata` | `shop/shop01.dbf` | `shop/redo01.log` |

## Levando um script para outro motor

1. Troque o TOP ou o FETCH FIRST por LIMIT, no fim da consulta.
2. Procure no script as palavras da tabela do que só um motor conhece. Os outros motores não têm nada equivalente, então essa parte fica para trás.
3. Reescreva os procedimentos em PL/IQL com CREATE PROCEDURE e as arrobas.
4. Teste o script com um item só antes de soltar ele na rede.

Os seus bancos de dados, as linhas deles e os seus jobs não precisam de nada: eles funcionam com qualquer motor. As views e os procedimentos continuam salvos, à espera de um motor que guarde os dois.

## Se algo der errado

> [!PROBLEM] A resposta diz que TOP é do Midsoft IQL Server e que este motor limita com LIMIT.
> Tire o TOP com o número e escreva LIMIT e o número no fim.

> [!PROBLEM] A resposta diz que FETCH FIRST é do Prophet Database e que este motor limita com LIMIT.
> Troque por LIMIT e o número.

> [!PROBLEM] A resposta diz que não conhece o verbo KEEP, WATCH ou EXPLAIN.
> A palavra é de um motor que a rede não está rodando, ou o motor só aceita ela no programa dele ([](jsc:prophet_console), [](jsc:nextgre_planner_studio)).

> [!PROBLEM] CREATE VIEW ou CREATE PROCEDURE é recusado, porque o motor da rede não guarda views nem procedimentos.
> A rede está rodando o Prophet YourIQL 3.23, que é o da Legacy. Use outro motor, ou um Mainframe de uma era mais nova.

> [!PROBLEM] Um programa que lia as respostas do motor parou de funcionar quando você trocou de motor.
> Ele procura as palavras do motor antigo. Faça ele ler as linhas de um QUERY, que são iguais nos quatro.

> [!SEE] jsc:iql_engines_overview, jsc:engine_services
