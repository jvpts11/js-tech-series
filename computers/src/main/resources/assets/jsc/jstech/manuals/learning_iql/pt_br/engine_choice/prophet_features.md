---
section: engine_choice
order: 403
icon: jsc:mainframe
---
# O Prophet Database: os seus recursos

Além dos seus estados, o Prophet Database tem os recursos do motor empresarial em que se inspira, cada um a partir da versão em que veio. Um Mainframe cuja versão é mais antiga responde ORA-00439 e nomeia a versão de que um recurso precisa. SHOW FEATURES os lista para a versão que você roda.

Table: Os recursos do Prophet Database por versão

| Recurso | Desde | O que dá a você |
| --- | --- | --- |
| PL/IQL | 7 | Procedimentos escritos como a Prophet os escreve. |
| Partitioning | 8 | O catálogo dividido por mod; uma consulta sobre um mod lê só essa parte. |
| Materialized Views | 8i | As linhas de uma consulta guardadas como tabela e atualizadas de tempos em tempos. |
| RMAN | 8i | Um banco de dados escrito inteiro num conjunto de backup, e lido de volta. |
| Advanced Queuing | 8i | Filas de mensagens entre programas. |
| RAC | 9i | Os Subframes leem as suas partes do índice sem salto. |
| Data Guard | 9i | Um Mainframe standby mantido em dia, que assume com tudo. |
| Flashback Query | 9i | O estoque lido como estava num momento passado. |
| Smart Scan | 11g | A filtragem de uma consulta feita nos drives computacionais. |
| GoldenGate | 11g | O catálogo copiado para outra rede da federação. |
| Multitenant | 12c | Catálogos plugáveis, um por equipe. |
| In-Memory | 12c | Itens escolhidos cujas leituras pulam a espera dos discos. |
| Autonomous | 18c | De quanto em quanto tempo olha e quanto pede, ajustados por ele mesmo. |
| Blockchain Tables | 21c | Tabelas cujas linhas ninguém pode mudar nem tirar. |

## PL/IQL

```iql restock.iql
CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
BEGIN
  CRAFT n item;
END restock;
BEGIN restock('torch'); END;
```

Um procedimento PL/IQL recebe os seus parâmetros entre parênteses, cada um um nome, IN e um tipo, e as suas instruções entre BEGIN e END. CREATE OR REPLACE descarta antes o de mesmo nome. Um bloco de instruções entre BEGIN e END as roda em ordem e para na primeira que falha, nomeando a sua linha.

## Partitioning, In-Memory e Autonomous

PARTITION ITEMS BY MOD divide o catálogo por mod, e UNPARTITION ITEMS o junta de novo. Uma consulta cujo WHERE nomeia os itens de um mod, como item LIKE 'create:%', lê só essa partição, e EXPLAIN PLAN mostra quantas ela pulou.

ALTER ITEM diamond INMEMORY mantém um item na memória: toda Operation que o move pula a espera dos discos em que ele está. ALTER ITEM diamond NO INMEMORY o solta, e SHOW INMEMORY lista o que está guardado, no máximo 256 tipos de item.

ALTER SYSTEM SET AUTONOMOUS = ON faz o motor ajustar de quanto em quanto tempo olha e quanto pede de cada vez: ele olha a cada segundo e pede mais enquanto um estado está trabalhando ou não consegue se manter, e olha menos vezes enquanto todo estado se mantém. As suas Reações dizem cada vez que ele se ajusta.

## Visões materializadas

```iql ores_view.iql
CREATE MATERIALIZED VIEW ores REFRESH EVERY 5 MINUTES AS QUERY item, qty FROM items WHERE item LIKE '%ore%';
QUERY * FROM ores;
REFRESH MATERIALIZED VIEW ores;
```

Uma visão materializada guarda as linhas de uma consulta como uma tabela do banco de dados que você usa. Você a lê como qualquer tabela, e nada a escreve a não ser o motor, que roda a consulta dela de novo a cada tantos minutos, ou quando você faz REFRESH. DROP MATERIALIZED VIEW a descarta com a sua tabela.

## Filas

CREATE QUEUE orders faz uma fila. ENQUEUE orders 'craft 64 torches' põe uma mensagem nela, e DEQUEUE orders tira a mais antiga e responde com ela. Um programa escreve e lê uma fila do mesmo jeito, por Iql ou Iql.Connect, então dois programas passam trabalho um ao outro. Uma fila guarda no máximo 256 mensagens.

## Backups com o RMAN

BACKUP DATABASE shop escreve o banco de dados inteiro, as suas tabelas, linhas, índices e gatilhos, num conjunto de backup na pasta do motor no disco do Mainframe, onde o Backup Console e a biblioteca de fitas o pegam como qualquer arquivo. RESTORE DATABASE shop lê de volta o conjunto mais recente. Uma tabela de itens volta vazia: itens que saíram da rede nunca voltam de um backup. LIST BACKUP lista os conjuntos.

## Flashback Query

```iql flashback.iql
QUERY item, qty FROM items AS OF 10 MINUTES AGO WHERE item = 'diamond'
```

AS OF lê o estoque como estava 10 segundos, minutos ou horas atrás, calculado de volta a partir do registro das Operations. Só leitura: o próprio estoque nunca é rebobinado, pois isso faria itens duas vezes. Um momento mais antigo do que o registro alcança responde ORA-01555.

## Data Guard e RAC

Um Mainframe posto em failover na rede é o standby. Uma vez por segundo o Prophet Database o põe em dia: os seus estados, catálogos, filas, visões e procedimentos. Quando o primário cai, o standby assume como o Mainframe de failover faz, e mantém a rede nos mesmos estados.

SWITCHOVER troca os dois assim que nenhuma Operation estiver em andamento. FAILOVER os troca na hora, e o que estava em andamento se perde. VALIDATE STANDBY diz a você se o standby está pronto, e SHOW DATA GUARD lista os dois com quão atrasado está o standby.

A partir do 9i, os Subframes de uma rede que roda o Prophet Database são pares completos: uma consulta na parte do índice que um Subframe guarda não paga salto.

## GoldenGate

START REPLICATION TO 'north' copia o catálogo desta rede para a rede chamada north, a cada 10 segundos, quando a federação a alcança e ela roda o Prophet Database. Lá você o lê como uma tabela própria, items$ e o nome desta rede, sem atravessar a linha de longa distância. A cópia guarda contagens, nunca itens, e a sua coluna copied diz quantos segundos ela tem. STOP REPLICATION TO 'north' a para.

## Tabelas blockchain

```iql ledger.iql
CREATE BLOCKCHAIN TABLE ledger (who TEXT, amount INT);
INSERT INTO ledger VALUES ('alice', 64);
```

Uma tabela blockchain recebe linhas e nunca deixa uma mudar nem sair: UPDATE, DELETE, TRUNCATE e ALTER são recusados com ORA-05715. Cada linha ganha três colunas da cadeia: o dia em que foi escrita, o bloco mais novo da Teracoin naquele momento, e um hash dos seus valores com o hash da linha anterior. A tabela só pode ser descartada quando a sua linha mais nova tiver 16 dias.

> [!SEE] jsc:prophet_database, jsc:prophet_catalogues, jsc:near_data, jsc:prophet_developer
