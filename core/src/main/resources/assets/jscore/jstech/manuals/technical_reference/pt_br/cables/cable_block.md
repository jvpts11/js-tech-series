---
section: cables
order: 2
icon: minecraft:string
---
# O bloco de cabos

## O que é

É um bloco só, usado pelos cabos de todos os mods da série. Cada tipo de cabo passa numa faixa própria dentro dele, então cabos de mods diferentes cabem no mesmo bloco sem encostar um no outro.

![Cabo de Cobre Isolado](item:jscore:insulated_copper_cable)

## Para que serve

Para passar energia, dados e os cabos periféricos dos computadores pelo mesmo espaço, cada um na sua linha. Tochas, alavancas, botões, placas de pressão e as peças cortadas com a Serra também cabem nesse mesmo bloco ([](jscore:saw)).

## Como conseguir

O bloco não tem item próprio: ele aparece quando você coloca um cabo. O J's Core tem o Cabo de Cobre Isolado, que leva energia, e os canos, todos craftados na crafting table ([](jscore:insulated_copper_cable), [](jscore:basic_pipes)). O J's Computers tem os [cabos de dados](jsc:data_cables), os [cabos periféricos](jsc:peripheral_cables) e o [cabo de crafting](jsc:crafting_interfaces). Já o J's Industrial tem o [Cabo de Controle Industrial](jsindustrial:industrial_control_cable) e o [Cabo de Ligação de Pesquisa](jsindustrial:research_groups).

Passe o mouse em cima de um cabo no inventário: a dica diz para que ele serve e até onde um trecho dele alcança.

## Como usar

1. Use o cabo num bloco para colocar ele ali, como qualquer bloco. Dois cabos do mesmo tipo, lado a lado, se ligam sozinhos.
2. Para colocar um trecho inteiro, segure o clique e olhe mais adiante. O trecho aparece contornado, em branco onde dá para colocar e em vermelho onde tem algo no caminho. Quando você solta, ele coloca tudo de uma vez, até 64 blocos, gastando os cabos da sua mão.
3. Use um cabo de outro tipo no mesmo bloco, e ele entra na faixa dele. Se você quer o cabo no bloco ao lado, agache antes de clicar.
4. Use um corante num fio para mudar a cor dele, um corante por fio. Dois fios do mesmo tipo com cores diferentes não se ligam, então dá para passar duas linhas lado a lado. Já o fio sem cor se liga a qualquer um.
5. Bata no bloco para tirar o fio em que você está mirando: ele volta como item, e os outros fios ficam lá.
6. Use a Chave Inglesa Básica perto da ponta de um fio para ajustar como ele conversa com o bloco ao lado ([](jscore:basic_wrench)), e a Serra para esconder o cabo atrás de uma fachada ([](jscore:saw)).

## O que pode dar errado

> [!PROBLEM] Dois cabos lado a lado não se ligam.
> Só se ligam dois cabos do mesmo tipo e com cores que combinam. Um cabo de energia nunca se liga a um cabo de dados, nem dentro do mesmo bloco, e um fio vermelho nunca se liga a um azul. Uma ponta que a chave deixou em Desligada também não se liga.

> [!PROBLEM] O cano não entra num bloco que já tem cabo.
> Cano e cabo nunca ficam no mesmo bloco: canos dividem espaço com canos, e cabos com cabos. Passe o cano pelo bloco ao lado.

> [!PROBLEM] O trecho parou no meio do caminho.
> O texto acima da hotbar diz onde e por quê: tinha algo no caminho, o lugar é protegido, o lugar não está carregado ou acabou o cabo na sua mão.

> [!SEE] jscore:network_probe
