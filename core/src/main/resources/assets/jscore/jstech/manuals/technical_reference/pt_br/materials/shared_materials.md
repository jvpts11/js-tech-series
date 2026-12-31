---
section: materials
order: 0
icon: jscore:iron_plate
covers_family: jscore:materials
---
# Materiais

## O que é

É aquilo de que o mundo é feito, e que todos os mods da série dividem: os elementos e os isótopos deles, ligas, minerais, as formas exóticas da matéria, os combustíveis comuns e os componentes genéricos. Cada material aparece em várias formas: lingote, pó, chapa, fio, engrenagem, minério em cada rocha, líquido. A dica mostra o símbolo dele e, com Shift segurado, mais detalhes.

![Chapa de Ferro](item:jscore:iron_plate)

## Para que serve

Todos os mods usam os mesmos materiais, então a chapa de ferro que um mod faz é a mesma que o outro pede. As máquinas e as peças são feitas com eles. Você só vê as formas que algum mod instalado usa, por isso um mundo com um mod só da série mostra menos coisa do que um com todos.

## Como conseguir

Tudo começa no minério: cave, ou procure como a página dos veios ensina ([](jscore:veins)). O J's Core, sozinho, só funde o estanho e faz o bronze. O resto sai das máquinas dos mods, e a {{table}} mostra qual delas faz cada forma.

Table: Onde cada forma é feita

| Forma | Com o J's Industrial | Com o J's Computers |
| --- | --- | --- |
| Pó | Macerador, com minério, metal bruto ou lingote | Moedor, com lingote |
| Minério britado | Não faz | Britador, com minério ou metal bruto |
| Lingote | Fornalha, alto-forno ou Forno Elétrico, com pó | Fornalha, alto-forno ou Forno de Indução, com minério britado ou pó |
| Chapa | Compressor, com lingote | Laminador, com lingote |
| Fio | Fieira, na mão, com lingote | Trefiladora |

O J's Industrial também tem ferramentas de mão para as primeiras chapas, fios e pós: o Martelo de Forja, a Fieira e o Almofariz ([a página delas](jsindustrial:hand_tools)). As ferramentas você crafta; já as máquinas dele não têm receita, e vêm da aba criativa. As máquinas do J's Computers são multiblocos que você crafta e monta ([a página delas](jsc:ore_and_metal_machines)).

O estanho bruto e o minério de estanho vão na fornalha e no alto-forno, como o ferro do jogo. E três lingotes de cobre com um de estanho, na crafting table, dão quatro lingotes de bronze.

```recipes
type: minecraft:crafting
making: jscore:bronze_ingot
```

No criativo, todos os materiais em uso estão na aba J's Tech.

## Como usar

1. Não jogue o minério direto na fornalha. Passe ele antes num Macerador ou num Britador: um minério dá dois pós ou dois minérios britados, então você termina com o dobro de lingotes.
2. Coloque cada pó ou minério britado na fornalha: um dá um lingote.
3. Prense os lingotes num Compressor, ou passe num Laminador: um lingote dá uma chapa.

## O que pode dar errado

> [!PROBLEM] O pó não entra numa máquina.
> A máquina só aceita o que está nas receitas dela. Pó vai na fornalha, e não na prensa.

> [!PROBLEM] Você não acha uma forma de que outro jogador falou.
> Nenhum mod seu usa ela, então ela não existe no seu jogo. As receitas que o seu visualizador mostra são todas as que tem.

> [!PROBLEM] O lingote de outro mod não sai mais da receita dele.
> Quando vários mods fazem o mesmo material, um item só vale por todos: primeiro o do jogo, depois o do J's Core. Todas as receitas passam a fazer e a pedir esse, então nada seu se perde. Os outros somem do inventário do criativo e do seu visualizador de receitas, e um que você tenha na mão ou pegue do chão vira sozinho o que ficou. O servidor ajusta tudo isso no `jstech-unification.toml`.
