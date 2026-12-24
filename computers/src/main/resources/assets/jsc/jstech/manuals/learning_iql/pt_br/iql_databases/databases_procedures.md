---
section: iql_databases
order: 385
---
# Procedimentos com parâmetros, e o WAIT

Um procedimento é uma lista de instruções salva com um nome ([](jsc:iql_procedures)). Ele pode receber valores toda vez que você roda, então um só procedimento repõe o item que você disser. E também pode esperar entre uma instrução e outra, sem travar o mundo. Para isso, a rede precisa de um motor que guarde procedimentos, como o Midsoft IQL Server.

```iql restock.iql
CREATE PROCEDURE restock @min INT, @item ITEM = 'diamond' AS { CRAFT @min @item; WAIT 30; QUERY * FROM items WHERE item = @item };
EXEC restock 64;
EXEC restock @min = 32, @item = 'iron_ingot';
```

1. Depois do nome do procedimento, escreva cada parâmetro: uma arroba, o nome e o tipo. Se ele puder ficar de fora, coloque também = e um valor.
2. Nas instruções, escreva o parâmetro no lugar em que o valor dele deve entrar.
3. Rode com EXEC e os valores em ordem, separados por vírgulas, ou diga de quem é cada um, como @min = 32.

Os tipos são os mesmos das colunas de uma tabela, como INT para um número inteiro, TEXT para um texto e ITEM para um item ([](jsc:databases_tables)). O valor entra como valor, e nunca como parte da instrução, então um texto com aspas dentro continua sendo um texto só. Um valor do tipo errado, um parâmetro sem valor ou um que o procedimento não tem é recusado antes de qualquer coisa rodar.

## WAIT

O WAIT pausa um procedimento ou um gatilho, e com isso também um job que roda um procedimento. O resto continua depois, no tempo do mundo. Nada fica travado enquanto isso: o Mainframe guarda o que falta e roda quando chega a hora, mesmo que o mundo tenha sido salvo e carregado de novo. A {{table}} mostra o que um WAIT pode esperar.

Table: As formas do WAIT

| Instrução | Quando o resto roda |
| --- | --- |
| `WAIT 30` | Depois de 30 segundos. WAIT 100t espera 100 ticks, WAIT 5m, 5 minutos, e WAIT 2h, 2 horas. |
| `WAIT FOR OPERATION @last` | Quando a última Operação que o procedimento começou tiver terminado, seja como for. Um id no lugar de @last escolhe outra. |
| `WAIT UNTIL STOCK iron_ingot >= 64` | Quando a rede tiver essa quantidade do item. Aceita >=, >, <=, < e =. |
| `WAIT UNTIL STOCK iron_ingot >= 64 TIMEOUT 5m` | A mesma coisa, só que, passados 5 minutos, o procedimento para ali e o resto nunca roda. O registro de eventos da rede avisa. O TIMEOUT também vale com WAIT FOR OPERATION. |

Assim, um procedimento pode craftar, esperar o craft e separar o que fez: { CRAFT 64 torch; WAIT FOR OPERATION @last; MOVE 64 torch FROM items TO shop.torches }.

O que vem depois de um WAIT roda no Mainframe, sem ninguém no prompt. Então um SELECT ali leva os itens para o armazenamento do Mainframe, e não para o seu computador, e ninguém vê as linhas de um QUERY. Cada Mainframe aguenta no máximo 256 procedimentos esperando.

Um programa em Sigma# roda instruções em um banco de dados com o Iql.Connect, e dá os valores a um procedimento do mesmo jeito ([](jsc:sigma_iql_connect)).

## Se algo der errado

> [!PROBLEM] A resposta diz que o procedimento precisa de um valor para um parâmetro.
> Dê o valor, ou crie o parâmetro com = e um valor, para ele poder ficar de fora.

> [!PROBLEM] A resposta diz que um texto não é um valor de um certo tipo.
> O valor não combina com o parâmetro, como uma palavra num INT. Olhe os tipos na linha do CREATE PROCEDURE: o Modificar do estúdio mostra ela ([](jsc:studio_explorer)).

> [!PROBLEM] A resposta é "não é possível ler o parâmetro", e depois o que você digitou.
> Escreva uma arroba, o nome e o tipo, como @min INT, com uma vírgula entre um parâmetro e outro.

> [!PROBLEM] O WAIT é recusado quando você digita ele sozinho.
> Ele só faz sentido dentro de um procedimento ou de um gatilho. Sozinho, não tem o que pausar.

> [!PROBLEM] O resto do procedimento nunca rodou.
> Procure no registro de eventos da rede: um WAIT com TIMEOUT desiste quando o tempo acaba. Sem TIMEOUT, ele espera o quanto for preciso.

> [!SEE] jsc:iql_procedures, jsc:databases_triggers
