---
section: bus_windows
order: 129
icon: jsc:import_bus
---
# A janela de um barramento

É na janela do barramento que você diz o que ele deve levar, e é nela que você vê o que ele já fez. Para abrir, clique com o botão direito no barramento já colocado no cabo. O título, em maiúsculas, diz qual é o barramento: BARRAMENTO DE IMPORTAÇÃO, por exemplo, ou ARMAZENAMENTO EXTERNO. Uma luz no canto direito de cima mostra como está o cabo dele, e na primeira aba o seu inventário fica embaixo.

Table: As abas da janela

| Aba | O que mostra |
| --- | --- |
| CONFIGURAR | O nome do barramento e os ajustes dele, linha por linha. |
| ATIVIDADE | O que ele levou há pouco, e o que segurou ele ([](jsc:bus_activity)). |
| SOFTWARE | Os ajustes escritos em IQL e em Sigma, e qual programa definiu o quê. |

## A luz

Se o cabo do barramento chega a uma rede, a luz fica verde, e com o mouse em cima ela diz VINCULADO. Se não chega a rede nenhuma, ela fica vermelha e diz OFFLINE. Quando o problema é o cabo ser comprido demais, ela conta mais: quantos cabos tem o trecho, até onde aquele cabo alcança, e que um roteador ou um repetidor no caminho renova o alcance.

## CONFIGURAR

Primeiro vem o campo NOME. Digite um nome de até 32 caracteres, e ele já passa a valer. É por esse nome que os programas acham o barramento, então vale a pena dar um a cada barramento ([](jsc:programming_buses)).

Embaixo do nome ficam os ajustes, e quais aparecem depende da era: o Vintage tem poucos, e o Advanced e o Exa têm todos ([](jsc:buses_by_era)). Cada linha tem o nome do ajuste, os controles e, às vezes, uma nota. Se as linhas não couberem, role com a roda do mouse. Nos Barramentos de Importação e de Exportação, a última linha, VELOCIDADE, é só para você saber: mostra quantos itens por tick o barramento leva ali, e quantos o cabo carrega.

A {{table}} mostra como mexer em cada linha.

Table: Como mudar uma linha

| Tipo de linha | Como mudar |
| --- | --- |
| Células do filtro | Pegue um item com o mouse no seu inventário e clique com ele na célula para listar. O item continua seu. Para limpar a célula, clique nela sem nada no mouse. |
| Opções, como SÓ ESTES ou SOB DEMANDA | Clique na opção que você quer. |
| Números: MANTER, MÁX e PRIORIDADE | Clique em - ou em +. Cada clique muda 1. Com Shift pressionado, MANTER e MÁX mudam de 16 em 16. |
| Condições e tags | Clique no botão com o + para colocar uma. Para tirar, clique na tag, ou no x no fim da linha da condição. |

O que cada ajuste faz está na página dele: os filtros ([](jsc:bus_filters_and_tags)), MANTER, MÁX, PRIORIDADE, MODO e ENERGIA ([](jsc:bus_keep_max_and_priority)), e as condições ([](jsc:bus_conditions)). Não existe botão de salvar: cada mudança vale na hora.

## SOFTWARE

Esta aba escreve os ajustes do barramento como instruções de IQL e como chamadas de Sigma. Assim você vê o que digitar para deixar um barramento igualzinho por um programa. Ela é só para ler, e ninguém precisa dela para usar um barramento. ENDEREÇO mostra o nome do barramento em forma de endereço, como bus://Ore in. E a parte DEFINIDO POR PROGRAMAS lista quem definiu cada ajuste, com linhas como "IQL: o quanto manter", ou diz que nenhum programa mexeu em nada ainda.

> [!DEFINE] Sigma
> Uma das linguagens de programação do mod. Com ela, um programa ajusta os barramentos do mesmo jeito que o IQL.

Se um programa definiu um ajuste, passe o mouse sobre ele para ver qual foi. Se você mudar esse ajuste na janela, ele volta a ser seu.

## Se algo der errado

> [!PROBLEM] Um programa não acha o barramento.
> O barramento está sem nome, ou o programa usa outro. Coloque em CONFIGURAR o nome que o programa usa. Quando falta o nome, ENDEREÇO avisa: "Dê um nome ao barramento em CONFIGURAR para o software poder achá-lo."

> [!PROBLEM] A luz diz OFFLINE.
> O cabo do barramento não está em rede nenhuma. Ligue ele a uma ([](jsc:first_network)). Se já estiver ligado, passe o mouse na luz: um trecho mais comprido do que o cabo alcança não leva nada, e precisa de um roteador ou um repetidor no caminho ([](jsc:data_cables)).

> [!PROBLEM] Um ajuste não está como você deixou.
> Um programa mudou ele. Passe o mouse sobre o ajuste para ver qual programa foi, e mude na janela para ele voltar a ser seu.

> [!SEE] jsc:bus_activity, jsc:programming_buses
