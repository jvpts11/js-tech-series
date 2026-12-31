---
section: autocrafting
order: 148
---
# O Planejador de Crafting

O Planejador de Crafting é um programa que mostra um craft antes de você fazer ele. Você escolhe um item da lista do que a rede sabe craftar, e ele abre o plano inteiro: cada passo, cada ingrediente e quantos estágios são. É o jeito mais rápido de descobrir por que um craft não daria certo e o que você ainda precisa juntar.

Quem calcula a lista e o plano é a rede, então o que aparece ali é o que ela tem agora, contando também o que as redes federadas com a sua reservam para os pedidos dela. O botão Craftar manda o mesmo pedido que o terminal e a janela Rede mandam ([](jsc:asking_for_a_craft)).

Ele é da Autodeck, um programa da era Standard, e não vem com nenhum sistema. O DVD dele aparece nas construções abandonadas dessa era ([](jsc:abandoned_buildings)), e um Programador pode ter ele para vender a partir do quarto nível ([](jsc:computer_villagers)). Se o Mirror da sua rede tiver o programa, dá para instalar pelo nome, sem disco nenhum. Ele precisa de um sistema com janelas: Frames XP ou mais novo, um dos sistemas da Quince, ou um Linux, BSD ou UNIX com área de trabalho ([](jsc:programs)). Roda em qualquer tipo de computador, e planeja com a rede em que esse computador está.

## Planejando um craft

1. Digitar uma parte do nome do item na caixa de busca.
2. Escolher o item na lista.
3. Dizer quantos você quer, nos botões de menos e de mais, até 100.000. Quanto maior o número, maior o passo.
4. Ler o plano: os estágios e os ingredientes, com o que a rede tem de cada um.
5. Apertar Craftar para começar, ou Imprimir para levar a lista com você.

A {{table}} explica os textos do Planejador de Crafting.

Table: Os textos do Planejador de Crafting

| O texto | O que ele quer dizer |
| --- | --- |
| buscar item | A caixa em que você digita para achar um item na lista. |
| nenhuma correspondência | A busca não achou nenhum item com esse nome. |
| Escolha um item para planejar. | Você ainda não escolheu nada, então não tem plano. |
| planejando | O plano está sendo calculado. |
| Nenhum padrão na rede crafta isso. | A rede não conhece receita para o item, então não tem plano. |
| Craftável, em verde | A rede consegue fazer o item com o que tem agora. |
| Parcial | O plano não dá para rodar inteiro, mesmo sem faltar ingrediente. |
| Em falta: 1, em vermelho | Falta 1 dos ingredientes, com o nome dele ao lado. O botão Craftar fica cinza até a rede ter todos. |
| falta, e um nome | O ingrediente que a rede não tem. Se faltarem vários, a linha diz "faltam", o nome de um e "e mais N", que são os outros. |
| máx, uma quantidade e os estágios | O máximo que a rede consegue fazer agora, e em quantos estágios. |
| Passos e Árvore | O botão que troca entre as duas formas de ver o plano: os estágios em ordem, com os ingredientes, ou a árvore do craft. |
| ESTÁGIOS | Os passos do plano, na ordem em que eles rodam. |
| INGREDIENTES | As matérias-primas, cada uma com quanto o plano pede e quanto a rede tem. |
| tem 12 | A rede tem 12 daquele ingrediente. |
| precisa de 16, tem 15, em vermelho | A rede tem 15 dos 16 que o plano pede daquele ingrediente. |
| bruto | Na árvore, uma matéria-prima, que não tem receita própria. |
| máquina x3, crafting table x2 | Quantas vezes o passo roda em uma máquina, e quantas roda como receita de crafting table. |
| Craftar, e um número | O botão que começa o craft, com a quantidade que ele pede. |
| Imprimir | Imprime o plano na impressora do computador. |
| Diagrama | Abre o craft como um plano de produção no Visual Paradox ([](jsc:production_plans)), num computador que tenha o programa. |

O "máx" é o máximo que a rede consegue fazer neste momento. O programa planeja até 64 passos de profundidade, muito mais do que qualquer item do jogo pede, e corta uma receita que depende dela mesma, para o plano nunca ficar andando em círculos. Na árvore aparecem só os primeiros níveis.

A impressão sai na impressora ligada ao computador ([](jsc:printers)), em forma de lista de compras: o que vai ser feito, os estágios, cada ingrediente com o que precisa e o que a rede tem, e o que está faltando, em uma faixa cinza. No fim saem o nome da máquina e o horário.

## Se algo der errado

> [!PROBLEM] A lista diz "nenhuma receita aqui".
> O computador não está em rede nenhuma, ou a rede dele não tem nada que crafte. Ligue ele à rede ([](jsc:first_network)).

> [!PROBLEM] A tela diz "Nenhum padrão na rede crafta isso."
> Escreva um padrão para o item, de crafting table, de máquina ou de múltiplos estágios ([](jsc:patterns)). Se já existe um padrão carregado, é o motor IQL do Mainframe que está parado: ligue ele de novo ([](jsc:engines)).

> [!PROBLEM] Um ingrediente aparece em vermelho, com o que o plano precisa e o que a rede tem.
> Junte mais desse ingrediente e planeje de novo. Se alguma máquina sua faz ele, dê o padrão dela para a rede.

> [!SEE] jsc:asking_for_a_craft, jsc:patterns, jsc:when_a_craft_goes_wrong, jsc:crafting_manager
