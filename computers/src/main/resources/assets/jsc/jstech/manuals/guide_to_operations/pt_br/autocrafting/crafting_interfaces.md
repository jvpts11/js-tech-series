---
section: autocrafting
order: 145
icon: jsc:crafting_interface
shows: [jsc:crafting_interface]
covers_family: jsc:crafting_interfaces
---
# Interfaces de Crafting e a linha da máquina

A Interface de Crafting é a peça que deixa a rede usar uma máquina no seu lugar. Ela fica no Cabo de Crafting, encostada na máquina, guarda os padrões dela e coloca os ingredientes lá dentro quando um craft precisa. Serve para uma fornalha, um forno ou a máquina de qualquer outro mod, contanto que ela deixe itens, fluidos ou químicos entrarem e saírem.

Junto com as peças que vão em volta, ela forma a linha da máquina, que você monta no Cabo de Crafting: a interface abastece a máquina, o Barramento de Recepção de Crafting recolhe o que ela faz, e os Roteadores de Entrada de Crafting ajudam quando a máquina tem várias faces de entrada ([](jsc:input_routers_and_receiving_buses)).

> [!DEFINE] Roteador de Entrada de Crafting
> A peça que fica no cabo de uma interface, encostada em uma face de entrada da máquina, e leva até ali o que aquela face aceita.

1. Passar o Cabo de Crafting do Computador de Crafting até a máquina.
2. Colocar uma Interface de Crafting no cabo, encostada na máquina.
3. Colocar um Barramento de Recepção de Crafting no cabo, encostado na saída da máquina.
4. Carregar o padrão da máquina na interface, pelo Gerenciador de Crafting ([](jsc:crafting_manager)).
5. Olhar a lâmpada no alto da janela da interface: acesa, ela diz que um Computador de Crafting comanda a interface, e a linha está pronta.

A {{table}} mostra quantos padrões cabem em cada interface.

Table: Quantos padrões cabem em uma interface

| Era | Arquivos de padrão |
| --- | --- |
| Vintage | 3 |
| Legacy | 6 |
| Transition | 8 |
| Standard | 9 |
| Advanced | 12 |
| Exa | 16 |

O Cabo de Crafting aceita interfaces de qualquer era.

## Colocando a interface

Com a interface na mão, clique com o botão direito no Cabo de Crafting, na face que encosta na máquina, ou clique direto na máquina: a interface vai para o cabo ao lado dela, já virada para o lado certo. As peças de crafting só se instalam em Cabo de Crafting, e cada face do cabo aceita uma peça só.

Se você tirar uma interface do cabo, os padrões, o nome e as configurações ficam guardados no item, e voltam a valer quando você colocar ela em outro lugar. Só o Barramento de Recepção de Crafting que você tiver vinculado a ela à mão precisa ser vinculado de novo.

Uma máquina de vários blocos conta como uma máquina só. Encoste a interface, ou os roteadores dela, nas entradas da máquina, e o Barramento de Recepção de Crafting na saída ([](jsc:building_chain_machines)).

## Um cabo só dela

Tem máquina que recebe um ingrediente por uma face e outro por outra. Nesse caso, a interface alimenta a máquina por um cabo próprio, com um Roteador de Entrada de Crafting encostado em cada face de entrada.

Para dar esse cabo a ela, coloque a interface em uma face por onde o Cabo de Crafting continua. Ela corta o fio ali, e o cabo que vem depois passa a ser só dela. Onde os dois cabos puderem se encostar, pinte o principal de uma cor e o da interface de outra, porque um fio sem cor se junta com qualquer cor ([](jsc:data_cable_colours)). Cada interface precisa do próprio cabo, todos os roteadores dela têm que estar na mesma máquina, e ela segue esse cabo por até 128 blocos.

## Uma receita ou várias

A interface pode trabalhar uma receita por vez ou vários jobs ao mesmo tempo, e quem decide é o modo dela.

A {{table}} mostra os modos de uma interface.

Table: Os modos de uma interface

