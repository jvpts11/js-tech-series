---
section: iql_verbs
order: 379
---
# Operações compostas

Às vezes um trabalho só fica pronto com vários pedidos: segurar o carvão, craftar as tochas, mandar tudo embora. Uma Operação composta pede isso de uma vez, numa linha. Assim você acompanha uma Operação só, e ninguém pega os seus itens entre um passo e outro.

> [!DEFINE] Operação composta
> Uma Operação feita de passos, com um id, uma linha no log, um estado e um cancelamento só. O que um passo traz ou crafta fica reservado para o próximo.

Você coloca LOCK, FETCH e CRAFT na frente do verbo principal, sempre nessa ordem. O LOCK segura o que o passo vai usar, tudo ou nada ([](jsc:lock_unlock)). O FETCH busca nas redes federadas o que está faltando ([](jsc:send_receive)). E o CRAFT faz o que ainda faltar depois disso.

A {{table}} mostra alguns exemplos.

Table: Operações compostas

| Instrução | O que ela faz |
| --- | --- |
| `FETCH CRAFT 64 torch` | busca os ingredientes que faltam e depois crafta |
| `LOCK FETCH CRAFT 64 torch FROM NETWORK 'Base B'` | segura tudo, busca o resto na Base B e depois crafta |
| `CRAFT SEND 64 torch TO NETWORK 'Base B'` | crafta o que falta e depois manda as 64 |
| `LOCK SEND 1000 iron_ingot TO NETWORK 'Base B'` | vai a quantidade inteira, ou não vai nada |

O verbo principal pode ser CRAFT, SELECT, MOVE, SEND ou DELETE. A resposta diz "Operação composta <id> iniciada" e quantos passos ela tem.

## Passos com THEN

Para itens diferentes, ligue os passos com THEN. Continua sendo uma Operação só, com no máximo oito passos. Um passo também pode ser um LOCK ou um RECEIVE sozinho.

```iql chain.iql
LOCK 128 coal THEN CRAFT 64 torch THEN SEND 64 torch TO NETWORK 'Base B'
```

Com LOCK na frente, tudo o que esses passos vão gastar fica reservado antes do primeiro começar, então nada para no meio. Se não der para reservar, a Operação espera, ou falha na hora se você escreveu NOWAIT ([](jsc:held_items)).

Quando um passo falha, a Operação composta para ali, termina como FAILED e diz qual foi o passo. O que os passos de antes fizeram continua feito, e o que estava reservado é solto. Se um passo termina pela metade, ele passa menos coisa para o próximo, e a Operação composta termina como COMPLETED_PARTIAL. As SubOperações mostram cada passo e até onde ele chegou.

## Perguntando antes de craftar

CHECK CRAFT é uma pergunta, e não uma Operação. Ele diz o que um craft gastaria: o que está em estoque, o que falta, e qual rede federada tem o resto.

```iql check.iql
CHECK CRAFT 64 torch
```

A {{table}} mostra as respostas dele.

Table: As respostas do CHECK CRAFT

| Resposta | O que significa |
| --- | --- |
| `<n> <item> pode ser craftado agora: usa <itens>` | Está tudo em estoque. |
| `<n> <item> usa <itens>, e falta <itens>` | Falta alguma coisa. O nome entre parênteses é o da rede que tem, com a quantidade. |
| `nada nesta rede crafta <item>` | Nenhum padrão da sua rede faz esse item. |

## Se algo der errado

> [!PROBLEM] o passo <n> de <m>, <passo>, não foi feito: <motivo>
> A sequência parou nesse passo, pelo motivo que ela mostra. O que os passos de antes fizeram continua feito, e o que estava travado para a sequência fica livre de novo.

> [!PROBLEM] os verbos da frente vão LOCK, FETCH, CRAFT, cada um uma vez, e CRAFT não vai na frente de um CRAFT
> Coloque os verbos nesta ordem, antes do verbo principal: LOCK, depois FETCH, depois CRAFT.

> [!PROBLEM] uma Operação composta aceita no máximo 8 passos
> Divida em duas instruções, ou coloque os passos num procedimento ([](jsc:databases_procedures)).

> [!SEE] jsc:held_items, jsc:send_receive, jsc:iql_craft
