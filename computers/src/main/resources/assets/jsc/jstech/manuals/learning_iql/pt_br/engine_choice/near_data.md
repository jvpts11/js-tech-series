---
section: engine_choice
order: 401
icon: jsc:mainframe
---
# Processamento perto dos dados

Quando uma consulta lê uma tabela enorme para responder meia dúzia de linhas, quase todo o tempo vai embora levando linhas pelo cabo. A era Exa traz peças que trabalham no lugar em que os dados estão, e aí só a resposta passa pelo cabo.

> [!DEFINE] drive computacional
> Um drive Vaultis Bolt NVMe CS, que tem o próprio processador e filtra e soma as linhas ali mesmo, onde elas estão.

> [!DEFINE] memória PIM
> Os módulos DDR6-PIM, que fazem os passos de memória de uma consulta dentro dos próprios módulos.

Você precisa das peças, de um motor que saiba usar elas e de uma tabela sua ([](jsc:databases_tables)). Com drives computacionais nos servidores em que a tabela está, a leitura, o WHERE e as somas rodam nos drives, e só as linhas que sobram atravessam o cabo. Já uma consulta que junta duas tabelas lê as duas do jeito normal. Com memória PIM no Mainframe, os passos feitos na memória (ordenar, agrupar e juntar) rodam nos módulos. Mover itens não muda nada, com ou sem isso.

## Quais motores fazem isso

O Prophet Database faz a partir do 11g, com o nome de Smart Scan, e você não precisa ligar nada. O NextgreIQL faz depois que você cria a extensão dele, com CREATE EXTENSION nearscan, e DROP EXTENSION nearscan desfaz. O prompt não aceita essas duas instruções, então rode elas num programa em Sigma, com Iql.Run ([](jsc:iql_library)). O Midsoft IQL Server e o Prophet YourIQL nunca fazem.

## Vendo onde cada passo rodou

```iql explain.iql
EXPLAIN PLAN FOR QUERY item, COUNT(*) FROM shop.sales WHERE qty > 1000 GROUP BY item
```

No Prophet Database, EXPLAIN PLAN FOR e uma consulta roda a consulta e mostra o plano dela, em vez das linhas. Digite na planilha do Prophet IQL Developer, ou escreva ali só a consulta e aperte Explain Plan ([](jsc:prophet_developer)). No NextgreIQL, escreva EXPLAIN QUERY. O Planner Studio dele mostra a linha que vai embaixo do plano, e um programa em Sigma recebe todos os passos.

Cada passo é uma linha, com o último em cima. A coluna step diz o que ele fez, object diz com o quê, rows diz quantas linhas saíram dele, e ran_on diz onde ele rodou ({{table}}).

Table: Onde roda um passo do plano

| Onde rodou | O que quer dizer |
| --- | --- |
| no drive | Num drive computacional, ao lado das linhas. |
| na memória | Na memória do Mainframe. |
| na memória (PIM) | Nos módulos PIM do Mainframe. |
| no servidor | No Mainframe, depois de atravessar o cabo. |

A linha embaixo do plano conta o que passou pelo cabo. Com o Smart Scan, ela diz quantas linhas foram lidas, em quantos drives, e como foram poucas as que atravessaram. Sem ele, diz quantas atravessaram para serem trabalhadas no servidor. O catálogo do master é lido da memória do Mainframe, então dali não passa nada.

## Se algo der errado

> [!PROBLEM] Você tem drives computacionais, e nenhum passo aparece como "no drive".
> A consulta lê uma tabela do master, ou junta duas tabelas, ou os drives estão em servidores em que a sua tabela não está. Crie o banco de dados nos servidores que têm esses drives, com CREATE DATABASE e ON ([](jsc:databases_master)).

> [!SEE] jsc:prophet_features, jsc:databases_weight
