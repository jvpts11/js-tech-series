---
section: automation_jobs
order: 153
---
# O Gerenciador de Automação

O Gerenciador de Automação é a janela em que você cria e acompanha os jobs sem digitar IQL. Um job é um trabalho que a rede faz sozinha, como craftar mais de um item quando ele está acabando. Quem guarda os jobs e dispara cada um é o Motor de Automação, que precisa estar instalado no Mainframe antes ([](jsc:automation_engine)).

Ele é um programa com janela, feito pela Red Cap, e vem em CD: procure nos baús das construções abandonadas da era Legacy ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Instale em qualquer computador da rede e abra pela área de trabalho, como os outros programas ([](jsc:programs)).

Ele roda no Frames XP em diante, no Linux, nos BSDs, no Solarix, no PK-UX e nos sistemas da Quince. Não roda no UNIX System V, no Frames 95, nem em um sistema sem área de trabalho. A rede precisa ter um Mainframe: sem um, a janela diz "sem Mainframe".

Table: As partes da janela

| Parte | O que faz |
| --- | --- |
| A faixa de cima | Fica verde, com o nome do motor e "online", enquanto o Motor de Automação roda. Se não, fica amarela e diz "Nenhum motor - instale o Motor de Automação no Mainframe". |
| A contagem de jobs | Quantos jobs a rede tem, como 3 jobs. |
| A lista de jobs | Uma linha para cada job, com as colunas da próxima tabela. |
| NOVO JOB | O formulário para criar um job, com cinco tipos. |

## A lista de jobs

Table: As colunas da lista de jobs

| Coluna | O que mostra |
| --- | --- |
| JOB | O nome do job. |
| TIPO | O tipo dele: Repor abaixo de, Crafting em Lote, Mover Periodicamente, Previsão ou Personalizado. |
| GATILHO | O intervalo, como every 5m, ou a condição. |
| AÇÃO | O = pausa o job, o > retoma um job pausado, e o x apaga o job na hora, sem perguntar. |

A janela descobre o tipo pela instrução e pelo gatilho, então um job que você digitou em IQL também aparece aqui, do mesmo jeito. Se a instrução começa com CRAFT, o job é Previsão quando o gatilho é um WHEN com forecast(...), Repor abaixo de quando é outro WHEN, e Crafting em Lote nos outros casos. Se ela não começa nem com CRAFT nem com MOVE, ele é Personalizado.

## Criando um job

1. Digite um nome em Nome. Ele tem que ser uma palavra só, sem espaços.
2. Escolha o tipo: Repor abaixo de, Crafting em Lote, Mover, IQL ou Previsão.
3. Preencha os campos que o tipo mostra.
4. Clique em Criar job. Os campos se limpam, e o job novo aparece na lista.

Deu certo quando o job está na lista e a faixa de cima está verde. Um job com intervalo só roda pela primeira vez depois de um intervalo inteiro.

A {{table}} mostra os cinco tipos.

Table: Os cinco tipos

| Tipo | Campos | O que o job faz |
| --- | --- | --- |
| Repor abaixo de | Nome, Id do item, Quando abaixo de | Quando o que a rede tem do item cai abaixo da quantidade, crafta essa quantidade. |
| Crafting em Lote | Nome, Id do item, Quantidade, A cada | Crafta a quantidade do item a cada intervalo. |
| Mover | Nome, Item (vazio=tudo), Quantidade, De, Para, A cada | Leva a quantidade do item de um lugar para o outro a cada intervalo. Sem item, leva tudo. Um lugar é o nome de um servidor ou de um barramento, em uma palavra só. |
| IQL | Nome, Script (no disco do Mainframe), A cada | Roda um arquivo .iql do disco de sistema do Mainframe a cada intervalo. |
| Previsão | Nome, Id do item, Quando abaixo de, Dias à frente (1-3) | Crafta a quantidade do item antes de ele faltar: dispara quando um modelo de previsão carregado calcula que, daqui a esse tanto de dias, vai haver menos do que ela ([](jsc:ai_forecasts)). |

O campo Script lista os arquivos .iql que estão no disco de sistema do Mainframe. Se não houver nenhum, ele diz "nenhum arquivo .iql no disco de sistema do Mainframe". O job guarda o script como ele era quando você criou o job. Então, se mudar o arquivo depois, crie o job de novo com o mesmo nome.

Um job Repor abaixo de só olha o que está na rede agora, e a janela avisa: "Não conta o que já está a caminho." Ela também dá uma dica, que começa com "O Prophet Database conta isso: KEEP" e traz o item e a quantidade. O Prophet Database é outro motor para o Mainframe, e tem a página dele ([](jsc:prophet_database)).

A quantidade só aceita números. Vazia, ela vale 1, e nunca fica abaixo disso. Em A cada vai um intervalo, como 30s ou 5m, sempre maior que zero. Os jeitos de escrever estão na tabela de durações ([](jsc:automation_engine)).

Se você criar um job com o nome de outro que já existe, o novo fica no lugar do antigo.

## Se algo der errado

> [!PROBLEM] O chat diz "os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe".
> Instale o Motor de Automação no Mainframe.

> [!PROBLEM] O chat diz "Dê um nome ao job."
> Digite um nome no campo Nome.

> [!PROBLEM] O chat diz "Repor abaixo de precisa de um item."
> Digite o id do item, como iron_ingot.

> [!PROBLEM] O chat diz "O Crafting em Lote precisa de um item e um intervalo válido (ex.: 30s, 5m)."
> Digite um item, e um intervalo como 30s ou 5m.

> [!PROBLEM] O chat diz "Mover Periodicamente precisa de DE, PARA e um intervalo válido (ex.: 30s)."
> Preencha De e Para, cada um com o nome de um servidor ou de um barramento em uma palavra só, e um intervalo como 30s.

> [!PROBLEM] O chat diz "Um job Previsão precisa de um item e de quantos dias à frente ele olha, de 1 a 3."
> Digite um item, e 1, 2 ou 3 em Dias à frente.

> [!PROBLEM] Um job Previsão nunca dispara.
> Ele espera até haver, na rede, um modelo de previsão carregado que conheça o item. Carregue um ([](jsc:ai_forecasts)).

> [!PROBLEM] O chat diz "Um job de Script IQL precisa de um arquivo .iql e um intervalo válido (ex.: 30s)."
> Escolha um script na lista, e digite um intervalo como 30s.

> [!PROBLEM] O chat diz que não achou o script no disco do Mainframe.
> Salve o arquivo .iql no disco de sistema do Mainframe e escolha ele de novo.

> [!PROBLEM] A faixa diz "Nenhum motor", mas o motor está instalado.
> Ela só mostra o motor enquanto o Mainframe está ligado. Ligue o Mainframe.

> [!PROBLEM] O job está na lista, e nada é craftado.
> Peça o craft você mesmo no programa Rede: ele diz o que falta, como um padrão ou um ingrediente ([](jsc:when_a_craft_goes_wrong)). E lembre que um job Repor abaixo de dispara uma vez, quando a quantidade cai abaixo do limite, e só dispara de novo depois que ela tiver voltado a passar dele.

> [!SEE] jsc:automation_engine, jsc:programs
