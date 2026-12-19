---
section: engine_choice
order: 401
icon: jsc:mainframe
---
# Processamento perto dos dados

Uma consulta que lê uma tabela grande e responde poucas linhas gasta a maior parte do tempo movendo linhas pelo cabo. A idade Exa traz hardware que trabalha onde os dados estão, para que só a resposta atravesse.

> [!DEFINE] drive computacional
> Um drive Vaultis Bolt NVMe CS, com um processador próprio que filtra e soma linhas onde elas estão.

> [!DEFINE] memória PIM
> Os módulos DDR6-PIM, que fazem os passos de uma consulta na memória dentro dos próprios módulos.

Com drives computacionais nos servidores onde está uma tabela sua, a varredura de uma consulta, o seu WHERE e as suas somas rodam nos drives, e só as linhas que saem atravessam o cabo. Com memória PIM no Mainframe, os passos na memória (ordenar, agrupar, juntar) rodam nos módulos. Mover itens continua igual de um jeito ou de outro.

## Que motores fazem isso

O Prophet Database faz isso a partir do 11g, como o seu Smart Scan. O NextgreIQL faz depois que você cria a extensão dele: CREATE EXTENSION nearscan, e DROP EXTENSION nearscan desfaz. O Midsoft IQL Server e o Prophet YourIQL nunca fazem.

## Vendo onde cada passo rodou

```iql explain.iql
EXPLAIN PLAN FOR QUERY item, COUNT(*) FROM shop.sales WHERE qty > 1000 GROUP BY item
```

No Prophet Database, EXPLAIN PLAN FOR e uma consulta a roda e mostra o seu plano em vez das suas linhas; no NextgreIQL, escreva EXPLAIN QUERY. Cada passo tem uma linha, o último primeiro: o que fez, a quê, quantas linhas saíram dele, e onde rodou ({{table}}).

Table: Onde um passo de um plano roda

| Onde rodou | O que quer dizer |
| --- | --- |
| no drive | Num drive computacional, ao lado das linhas. |
| na memória | Na memória do Mainframe. |
| na memória (PIM) | Nos módulos PIM do Mainframe. |
| no servidor | No Mainframe, depois de atravessar o cabo. |

A linha debaixo do plano diz a você o que atravessou o cabo: com o Smart Scan, quantas linhas foram lidas em quantos drives e quão poucas atravessaram; sem ele, quantas linhas atravessaram para serem trabalhadas no servidor. O catálogo do master é lido da memória do Mainframe, então nada dele atravessa.

> [!SEE] jsc:prophet_features, jsc:databases_weight