| Modo | O que ele faz |
| --- | --- |
| EXCLUSIVA | Uma receita por vez nessa máquina, como os roteadores precisam. Jobs do mesmo padrão rodam juntos. |
| NÃO EXCLUSIVA | Vários jobs ao mesmo tempo, até de receitas diferentes, enquanto a máquina aceitar. |

Quase nunca você precisa mexer nisso. Se você não escolher nada, a interface é EXCLUSIVA quando alimenta por roteadores ou quando está encostada em uma máquina desta série, porque ali os ingredientes de duas receitas se misturariam. Encostada em qualquer outra máquina, como uma fornalha, ela é NÃO EXCLUSIVA. E duas interfaces na mesma máquina se revezam.

MÁX. JOBS limita quantos jobs a interface roda ao mesmo tempo, de 0 a 64. Em Auto (0), ela pega quantos a máquina aceitar. Uma interface pausada não pega jobs novos. Você também pode dar um nome a ela, de até 32 caracteres.

O mesmo padrão pode estar nas interfaces de várias máquinas. Aí o craft divide aquela etapa entre elas, uma parte para cada, até onde as threads do computador permitirem. Com dois fornos com a mesma receita, por exemplo, cada um queima metade da pedra.

## Quem comanda a interface

Uma interface só trabalha enquanto um Computador de Crafting comanda ela, e para isso ele precisa ter uma Placa de Crafting. As placas pegam as interfaces na ordem em que o cabo chega nelas, e cada placa comanda uma quantidade ([](jsc:crafting_cards)). As que sobram ficam esperando, sem computador nenhum, até você colocar mais uma placa. A dica da lâmpada diz em qual caso ela está: "Comandada por um Computador de Crafting" ou "Comandada por nenhum Computador de Crafting".

## A janela da interface

Clique com o botão direito na interface para abrir a janela dela. São três abas: CONFIGURAR, ATIVIDADE e SOFTWARE. Em ATIVIDADE fica o histórico dos jobs. SOFTWARE mostra como os programas acham a interface, e o que eles mudarem também aparece marcado em CONFIGURAR.

A {{table}} mostra as linhas da aba CONFIGURAR.

Table: As linhas da aba CONFIGURAR

| Linha | O que você faz ali |
| --- | --- |
| NOME | Digitar o nome da interface. É por ele que os programas acham ela. |
| PADRÕES | Ver quantos padrões ela tem e quantos cabem. Clique em um para ver as entradas dele. Para colocar ou mover, use o Gerenciador de Crafting. |
| ENTRADAS DE, e o padrão | Ver cada entrada do padrão em que você clicou. Se a interface alimenta por roteadores, clique no roteador ao lado da entrada para passar para o próximo do cabo, e use o botão direito para voltar ao que o filtro escolhe. |
| MODO | Escolher EXCLUSIVA ou NÃO EXCLUSIVA. |
| ALIMENTA | Ver qual máquina ela alimenta, encostada nela ou pelo próprio cabo. |
| RECEBIMENTO | Ver qual Barramento de Recepção de Crafting recolhe as saídas da máquina, vinculado sozinho ou à mão. |
| ESTADO | Escolher EM EXECUÇÃO ou PAUSADA. |
| MÁX. JOBS | Mudar, nos botões de menos e de mais, quantos jobs rodam ao mesmo tempo. Auto pega quantos a máquina aceitar. |
| AGORA | Ver o que a interface está fazendo neste momento. |

Se alguma coisa impede a interface de trabalhar, ela aparece em uma caixa vermelha na aba CONFIGURAR. O fim desta página explica como resolver cada uma.

A {{table}} mostra o que aparece no histórico de jobs.

Table: O histórico de jobs de uma interface

