---
section: autocrafting
order: 145
icon: jsc:crafting_interface
shows: [jsc:crafting_interface]
covers_family: jsc:crafting_interfaces
---
# Interfaces de Fabricação e a linha de máquina

Uma linha de máquina é como a rede roda uma máquina. Você a monta no Cabo de Fabricação, e ela tem três partes: a Interface de Fabricação, os Roteadores de Entrada de Fabricação e o Barramento de Recepção de Fabricação.

> [!DEFINE] Roteador de Entrada de Fabricação
> Uma peça de cabo que fica no cabo de uma interface, encostada em uma face de entrada de uma máquina, e leva as entradas que essa face aceita.

A Interface de Fabricação fica no cabo, encostada na máquina. Ela guarda os padrões dessa máquina, e alimenta a máquina diretamente quando está encostada nela. Ela também pode alimentar a máquina por um cabo próprio, com cor diferente do principal.

Para colocá-la, segure a interface e clique com o botão direito no Cabo de Fabricação, na face encostada na máquina, ou clique com o botão direito na própria máquina: a interface então se instala no cabo ao lado da máquina, voltada para ela. Uma peça de fabricação só se instala em Cabo de Fabricação, e uma face que já tem uma peça não aceita outra.

Para um cabo próprio, coloque a interface em uma face do cabo de fabricação por onde o cabo continua. A interface corta o fio ali, e o cabo de fabricação depois dela passa a ser dela. Tinja o seu trecho principal e o trecho próprio da interface com duas cores diferentes onde quer que possam se encostar, porque um fio sem cor se junta a todas as cores ([](jsc:data_cable_colours)). Cada interface precisa de um cabo próprio, os roteadores dela precisam encarar uma só máquina, e a interface segue o próprio cabo por até 128 blocos de cabo.

Uma máquina de vários blocos, formada pela sua estrutura, conta como uma só máquina: coloque a interface ou os roteadores dela encostados nas entradas da máquina, e o Barramento de Recepção de Fabricação encostado na saída dela ([](jsc:building_chain_machines)).

A {{table}} mostra os arquivos de padrão que uma interface guarda.

Table: Arquivos de padrão que uma interface guarda

| Era | Arquivos de padrão que ela guarda |
| --- | --- |
| Vintage | 3 |
| Legacy | 6 |
| Transition | 8 |
| Standard | 9 |
| Advanced | 12 |
| Exa | 16 |

Para uma máquina que recebe entradas em mais de uma face, um Roteador de Entrada de Fabricação fica encostado em cada face de entrada, no cabo próprio da interface ([](jsc:input_routers_and_receiving_buses)). O Barramento de Recepção de Fabricação fica encostado na saída da máquina: ele recolhe o que sai e o credita à fabricação que alimentou a máquina.

1. Passe Cabo de Fabricação do Computador de Fabricação até a máquina.
2. Coloque uma Interface de Fabricação no cabo, encostada na máquina.
3. Para uma máquina com várias faces de entrada, coloque um Roteador de Entrada de Fabricação encostado em cada uma.
4. Coloque um Barramento de Recepção de Fabricação encostado na saída da máquina.
5. Carregue o padrão da máquina na interface, pelo Gerenciador de Fabricação ([](jsc:crafting_manager)).

Uma interface trabalha uma receita por vez, ou várias tarefas ao mesmo tempo. O modo dela decide qual.

A {{table}} mostra os modos de uma interface.

Table: Os modos de uma interface

| Modo | O que faz |
| --- | --- |
| EXCLUSIVA | Uma receita por vez nesta máquina, como os seus roteadores precisam; tarefas do mesmo padrão rodam juntas. |
| NÃO EXCLUSIVA | Várias tarefas ao mesmo tempo, com receitas diferentes também, desde que a máquina aceite. |

Enquanto você não escolhe um modo, uma interface que alimenta por roteadores é EXCLUSIVA, porque as entradas de duas receitas se misturariam ali, e uma interface encostada na máquina é NÃO EXCLUSIVA. Duas interfaces encostadas em uma mesma máquina se revezam nela.

MÁX. JOBS define quantas tarefas a interface roda ao mesmo tempo, de 0 a 64 tarefas. Auto (0) faz a interface aceitar quantas tarefas a máquina aceitar. Uma interface pausada não aceita nova tarefa. Você também dá um nome à interface, com até 32 caracteres.

O mesmo padrão pode ficar nas interfaces de várias máquinas. Uma fabricação então divide essa etapa entre essas máquinas, uma parte para cada, até onde vão as threads do seu computador. Dois fornos com a mesma receita queimam cada um metade da pedra.

Uma interface é comandada quando um Computador de Fabricação comanda o cabo em que ela está. Uma placa comanda as interfaces do seu cabo na ordem do cabo.

Interfaces além do que as placas conseguem comandar esperam, sem nenhum computador comandá-las, até que outra placa seja colocada. A tela mostra "Comandada por um Computador de Fabricação" ou "Comandada por nenhum Computador de Fabricação".

A {{table}} mostra o log de tarefas de uma interface.

Table: O log de tarefas de uma interface

| Linha no log | O que significa |
| --- | --- |
| Nenhuma tarefa ainda. | A interface não rodou nenhuma tarefa. |
| 3 de 8 feitos | Quantas peças da saída de uma tarefa a máquina já fabricou, de quantas ela precisa fabricar; os números mostrados são um exemplo. |
| a máquina não deu nenhuma das saídas esperadas | A tarefa terminou sem nenhuma das saídas que o padrão lista. |
| saídas inesperadas, enviadas para a rede | A máquina fez saídas que o padrão não lista, e elas foram para a rede. |
| esvaziando: a receita muda | A interface espera as saídas ainda devidas antes de uma nova receita entrar. |

