---
section: iql_recipe_list
order: 411
icon: jsc:import_bus
---
# Guardar itens por tipo

Às vezes você quer que a rede receba só alguns tipos de item, como minério de ferro e carvão, e mais nada. Quem resolve isso é um Barramento de Importação, que leva para a rede os itens do inventário em que ele está encostado ([](jsc:buses)).

> [!DEFINE] Barramento de Importação
> Uma peça do cabo de dados que leva para a rede os itens do inventário na frente dela.

Um barramento só leva o que está no filtro dele. Você muda o filtro com uma linha de SET BUS ([](jsc:set_bus)), ou na própria janela do barramento. Se o nome dele tiver um espaço, coloque entre aspas simples.

> [!DEFINE] Filtro
> A lista do que um barramento pode levar.

Table: Do que a receita precisa

| O que | Precisa ter |
| --- | --- |
| Barramento | Um Barramento de Importação da Legacy em diante para ter filtro, e Advanced ou Exa para usar tags |
| Programa | Nenhum: você digita a linha no prompt |
| Motor | Um motor de IQL rodando no Mainframe, seja qual for |

1. Coloque um Barramento de Importação em um cabo de dados, virado para o inventário de onde ele vai tirar os itens.
2. Abra a janela do barramento e dê um nome a ele, como Ore in ([](jsc:bus_window)).
3. Digite iql SET BUS 'Ore in' FILTER ONLY iron_ore, coal no prompt.
4. Leia a resposta, "barramento Ore in ajustado", e olhe o filtro na janela dele: os dois itens estão nas células.

A {{table}} mostra outras linhas para o mesmo barramento.

Table: Linhas para um barramento chamado Ore in

| Linha | O que o barramento faz |
| --- | --- |
| `SET BUS 'Ore in' FILTER ONLY iron_ore, coal` | Leva só minério de ferro e carvão. |
| `SET BUS 'Ore in' FILTER ALL BUT dirt` | Leva tudo, menos terra. |
| `SET BUS 'Ore in' FILTER NONE` | Esvazia as células do filtro. Um Barramento de Importação sem nada na lista leva tudo. |
| `SET BUS 'Ore in' FILTER TAG c:ores, c:logs` | Leva os itens que têm essas tags. |
| `SET BUS 'Ore in' WHEN STOCK iron_ore < 512` | Espera enquanto a rede tiver 512 minérios de ferro ou mais. |

Com tags, você não precisa listar cada minério pelo nome. As que começam com c: são tags que muitos mods usam em comum.

> [!DEFINE] Tag
> Uma etiqueta que junta vários itens, como c:ores, que junta os minérios.

A {{table}} mostra o que o Barramento de Importação de cada era consegue ajustar.

Table: O que o Barramento de Importação de cada era ajusta

| Era | Filtro | Tags | Condições |
| --- | --- | --- | --- |
| Vintage | Não | Não | Não |
| Legacy | Sim | Não | Não |
| Transition | Sim | Não | Não |
| Standard | Sim | Não | Sim |
| Advanced | Sim | Sim | Sim |
| Exa | Sim | Sim | Sim |

No filtro cabem 5 itens, e cada barramento aceita 4 tags. As condições são as linhas com WHEN: elas fazem o barramento esperar até a rede estar do jeito que você pediu ([](jsc:bus_conditions)).

O filtro escolhe o que o barramento leva, e não para onde vai. Quem decide em qual servidor cada item fica é a rede. Para colocar um tipo de item no servidor que você quiser, use o MOVE ([](jsc:insert_delete_move_drop)), ou separe ele em uma tabela de itens ([](jsc:databases_items)).

## Se algo der errado

> [!PROBLEM] A resposta é "o barramento Ore in não pode ser ajustado assim: a era ou o tipo dele não tem esse ajuste".
> O barramento é Vintage, que não tem filtro, ou você pediu tags em um mais antigo que Advanced. Mais de 5 itens no filtro também dá nisso: use uma tag, ou um segundo barramento no mesmo baú.

> [!PROBLEM] A resposta é "nenhum item, fluido ou gás chamado steel_ingt".
> Confira o id do item, como iron_ore.

> [!PROBLEM] A resposta é "nenhum barramento chamado Ore in nesta rede".
> Confira o nome do barramento. Ele também precisa estar nesta rede.

> [!PROBLEM] O barramento não leva nada.
> Confira se ele está ligado (SET BUS 'Ore in' ON), se o baú tem algum dos itens do filtro, e se a condição do WHEN está valendo.

> [!PROBLEM] O barramento leva tudo o que está no baú.
> O filtro dele está vazio. Liste os itens que você quer, com FILTER ONLY.

> [!SEE] jsc:buses, jsc:bus_filters_and_tags, jsc:bus_conditions, jsc:set_bus
