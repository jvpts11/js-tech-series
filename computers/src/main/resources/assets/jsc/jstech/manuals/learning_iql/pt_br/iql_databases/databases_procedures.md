---
section: iql_databases
order: 385
---
# Procedimentos com parâmetros, e WAIT

Um procedimento pode receber valores a cada vez que você o roda, e pode esperar entre as suas instruções sem segurar o mundo.

```iql restock.iql
CREATE PROCEDURE restock @min INT, @item ITEM = 'diamond' AS { CRAFT @min @item; WAIT 30; QUERY * FROM items WHERE item = @item };
EXEC restock 64;
EXEC restock @min = 32, @item = 'iron_ingot';
```

1. Depois do nome do procedimento, escreva cada parâmetro: uma arroba, o seu nome e o seu tipo, com = e um valor para um que possa ficar de fora.
2. Nas instruções dele, escreva o parâmetro onde vai o seu valor.
3. Rode-o com EXEC e os valores em ordem, ou nomeie-os, como @min = 32.

Um valor entra como valor, nunca como palavras da instrução: um texto com aspas continua um texto só. Um valor do tipo errado, um parâmetro deixado sem valor, ou um que o procedimento não tem é recusado antes de qualquer coisa rodar.

## WAIT

WAIT pausa um procedimento, um gatilho ou um job, e o resto roda depois, no tempo do mundo. WAIT 30 espera 30 segundos, WAIT 100t espera 100 ticks, e WAIT 5m espera 5 minutos. O tick nunca fica preso: o Mainframe guarda o resto e o roda quando chega a hora, mesmo depois de o mundo ser salvo e carregado de novo. No máximo 256 procedimentos esperam num Mainframe.

Digitado sozinho, fora de um corpo, WAIT é recusado: não tem nada para pausar.

Um programa escrito em Sigma# roda instruções num banco de dados com Iql.Connect, e dá a um procedimento os seus valores do mesmo jeito ([](jsc:sigma_iql_connect)).

> [!PROBLEM] A resposta diz que o procedimento precisa de um valor para um parâmetro.
> Dê o valor, ou declare o parâmetro com = e um valor para deixá-lo de fora.

> [!SEE] jsc:iql_procedures, jsc:databases_triggers