## A janela da interface

Clique com o botão direito na interface para abrir a janela dela. Ela tem três abas: CONFIGURAR, ATIVIDADE e SOFTWARE. A lâmpada no alto fica acesa enquanto um Computador de Fabricação comanda a interface, e a dica dela diz qual dos dois casos é. ATIVIDADE guarda o log de tarefas acima. SOFTWARE mostra como os programas chegam à interface, e o que eles ajustam também fica marcado em CONFIGURAR.

A {{table}} mostra as linhas da aba CONFIGURAR.

Table: As linhas da aba CONFIGURAR

| Linha | O que você faz ali |
| --- | --- |
| NOME | Digite o nome da interface. O software encontra a interface por ele. |
| PADRÕES | Os arquivos de padrão que ela guarda, de quantos ela consegue guardar. Clique em um para ver as entradas dele. Você os coloca e move no Gerenciador de Fabricação. |
| ENTRADAS DE, depois o padrão | Cada entrada do padrão em que você clicou. Quando a interface alimenta por roteadores, clique no roteador ao lado de uma entrada para o próximo roteador do cabo, e clique com o botão direito para o que o filtro escolhe. |
| MODO | Clique em EXCLUSIVA ou NÃO EXCLUSIVA. |
| ALIMENTA | A máquina que ela alimenta, diretamente, encostada nela, ou pelo próprio cabo. |
| RECEBIMENTO | O Barramento de Recepção de Fabricação que recolhe as saídas da máquina, vinculado sozinho ou à mão. |
| ESTADO | Clique em EM EXECUÇÃO ou PAUSADA. |
| MÁX. JOBS | Os botões de menos e de mais definem quantas tarefas rodam ao mesmo tempo. Auto aceita quantas a máquina aceitar. |
| AGORA | O que a interface está fazendo agora. |

O que impede a interface de trabalhar aparece em caixas vermelhas na aba CONFIGURAR. Os problemas abaixo dizem como corrigir cada um.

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

> [!PROBLEM] Uma máquina nunca recebe itens.
> Coloque a interface em um cabo que um Computador de Fabricação comanda, ligue o computador, ou dê a ele outra placa.

> [!PROBLEM] A saída nunca volta.
> Coloque um Barramento de Recepção de Fabricação encostado na saída da máquina.

> [!PROBLEM] A barra de ação diz "As peças de fabricação se instalam em cabos de fabricação".
> Você clicou em um cabo de dados. Passe Cabo de Fabricação ao lado da máquina, e coloque a peça nele.

> [!PROBLEM] A barra de ação diz "As peças se instalam num cabo: coloque um ao lado do bloco e depois clique no cabo ou no bloco".
> Passe Cabo de Fabricação ao lado da máquina primeiro, e depois clique no cabo ou na máquina com a peça.

> [!PROBLEM] A barra de ação diz "Todas as faces do cabo ali já têm uma peça ou um fio atravessando".
> Tire uma peça desse cabo, ou passe outro bloco de Cabo de Fabricação encostado em outra face da máquina.

> [!PROBLEM] A tela diz "Não alimenta nada: coloque-a encostada em uma máquina, ou leve o próprio cabo até roteadores."
> Mude a interface para uma face encostada na máquina, ou passe o cabo próprio dela com um Roteador de Entrada de Fabricação encostado em cada face de entrada da máquina.

> [!PROBLEM] A tela diz que o cabo da interface chega à rede de fabricação em um lugar, e mostra esse lugar.
> O cabo próprio dela encosta no cabo de fabricação principal ali. Tinja os dois trechos, cada um com a sua cor, ou afaste-os.

> [!PROBLEM] A tela diz "Outra interface está no cabo dela: cada interface precisa de um cabo próprio."
> Dê a cada interface um trecho de cabo separado, mantido à parte dos outros pela cor.

> [!PROBLEM] A tela diz "Os roteadores dela encaram mais de uma máquina: todos precisam alimentar uma só."
> Mude os roteadores de lugar para que todos os roteadores do cabo próprio da interface encarem a mesma máquina.

> [!PROBLEM] A tela diz "O próprio cabo não tem roteadores: coloque um em cada face de entrada da máquina."
> Coloque um Roteador de Entrada de Fabricação no cabo próprio da interface, encostado em cada face de entrada da máquina ([](jsc:input_routers_and_receiving_buses)).

> [!PROBLEM] A tela diz "Nenhum Computador de Fabricação neste cabo de fabricação: nada a comanda."
> Passe o cabo de fabricação de modo que ele encoste em um Computador de Fabricação.

> [!PROBLEM] A tela diz "Não comandada: as Placas de Fabricação deste cabo não comandam mais interfaces. Outra placa comanda mais."
> Coloque outra Placa de Fabricação no Computador de Fabricação, ou mude a interface para o cabo de outro Computador de Fabricação ([](jsc:crafting_cards)).

> [!PROBLEM] A tela diz "Nenhum Barramento de Recepção recolhe as saídas da sua máquina: coloque um na saída da máquina."
> Coloque um Barramento de Recepção de Fabricação encostado na saída da máquina, no cabo de fabricação.

> [!SEE] jsc:input_routers_and_receiving_buses, jsc:crafting_manager, jsc:patterns, jsc:data_cables, jsc:crafting_cards
