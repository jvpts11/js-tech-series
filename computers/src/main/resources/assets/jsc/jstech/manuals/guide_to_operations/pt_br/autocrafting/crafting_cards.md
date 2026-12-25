---
section: autocrafting
order: 141
icon: jsc:crafting_card_pcie3
covers_family: jsc:crafting_cards
---
# Placas de Crafting

A Placa de Crafting é a peça que faz um Computador de Crafting craftar. Ela vai em um slot de expansão, do mesmo jeito que uma placa de vídeo, e sem ela o computador não faz craft nenhum ([](jsc:crafting_computers)).

Para instalar, clique com o botão direito no Computador de Crafting, o que abre a tela de montagem ([](jsc:assembly_screen)), e coloque a placa em um slot de expansão livre. Só fique de olho na fonte de alimentação: cada placa consome um pouco de energia dela, e a tabela das placas de expansão mostra quanto ([](jsc:expansion_cards)).

É a placa que decide o tamanho da sua automação. Dela dependem duas coisas: quantas Interfaces de Crafting o computador consegue comandar ([](jsc:crafting_interfaces)) e quantas receitas de crafting table cabem na memória. Essas receitas ficam gravadas na própria placa, então, se você passar a placa para outro computador, elas vão junto. Já as receitas das suas máquinas não ficam na placa, elas ficam nas Interfaces de Crafting.

> [!DEFINE] ROM
> A memória da Placa de Crafting, onde ficam as receitas de crafting table. Ela faz parte da placa, por isso as receitas vão junto quando a placa muda de computador.

Table: O que cada placa oferece, por era

| Era | Interfaces que ela comanda | Receitas que cabem na ROM |
| --- | --- | --- |
| Vintage | 2 | 2 |
| Legacy | 4 | 4 |
| Transition | 5 | 5 |
| Standard | 6 | 6 |
| Advanced | 8 | 8 |

Os dois números são iguais em toda era, mas são dois limites separados: uma placa com a ROM cheia continua comandando todas as interfaces dela.

Se uma placa for pouco, coloque outra. As placas de um mesmo computador se somam, tanto nas interfaces quanto nas receitas. Só lembre que um computador desligado não comanda interface nenhuma.

## Velocidade e threads

A placa também decide a velocidade do craft. A vazão dela é uma fração da capacidade do processador (CPU), então um processador mais rápido deixa a mesma placa mais rápida, e as vazões de várias placas se somam.

O quanto essa velocidade rende depende do que você está craftando. Peça de era mais nova dá mais trabalho, e a {{table}} mostra quanto pesa cada item da receita dela. Um computador com placa em todos os slots faz as peças da própria era mais ou menos no mesmo ritmo, seja qual for a era, e as das eras anteriores quase na hora. Uma coisa que não tem era pesa como a peça mais nova que entra na receita dela, e tábuas e gravetos são os que menos pesam. Para ver quantos itens por segundo o seu computador dá conta nas peças da era dele, deixe o mouse em cima da linha "CRAFT" na tela de montagem.

Table: Quanto pesa cada item de uma receita

| A peça feita é da | Cada item pesa |
| --- | --- |
| Vintage | 1 |
| Legacy | 12 |
| Transition | 250 |
| Standard | 1.000 |
| Advanced | 5.000 |
| Exa | 25.000 |

Comandar uma máquina também é trabalho, e com o mesmo peso. Por isso um computador com muitas máquinas, ou com muitos crafts, divide a velocidade dele por igual entre todos. Se eles começarem a esperar por ele, coloque mais placas, ou monte mais Computadores de Crafting.

As threads dizem quantos estágios de um mesmo craft o computador toca ao mesmo tempo, e também se somam de placa em placa.

> [!DEFINE] Estágio
> Uma parte de um craft: um padrão de crafting table ou um padrão de máquina, repetido quantas vezes o craft precisar.

Table: As Placas de Crafting

| Placa | Era | Vazão | Threads |
| --- | --- | --- | --- |
| Placa de Crafting Forge Logic ISA | Vintage | 0,02x CPU | 1 |
| Placa de Crafting Forge Logic PCI | Legacy | 0,03x CPU | 2 |
| Placa de Crafting Forge Logic | Transition | 0,05x CPU | 2 |
| Placa de Crafting Forge Logic T3 | Transition | 0,10x CPU | 4 |
| Placa de Crafting Forge Logic PCI-e 3.0 | Standard | 0,15x CPU | 6 |
| Placa de Crafting Forge Logic T4 | Advanced | 0,20x CPU | 8 |

