---
section: iql_verbs
order: 379
---
# Operações compostas

> [!DEFINE] Operação composta
> Uma Operação feita de passos: um id, uma linha no log, um status e um cancelamento. O que um passo traz ou fabrica fica retido para o seguinte.

Você escreve LOCK, FETCH e CRAFT antes do verbo que age, nessa ordem. LOCK retém o que o passo usa, tudo ou nada. FETCH traz o que falta das redes federadas. CRAFT fabrica o que ainda falta.

A {{table}} mostra o que cada uma faz.

Table: Operações compostas

| Comando | O que faz |
| --- | --- |
| `FETCH CRAFT 64 torch` | traz os ingredientes que faltam e depois fabrica |
| `LOCK FETCH CRAFT 64 torch FROM NETWORK 'Base B'` | retém tudo, traz o resto da Base B e depois fabrica |
| `CRAFT SEND 64 torch TO NETWORK 'Base B'` | fabrica o que falta e depois envia as 64 |
| `LOCK SEND 1000 iron_ingot TO NETWORK 'Base B'` | a quantidade inteira vai, ou nada vai |

Itens diferentes se encadeiam com THEN, e continua sendo uma Operação, com no máximo oito passos.

```iql chain.iql
LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO NETWORK 'Base B'
```

Com LOCK na frente, tudo o que esses passos vão usar fica retido antes do primeiro passo, para que nada comece pela metade. Quando não dá para reter, a Operação espera, ou falha na hora com NOWAIT.

Quando um passo falha, a Operação composta termina FAILED nesse passo, e o nomeia. O que os passos anteriores fizeram continua feito, e tudo o que ela retinha é solto. Um passo que termina parcial passa adiante menos, e a Operação composta termina COMPLETED_PARTIAL. Suas SubOperações nomeiam cada passo e até onde ele chegou.

## Perguntar antes de fabricar

CHECK CRAFT é uma pergunta, não uma Operação. Ela diz o que um craft usaria: o que há em estoque, o que falta e qual rede federada tem o resto.

```iql check.iql
CHECK CRAFT 64 torch
```

## Se algo der errado

> [!PROBLEM] o passo <n> de <m>, <passo>, não foi feito
> A linha do próprio passo no log diz por quê. Os passos anteriores continuam feitos.

> [!PROBLEM] LOCK, FETCH e CRAFT estão na ordem errada.
> Escreva-os antes do verbo nessa ordem: LOCK, depois FETCH, depois CRAFT.

> [!SEE] jsc:held_items, jsc:send_receive, jsc:iql_craft
