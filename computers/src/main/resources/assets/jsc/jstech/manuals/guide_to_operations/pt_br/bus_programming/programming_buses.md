---
section: bus_programming
order: 131
icon: jsc:export_bus
---
# Programando barramentos

Tudo o que você ajusta na janela de um barramento, um programa também ajusta. Isso compensa quando você tem muitos barramentos para deixar iguais, ou quando um ajuste precisa mudar sozinho: um programa pode desligar um barramento quando vem uma tempestade, por exemplo, ou trocar o filtro quando um pedido termina. Para usar um barramento, você nunca precisa disso.

Existem dois jeitos de fazer. O IQL é a linguagem de consulta da rede, e serve bem para uma linha digitada no prompt ([](jsc:iql)). Já o Sigma é uma linguagem de programação, para quando o programa precisa tomar decisões, e tem um irmão, o Sigma#. O Livro do Sigma ensina os dois ([](jsc:sigma_two_languages)).

1. Dê um nome ao barramento na janela dele ([](jsc:bus_window)). É pelo nome que um programa acha um barramento, e só na rede em que ele roda.
2. No prompt de um computador da rede, digite iql e uma instrução da primeira tabela, como iql SET BUS 'Ore in' OFF.
3. Aperte [[Enter]]. A resposta é "barramento Ore in ajustado", e o ajuste muda também na janela do barramento, com a marca de quem mudou.

Tanto faz escrever o nome com letra maiúscula ou minúscula. Só que, se dois barramentos da rede tiverem o mesmo nome, vale o primeiro que ela achar, então não repita nomes. E um nome com espaços vai entre aspas.

Os itens do Minecraft são escritos só com o nome curto, como iron_ore. Os de outros mods precisam do nome completo, como namespace:path. Para um fluido, coloque a palavra FLUID na frente, como em FLUID water.

## Instruções IQL

Cada instrução ajusta uma coisa só. Para ajustar duas, escreva duas instruções.

Table: As instruções IQL de um barramento

| Instrução | O que faz |
| --- | --- |
| `SET BUS 'Ore in' ON` | Liga o barramento. |
| `SET BUS 'Ore in' OFF` | Desliga o barramento. |
| `SET BUS 'Ore in' MODE ON DEMAND` | Só trabalha com sinal de redstone. Com MODE CONTINUOUS, trabalha o tempo todo. |
| `SET BUS 'Ore in' FILTER ONLY iron_ore, coal` | Lista os itens que ele leva, no máximo 5. |
| `SET BUS 'Ore in' FILTER ALL BUT dirt` | Leva tudo, menos os itens listados. |
| `SET BUS 'Ore in' FILTER NONE` | Limpa o filtro inteiro, com as tags também. |
| `SET BUS 'Ore in' FILTER TAG NONE` | Limpa só as tags e deixa os itens listados. |
| `SET BUS 'Ore in' FILTER TAG c:ores, c:logs` | Lista tags, num barramento Advanced ou Exa, no lugar das que ele tinha. |
| `SET BUS 'Ore in' MATCH FUZZY` | Liga a busca aproximada, num barramento Advanced ou Exa. MATCH EXACT volta para a exata. |
| `SET BUS 'Ore in' KEEP 16 MAX 64` | Ajusta o manter e o máximo do barramento inteiro. |
| `SET BUS 'Ore in' KEEP iron_ore 16 MAX iron_ore 64` | Ajusta o manter e o máximo de um item listado, num barramento Transition. |
| `SET BUS 'Ore in' PRIORITY 5` | Ajusta a prioridade, num barramento do Standard em diante. |
| `SET BUS 'Ore in' WHEN STOCK iron_ore < 512` | Coloca uma condição de estoque. |
| `SET BUS 'Ore in' WHEN STOCK TAG c:ores < 4096` | Coloca uma condição de estoque para uma tag. |
| `SET BUS 'Ore in' WHEN TIME BETWEEN 18:00 AND 06:00` | Coloca a condição de horas, no lugar da que houver. |
| `SET BUS 'Ore in' AFTER BUS 'Coal in'` | Faz ele esperar outro barramento terminar. |
| `SET BUS 'Ore in' WHEN ALWAYS` | Tira todas as condições, e ele passa a trabalhar a qualquer hora. |
| `SET BUS 'Chest wall' ACCESS READ ONLY` | Diz o que a rede pode fazer com um Barramento de Armazenamento Externo: READ ONLY, WRITE ONLY ou READ AND WRITE. |

Cada instrução dessas acrescenta uma condição. Só as horas são diferentes: as novas entram no lugar das antigas. O WHEN ALWAYS tira todas de uma vez. Para tirar uma só, use a janela do barramento ([](jsc:bus_conditions)).