Cada placa encaixa no slot do barramento dela: ISA em ISA, PCI Express em qualquer slot PCI Express, e um slot mais antigo não deixa a placa mais lenta. A placa PCI também entra em placas-mãe AGP ou PCI Express, porque as placas-mãe da Legacy são desses dois tipos. Já a Exa não tem uma Placa de Crafting própria, então o Computador de Crafting Exa usa a da Advanced.

Para conferir tudo isso no jogo, passe o mouse por cima da placa e leia a dica dela, linha por linha.

A {{table}} explica a dica de uma placa.

```table
{"caption": "A dica de uma placa", "heads": ["Linha da dica", "O que ela diz"], "rows": [[{"words": "Acelerador de crafting (FPGA)"}, {"words": "O tipo da placa: um acelerador de crafting, feito em cima de um FPGA, um chip que se programa depois de pronto."}], [{"words": "Threads  -  N threads"}, {"words": "Quantos estágios a placa toca ao mesmo tempo."}], [{"words": "Vazão  -  Nx CPU"}, {"words": "A velocidade da placa, como fração da capacidade do processador (CPU) do computador."}], [{"words": "Comanda N Interfaces de Crafting"}, {"words": "Quantas interfaces a placa comanda."}], [{"words": "ROM  -  N de M receitas de crafting table"}, {"words": "Quantas receitas de crafting table já estão na placa, e quantas cabem nela."}], [{"words": "Linhas de receita, depois \"e mais N\""}, {"words": "Os nomes de até 8 receitas de crafting table, e quantas ficaram de fora da lista."}], [{"words": "A última linha, como em T3  -  110 W  -  PCI-e 3.0"}, {"words": "O tier da placa, quanto ela puxa da fonte de alimentação e o slot em que ela entra."}]]}
```

## Colocando receitas na placa

Para colocar uma receita de crafting table na placa, use o botão Carregar do Estúdio de Patterns ou o Gerenciador de Crafting ([](jsc:pattern_studio), [](jsc:crafting_manager)). Ela vai para a primeira placa com espaço, a partir do primeiro slot, a não ser que você escolha a placa no Gerenciador de Crafting. E o computador não carrega duas vezes uma receita que ele já tem.

## Como fazer

A bancada de cada era monta as placas dela e as das eras anteriores ([](jsc:electronics_workbench)). Aqui está a receita de cada placa, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:crafting_card_isa
```

```recipes
type: jsc:legacy_electronics
making: jsc:crafting_card_pci
```

```recipes
type: jsc:transition_electronics
making: jsc:crafting_card_t2
```

```recipes
type: jsc:transition_electronics
making: jsc:crafting_card_t3
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_card_pcie3
```

```recipes
type: jsc:advanced_electronics
making: jsc:crafting_card_t4
```

## Se algo der errado

> [!PROBLEM] O Computador de Crafting não crafta nada.
> Ou ele está sem Placa de Crafting, ou está desligado. Coloque uma placa nele e ligue o computador.

> [!PROBLEM] Uma receita de crafting table sumiu do computador.
> Ela foi embora com a placa em que estava gravada. Traga a placa de volta, ou carregue a receita de novo.

> [!PROBLEM] A tela diz "Somente um Computador de Crafting carrega receitas".
> Você apertou Carregar no Estúdio de Patterns de outro tipo de computador. Salve o padrão ou grave em uma mídia, e carregue no Computador de Crafting.

> [!PROBLEM] A tela diz "É necessária uma Placa de Crafting".
> Coloque uma placa no Computador de Crafting primeiro.

> [!PROBLEM] A tela diz "Não carregado: uma placa já o guarda, ou a ROM de todas as placas está cheia".
> Se alguma placa já tem a receita, não precisa fazer nada. Se todas as ROMs estão cheias, coloque mais uma placa, ou remova uma receita no Gerenciador de Crafting.

> [!SEE] jsc:crafting_computers, jsc:crafting_manager, jsc:crafting_interfaces
