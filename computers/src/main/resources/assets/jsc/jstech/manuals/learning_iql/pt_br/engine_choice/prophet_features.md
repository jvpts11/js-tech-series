---
section: engine_choice
order: 403
icon: jsc:mainframe
---
# Prophet Database: os recursos

Além de manter níveis, o Prophet Database faz muita coisa que os outros motores não fazem: filas de mensagens, backups, um Mainframe reserva sempre em dia, tabelas que ninguém consegue falsificar. Cada recurso chegou numa versão, e quem decide a sua versão é a era do Mainframe ([](jsc:prophet_database)). Se ela for mais antiga que o recurso, a resposta é ORA-00439, com a versão que você precisaria ter.

Table: Os recursos do Prophet Database por versão

| Recurso | Desde | O que você ganha |
| --- | --- | --- |
| PL/IQL | 7 | Procedimentos escritos do jeito da Prophet. |
| Partitioning | 8 | O catálogo dividido por mod. Uma consulta sobre um mod só lê a parte dele. |
| Materialized Views | 8i | As linhas de uma consulta guardadas como tabela e atualizadas de tempos em tempos. |
| RMAN | 8i | Um banco de dados inteiro gravado num conjunto de backup, que dá para ler de volta. |
| Advanced Queuing | 8i | Filas de mensagens entre programas. |
| RAC | 9i | Os Subframes leem a parte deles do índice sem espera extra. |
| Data Guard | 9i | Um Mainframe reserva sempre em dia, que assume com tudo. |
| Flashback Query | 9i | O estoque do jeito que estava num momento do passado. |
| Smart Scan | 11g | Os filtros de uma consulta rodando nos drives computacionais ([](jsc:near_data)). |
| GoldenGate | 11g | O catálogo copiado para outra rede da federação. |
| Multitenant | 12c | Catálogos plugáveis, um por equipe ([](jsc:prophet_catalogues)). |
| In-Memory | 12c | Itens escolhidos por você que não esperam pelos discos. |
| Autonomous | 18c | O motor ajusta sozinho de quanto em quanto tempo olha e quanto pede. |
| Blockchain Tables | 21c | Tabelas com linhas que ninguém pode mudar nem apagar. |

Nenhuma era tem as versões 8, 8i, 18c ou 21c. O que chegou na 8 ou na 8i começa num Mainframe Legacy, com a 9i, e o que chegou na 18c ou na 21c começa num Advanced, com a 23ai.

Digite estas instruções na planilha do Prophet IQL Developer, num computador da rede com área de trabalho ([](jsc:prophet_developer)). Num prompt comum, o iql recusa quase todas. SHOW FEATURES funciona nos dois, e lista os recursos e quais deles a sua versão tem.

## PL/IQL

```iql restock.iql
CREATE OR REPLACE PROCEDURE restock (item IN ITEM, n IN NUMBER DEFAULT 64) IS
BEGIN
  CRAFT n item;
END restock;
BEGIN restock('torch'); END;
```

Um procedimento em PL/IQL traz os parâmetros entre parênteses, cada um com um nome, IN e um tipo. As instruções dele ficam entre BEGIN e END. CREATE OR REPLACE apaga antes o procedimento que já tiver esse nome. Um bloco de instruções entre BEGIN e END roda todas em ordem e para na primeira que falhar, dizendo em que linha foi.

Digite o PL/IQL no prompt do Prophet Reactive Console, um pedaço por vez e cada um numa linha só: primeiro o procedimento, depois o bloco que roda ele. A planilha não consegue, porque para ela todo ponto e vírgula termina uma instrução. O CREATE PROCEDURE comum também funciona neste motor ([](jsc:databases_procedures)).

## Partitioning, In-Memory e Autonomous

PARTITION ITEMS BY MOD divide o catálogo por mod, e UNPARTITION ITEMS junta tudo de novo. Quando o WHERE de uma consulta fala dos itens de um mod só, como item LIKE 'create:%', ela lê só a parte desse mod. EXPLAIN PLAN FOR mostra quantas partes ela pulou.

ALTER ITEM diamond INMEMORY deixa um item na memória, e aí toda Operação que mexe nele pula a espera dos discos. Cada tipo de item assim ocupa 64 KB da memória do Mainframe, e cabem no máximo 256 tipos num motor. ALTER ITEM diamond NO INMEMORY tira o item de lá, e SHOW INMEMORY lista os que estão.

Com ALTER SYSTEM SET AUTONOMOUS = ON, o motor se ajusta sozinho. Enquanto algum estado está trabalhando ou não consegue se manter, ele olha a cada segundo e pede mais de cada vez. Quando está tudo na faixa, olha menos vezes. Cada ajuste aparece na aba Reações do console.

## Views materializadas

```iql ores_view.iql
CREATE MATERIALIZED VIEW ores REFRESH EVERY 5 MINUTES AS QUERY item, qty FROM items WHERE item LIKE '%ore%';
QUERY * FROM ores;
REFRESH MATERIALIZED VIEW ores;
```

Uma view materializada guarda as linhas de uma consulta numa tabela do banco de dados que você está usando. Você lê como qualquer tabela, mas só o motor escreve nela. Ele roda a consulta de novo a cada tantos minutos, ou quando você dá REFRESH. DROP MATERIALIZED VIEW apaga a visão e a tabela dela. Um motor guarda no máximo 32, com até 4.096 linhas cada.