| Linha do histórico | O que ela quer dizer |
| --- | --- |
| Nenhum job ainda. | A interface ainda não rodou nenhum job. |
| 3 de 8 feitos | Quantas unidades a máquina já fez, do total que aquele job pede. Os números aqui são só um exemplo. |
| a máquina não deu nenhuma das saídas esperadas | O job acabou sem nenhuma das saídas do padrão. |
| saídas inesperadas, enviadas para a rede | A máquina soltou coisas que não estão no padrão, e elas foram para a rede. |
| esvaziando: a receita muda | A interface está esperando as saídas que faltam antes de colocar outra receita. |

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_crafting_interface
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_crafting_interface
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_crafting_interface
```

```recipes
type: jsc:standard_electronics
making: jsc:crafting_interface
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_crafting_interface
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_crafting_interface
```

## Se algo der errado

> [!PROBLEM] A máquina nunca recebe nada.
> Nenhum Computador de Crafting comanda a interface. Coloque ela no cabo de um, ligue o computador, ou dê mais uma placa a ele.

> [!PROBLEM] A interface coloca os ingredientes errados na máquina.
> Tem um padrão de outra máquina guardado nela. A interface manda para a máquina dela tudo o que estiver ali, então mova esse padrão para a interface certa, no Gerenciador de Crafting.

> [!PROBLEM] O que a máquina faz nunca volta.
> Coloque um Barramento de Recepção de Crafting encostado na saída da máquina.

> [!PROBLEM] Em cima da hotbar aparece "As peças de crafting se instalam em cabos de crafting".
> Você clicou em um cabo de dados. Coloque Cabo de Crafting ao lado da máquina, e a peça nele.

> [!PROBLEM] Em cima da hotbar aparece "As peças se instalam num cabo: coloque um ao lado do bloco e depois clique no cabo ou no bloco".
> Coloque primeiro um Cabo de Crafting ao lado da máquina, e depois clique com a peça no cabo ou na máquina.

> [!PROBLEM] Em cima da hotbar aparece "Todas as faces do cabo ali já têm uma peça ou um fio atravessando".
> Tire uma peça desse cabo, ou coloque outro bloco de Cabo de Crafting em outra face da máquina.

> [!PROBLEM] A tela diz "Não alimenta nada: coloque-a encostada em uma máquina, ou leve o próprio cabo até roteadores."
> Mude a interface para uma face que encoste na máquina, ou passe um cabo próprio, com um Roteador de Entrada de Crafting em cada face de entrada.

> [!PROBLEM] A tela diz que o cabo da interface chega à rede de crafting em um lugar, e mostra qual.
> O cabo próprio dela está encostando no cabo principal ali. Pinte cada um de uma cor, ou afaste os dois.

> [!PROBLEM] A tela diz "Outra interface está no cabo dela: cada interface precisa de um cabo próprio."
> Passe um cabo separado para cada interface, com cores diferentes para eles não se juntarem.

> [!PROBLEM] A tela diz "Os roteadores dela encaram mais de uma máquina: todos precisam alimentar uma só."
> Mude os roteadores de lugar até todos os do cabo dela estarem na mesma máquina.

> [!PROBLEM] A tela diz "O próprio cabo não tem roteadores: coloque um em cada face de entrada da máquina."
> Coloque um Roteador de Entrada de Crafting no cabo próprio da interface, encostado em cada face de entrada da máquina ([](jsc:input_routers_and_receiving_buses)).

> [!PROBLEM] A tela diz "Nenhum Computador de Crafting neste cabo de crafting: nada a comanda."
> Leve o Cabo de Crafting até encostar em um Computador de Crafting.

> [!PROBLEM] A tela diz "Não comandada: as Placas de Crafting deste cabo não comandam mais interfaces. Outra placa comanda mais."
> Coloque mais uma Placa de Crafting no Computador de Crafting, ou mude a interface para o cabo de outro ([](jsc:crafting_cards)).

> [!PROBLEM] A tela diz "Nenhum Barramento de Recepção recolhe as saídas da sua máquina: coloque um na saída da máquina."
> Coloque um Barramento de Recepção de Crafting no Cabo de Crafting, encostado na saída da máquina.

> [!SEE] jsc:input_routers_and_receiving_buses, jsc:crafting_manager, jsc:patterns, jsc:data_cables, jsc:crafting_cards
