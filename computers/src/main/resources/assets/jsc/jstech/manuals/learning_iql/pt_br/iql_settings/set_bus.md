---
section: iql_settings
order: 375
---
# SET BUS

O SET BUS muda os ajustes de um [barramento](jsc:buses) pelo prompt. O barramento é aquela peça no cabo de dados que leva itens entre a rede e um baú ou uma máquina. O SET BUS faz o mesmo que a janela dele: liga, desliga, escolhe o que ele leva, quanto e quando ([](jsc:bus_window)). Use quando um script ou um job precisa mexer em um barramento, ou quando você tem muitos para deixar iguais.

1. Dê um nome ao barramento na janela dele. É pelo nome que o IQL acha um barramento, então não repita nomes na mesma rede.
2. Em um prompt da mesma rede, digite iql SET BUS, o nome e um ajuste. Se o nome tiver espaços, coloque entre aspas. Tanto faz maiúscula ou minúscula.
3. Leia a resposta. Se for "barramento Ore in ajustado", ele já mudou, e a janela marca o ajuste com IQL, ou com o nome do job que fez a mudança.

Cada instrução muda um ajuste só, então escreva uma para cada coisa que você quer mudar.

```iql bus.iql
SET BUS 'Ore in' ON
SET BUS 'Ore in' KEEP 16 MAX 64
```

Table: Os ajustes do SET BUS

| Instrução | O que faz |
| --- | --- |
| `SET BUS 'x' ON` | Liga o barramento. |
| `SET BUS 'x' OFF` | Desliga o barramento. |
| `SET BUS 'x' MODE CONTINUOUS` | Ele trabalha o tempo todo. |
| `SET BUS 'x' MODE ON DEMAND` | Ele só trabalha enquanto o cabo dele tiver sinal de redstone. |
| `SET BUS 'x' FILTER ONLY a, b` | Leva só esses itens, no máximo 5. |
| `SET BUS 'x' FILTER ALL BUT a, b` | Leva tudo, menos esses. |
| `SET BUS 'x' FILTER NONE` | Esvazia as células do filtro. As tags continuam lá. |
| `SET BUS 'x' FILTER TAG c:ores, c:logs` | Lista todo item com essas tags, no máximo 4, no lugar das que ele tinha. |
| `SET BUS 'x' MATCH FUZZY` | Comparação aproximada: tanto faz o dano ou os componentes do item. |
| `SET BUS 'x' MATCH EXACT` | Comparação exata. |
| `SET BUS 'x' KEEP 16 MAX 64` | Um Barramento de Importação deixa 16 no baú, e um de Exportação enche o baú até 16. Cada viagem leva no máximo 64. |
| `SET BUS 'x' MAX 64` | Cada viagem leva no máximo 64. Com 0, não tem limite. |
| `SET BUS 'x' KEEP iron_ore 16 MAX iron_ore 64` | A mesma coisa para um item da lista, num barramento Transition. |
| `SET BUS 'x' PRIORITY 5` | Qual barramento passa na frente. É um número inteiro, e pode ser negativo. |
| `SET BUS 'x' WHEN STOCK iron_ore < 512` | Só trabalha enquanto a rede tiver menos de 512 do item. |
| `SET BUS 'x' WHEN STOCK TAG c:ores < 4096` | A mesma coisa, somando todo item com a tag. |
| `SET BUS 'x' WHEN TIME BETWEEN 18 AND 6` | Só trabalha entre essas horas, no lugar das que ele tinha. Pode passar da meia-noite. |
| `SET BUS 'x' AFTER BUS 'Coal in'` | Espera o outro barramento terminar. |
| `SET BUS 'x' ACCESS READ AND WRITE` | Num Barramento de Armazenamento Externo: a rede pode tirar do inventário e colocar nele. |
| `SET BUS 'x' ACCESS READ ONLY` | A rede só pode tirar do inventário. |
| `SET BUS 'x' ACCESS WRITE ONLY` | A rede só pode colocar no inventário. |

Depois de WHEN STOCK, o único sinal que vale é o <. KEEP e MAX aceitam um número inteiro que não seja negativo. As horas do WHEN TIME são cheias, de 0 a 23, escritas como 18 ou 18:00. Numa lista, separe os itens com vírgulas. Um item do Minecraft usa o nome curto, um de outro mod usa o nome completo, com os dois-pontos, e um fluido vai com o tipo na frente, como FLUID water.

Nem todo barramento tem todos os ajustes. Para ter filtro, ele precisa ser da Legacy em diante. Para condições e prioridade, do Standard em diante. E para tags e comparação aproximada, do Advanced em diante ([](jsc:buses_by_era)). O que cada ajuste quer dizer está explicado junto com a janela ([](jsc:bus_keep_max_and_priority), [](jsc:bus_filters_and_tags)).

WHEN e AFTER BUS acrescentam uma condição, e cabem no máximo 4 em cada barramento. O IQL não tira condições depois, com exceção das horas, que o próximo WHEN TIME troca. As outras você tira na janela do barramento ([](jsc:bus_conditions)).

Um job também pode ligar e desligar um barramento, como em CREATE JOB stop_ore AS SET BUS 'Ore in' OFF WHEN qty(iron_ore) >= 5000 ([](jsc:iql_jobs)).

A {{table}} mostra o que a rede responde.

Table: As respostas do SET BUS

| Resposta | O que significa |
| --- | --- |
| `barramento <nome> ajustado` | O ajuste foi salvo. |
| `nenhum barramento chamado <nome> nesta rede` | Nenhum barramento da rede tem esse nome. |
| `o barramento <nome> não pode ser ajustado assim: a era ou o tipo dele não tem esse ajuste` | Este barramento não tem esse ajuste. A resposta é a mesma para o sexto item de um filtro e para a quinta condição. |
| `<item> não está no filtro do barramento <nome>` | O item precisa estar no filtro do barramento antes. |
| `nenhum item, fluido ou gás chamado <item>` | Não existe item, fluido nem gás com esse nome. |

## Se algo der errado

> [!PROBLEM] SET BUS precisa do nome do barramento, entre aspas quando tem espaços
> Escreva o nome depois de BUS, e coloque entre aspas se ele tiver espaços.

> [!PROBLEM] A resposta diz "SET BUS precisa de um ajuste: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS ou ACCESS".
> Faltou dizer o que ajustar. Escreva uma dessas palavras depois do nome.

> [!PROBLEM] um barramento não tem o ajuste <palavra>
> Use um dos ajustes da {{table:-2}}. Isso também acontece quando o nome tem espaços e está sem aspas, porque a segunda palavra dele é lida como o ajuste.

> [!PROBLEM] token inesperado: <palavra>
> Uma instrução só muda um ajuste. Escreva o próximo em outra instrução.

> [!PROBLEM] nenhum barramento chamado <nome> nesta rede
> Confira o nome na janela do barramento. Se ele estiver em uma parte do mundo que não está carregada, a rede também não acha.

> [!PROBLEM] esperava um número, encontrou: <texto>
> Depois de KEEP ou MAX vai um número inteiro.

> [!PROBLEM] não é uma hora do dia: <texto>
> Use uma hora cheia, de 0 a 23. Minutos não valem, então 18:30 é recusado.

> [!PROBLEM] O barramento foi ajustado, e não leva nada.
> Abra a janela dele: a aba ATIVIDADE diz o que está segurando ([](jsc:bus_activity)).

> [!SEE] jsc:bus_filters_and_tags, jsc:bus_keep_max_and_priority, jsc:bus_conditions