## Filas

Uma fila passa trabalho de um programa para outro, mesmo que o segundo ainda nem esteja rodando. CREATE QUEUE orders cria uma. ENQUEUE orders 'craft 64 torches' coloca uma mensagem nela, e DEQUEUE orders tira a mais antiga e responde com ela. Um programa escreve e lê a fila do mesmo jeito, pelo Iql ([](jsc:iql_library)). Um motor tem no máximo 16 filas, cada fila guarda no máximo 256 mensagens, e uma mensagem tem no máximo 1.024 caracteres.

## Backups com RMAN

BACKUP DATABASE shop grava o banco de dados inteiro num conjunto de backup: tabelas, linhas, índices e gatilhos. O conjunto é um arquivo na pasta do motor, no disco do Mainframe, e o Console de Backup e a biblioteca de fitas tratam ele como qualquer outro. O nome junta o do banco e o dia, como shop_12.bkp, então um segundo backup no mesmo dia fica no lugar do primeiro. Se o banco for grande demais para um arquivo, ele continua em outros do lado, com o mesmo nome e o número da parte no fim. Copie e mova todos juntos, porque a restauração lê um por um.

RESTORE DATABASE shop lê de volta o conjunto mais novo, desde que o banco não tenha itens guardados. Uma tabela de itens volta vazia, porque o que saiu da rede nunca volta de um backup. LIST BACKUP lista os últimos 16 conjuntos do motor. Quando entra mais um, o mais antigo sai da lista, mas os arquivos dele ficam no disco até você apagar.

## Flashback Query

```iql flashback.iql
QUERY item, qty FROM items AS OF 10 MINUTES AGO WHERE item = 'diamond'
```

AS OF lê o estoque de 10 segundos, minutos ou horas atrás, refazendo as contas pelo registro das Operações. Serve só para ler: o estoque nunca volta no tempo, senão os itens existiriam duas vezes. O registro guarda as últimas 256 Operações, então quanto mais movimentada a rede, menos para trás ele alcança. Se você pedir um momento de antes do começo dele, a resposta é ORA-01555, com quantos minutos dá para voltar.

## Data Guard e RAC

Um segundo Mainframe, com o failover ligado na mesma rede, é o reserva, que o motor chama de standby ([](jsc:failover)). Instale o Prophet Database nele também. Uma vez por segundo, o motor passa para ele os estados, os catálogos, as filas, as views e os procedimentos. Se o primário cair, o reserva assume e continua mantendo os mesmos estados.

SWITCHOVER troca os dois de lugar quando não tiver nenhuma Operação em andamento. FAILOVER troca na hora, e o que estava em andamento se perde. VALIDATE STANDBY diz se o reserva está pronto, e SHOW DATA GUARD mostra os dois e quanto o reserva está atrasado.

A partir da 9i, os Subframes de uma rede com o Prophet Database trabalham de igual para igual com o Mainframe ([](jsc:subframes)). Ler a parte do índice que está num Subframe não custa nenhuma espera a mais.

## GoldenGate

START REPLICATION TO 'north' copia o catálogo desta rede para a rede chamada north, a cada 10 segundos. A federação precisa alcançar essa rede ([](jsc:wan_gateways)), ela precisa rodar o Prophet Database, e a sua precisa ter um nome próprio.

Lá, você lê a cópia como uma tabela, com o nome items$ e o nome desta rede, sem passar pela linha de longa distância. A cópia tem as quantidades, nunca os itens, de até 4.096 tipos, e a coluna copied diz quantos segundos ela tem. STOP REPLICATION TO 'north' para a cópia. Um motor copia para no máximo 8 redes.

## Tabelas blockchain

```iql ledger.iql
CREATE BLOCKCHAIN TABLE ledger (who TEXT, amount INT);
INSERT INTO ledger VALUES ('alice', 64);
```

Uma tabela blockchain recebe linhas e nunca deixa nenhuma mudar ou sair, então ninguém discute depois com o que está escrito nela. UPDATE, DELETE, TRUNCATE e ALTER são recusados com ORA-05715. Cada linha ganha três colunas da corrente: o dia em que foi escrita, o bloco mais novo da Teracoin naquela hora, e um hash dos valores dela junto com o hash da linha anterior. Você só consegue apagar a tabela quando a linha mais nova já tiver 16 dias.

## Se algo der errado

> [!PROBLEM] A resposta começa com ORA-00439.
> A versão do seu Mainframe é mais antiga que o recurso. A resposta diz de qual versão você precisa.

> [!PROBLEM] Você roda um bloco de PL/IQL na planilha, e ela responde com uma mensagem de sintaxe.
> Digite o bloco numa linha só, no prompt do Prophet Reactive Console.

> [!PROBLEM] SWITCHOVER responde ORA-16766.
> O reserva não tem o Prophet Database. Instale lá, e espere um segundo para ele ficar em dia.

> [!PROBLEM] START REPLICATION responde OGG-00665.
> A sua rede não tem um nome para a cópia levar. Dê um nome para ela primeiro ([](jsc:network_identity)).

> [!SEE] jsc:prophet_database, jsc:prophet_catalogues, jsc:near_data, jsc:prophet_developer