## Chamadas Sigma

Em Sigma, você começa com bus("Ore in") e chama o que quer ajustar. Dá para emendar uma chamada na outra, como na linha do Keep e do Max. A lista completa está no Livro do Sigma ([](jsc:buses_library)).

Table: As chamadas Sigma de um barramento

| Chamada | O que faz |
| --- | --- |
| `bus("Ore in").Only("iron_ore, coal");` | Lista os itens que ele leva. |
| `bus("Ore in").AllBut("dirt");` | Leva tudo, menos os itens listados. |
| `bus("Ore in").Tag("c:ores");` | Acrescenta uma tag às que ele já lista. |
| `bus("Ore in").Fuzzy(true);` | Liga a busca aproximada. |
| `bus("Ore in").Keep(16).Max(64);` | Ajusta o manter e o máximo do barramento inteiro. |
| `bus("Ore in").Item("iron_ore").Keep(16);` | Ajusta o manter de um item listado. |
| `bus("Ore in").Priority(5);` | Ajusta a prioridade. |
| `bus("Ore in").WhenStock("iron_ore", 512);` | Coloca uma condição de estoque. |
| `bus("Ore in").Between(18, 6);` | Coloca a condição de horas, das 18:00 às 06:00. |
| `bus("Ore in").After(bus("Coal in"));` | Faz ele esperar outro barramento terminar. |
| `bus("Ore in").OnDemand();` | Só trabalha com sinal de redstone. |
| `bus("Ore in").Off();` | Desliga o barramento. Para ligar, use On(). |

Um bom jeito de aprender é olhar a aba SOFTWARE de um barramento: ela mostra as linhas de IQL e de Sigma que deixariam ele exatamente como está agora ([](jsc:bus_window)). A condição de horas aparece ali em forma de job, como CREATE JOB bus_hours AS SET BUS 'Ore in' ON WHEN TIME BETWEEN 18:00 AND 06:00. Essa linha não cria um job de verdade: ela vira a condição de horas do próprio barramento.

## Quando uma instrução é recusada

Table: As respostas a uma instrução de barramento

| Mensagem | O que significa |
| --- | --- |
| SET BUS precisa do nome do barramento, entre aspas quando tem espaços | Faltou o nome do barramento, ou ele tem espaços e está sem aspas. |
| SET BUS precisa de um ajuste: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS ou ACCESS | Faltou dizer o que ajustar. Escreva uma das palavras da lista. |
| um barramento não tem o ajuste, e depois a palavra que você digitou | A palavra depois do nome não é um ajuste. Confira se está escrita certo. |
| nenhum barramento chamado Ore in nesta rede | Nenhum barramento tem esse nome na rede em que o programa roda. |
| barramento Ore in ajustado | Deu certo, e o barramento já mudou. |
| o barramento Ore in não pode ser ajustado assim: a era ou o tipo dele não tem esse ajuste | Ele não tem esse ajuste, como PRIORITY num barramento Legacy, ou ON e OFF num de Armazenamento Externo. A resposta é a mesma para o sexto item de um filtro e para a quinta condição. |
| nenhum item ou fluido chamado, e depois o nome que você digitou | O filtro não conhece esse nome. Itens de outros mods precisam do nome completo. |
| coal não está no filtro do barramento Ore in | Para ter um KEEP ou um MAX só dele, o item precisa estar no filtro antes. |
| não é uma hora do dia: 18:30 | Depois de BETWEEN vai uma hora cheia, de 0 a 23, como 18 ou 18:00. |
| 25 não é uma hora do dia | A mesma coisa, dita para um programa em Sigma que chama Between. |

## Se algo der errado

> [!PROBLEM] A linha de um programa diz que não há nenhum barramento com esse nome.
> Confira o nome do barramento na aba CONFIGURAR, e se ele está na mesma rede em que o programa roda. Um barramento numa parte do mundo que não está carregada também não é achado.

> [!PROBLEM] Um programa em Sigma para na linha que ajusta um barramento.
> O barramento recusou o ajuste. O programa para ali e diz o motivo, com as palavras da tabela acima.

> [!PROBLEM] O barramento não aceita a quinta condição.
> O máximo é 4. Tire uma antes de colocar a nova.

> [!PROBLEM] Um ajuste não muda.
> A era do barramento não tem esse ajuste. Veja quais cada era tem em Barramentos por era ([](jsc:buses_by_era)).

> [!PROBLEM] Uma hora é recusada.
> Use horas cheias, de 0 a 23, como 18 para as seis da tarde.

> [!SEE] jsc:iql, jsc:what_iql_is, jsc:buses_library
