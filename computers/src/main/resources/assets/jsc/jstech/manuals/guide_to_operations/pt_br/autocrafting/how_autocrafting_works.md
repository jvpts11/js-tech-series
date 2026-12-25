---
section: autocrafting
order: 140
icon: jsc:crafting_cable
covers: [jsc:crafting_cable]
---
# Como o autocrafting funciona

Imagine que você quer 512 pistões. Em vez de ficar na frente da crafting table, você pede para a rede. Ela olha o que tem guardado, calcula quantas tábuas, quanto pedregulho, ferro e redstone vão ser gastos, descobre o que precisa ser feito antes, escolhe as máquinas e a ordem, faz tudo sozinha e guarda os pistões prontos no armazenamento. Isso é o autocrafting.

Só que a rede não adivinha receita nenhuma, é você que ensina. Uma receita que ela conhece se chama padrão, e existem três tipos: o de crafting table, que é a grade 3x3 de sempre com o resultado; o de máquina, que diz o que entra em uma máquina e o que sai dela; e o de múltiplos estágios, que junta passos dos dois tipos em uma ordem ([](jsc:patterns)).

> [!DEFINE] Autocrafting
> A rede craftando sozinha o que falta, com as receitas que ela conhece e com o que ela tem guardado.

> [!DEFINE] Padrão
> Uma receita que a rede conhece: uma grade de crafting table, as entradas e saídas de uma máquina, ou várias dessas em ordem.

## O que você precisa ter

Quem faz os crafts é o Computador de Crafting ([](jsc:crafting_computers)), e ele só crafta com uma Placa de Crafting dentro ([](jsc:crafting_cards)). Você também vai precisar de dois programas: o Estúdio de Patterns, para escrever os padrões, e o Gerenciador de Crafting, para carregar e organizar eles ([](jsc:pattern_studio), [](jsc:crafting_manager)). Os dois são da Autodeck e não vêm com nenhum sistema: os discos aparecem em construções abandonadas, o Programador vende, e dá para instalar pelo nome se o Mirror da sua rede tiver eles ([](jsc:programs)).

Para receitas de crafting table, isso já basta. Já para usar as receitas das suas máquinas, você também passa o Cabo de Crafting do computador até elas, e coloca nele as peças que abastecem cada máquina e recolhem o que ela faz.

```scene
{"balloons": [{"detail": "É ele que faz os crafts, e é nele que fica a Placa de Crafting.", "number": 1, "part": {"x": 0, "y": 0, "z": 1}, "text": "O Computador de Crafting"}, {"number": 2, "part": {"x": 2, "y": 0, "z": 1}, "text": "O Cabo de Crafting"}, {"detail": "Guarda os padrões da máquina e abastece ela.", "number": 3, "part": {"box": [6, 1, 1, 16, 15, 15], "x": 3, "y": 0, "z": 1}, "text": "A Interface de Crafting"}, {"detail": "Se a máquina tem várias faces de entrada, coloque um em cada uma.", "number": 4, "part": {"box": [1, 1, 6, 15, 15, 16], "x": 4, "y": 0, "z": 0}, "text": "O Roteador de Entrada de Crafting"}, {"detail": "Fica encostado na saída da máquina.", "number": 5, "part": {"box": [1, 1, 0, 15, 15, 10], "x": 4, "y": 0, "z": 2}, "text": "O Barramento de Recepção de Crafting"}, {"number": 6, "part": {"x": 4, "y": 0, "z": 1}, "text": "A máquina"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_1155\",count:1},{Slot:1,id:\"jsc:cpu_integra_celer_g530\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:crafting_card_pcie3\",count:1},{Slot:10,id:\"jsc:psu_850g\",count:1},{Slot:11,id:\"jsc:disk_ssd_500g\",count:1}]}}", "state": "jsc:crafting_computer[facing=south]", "x": 0, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,4144,0,0,0]}", "state": "jscore:cable", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,48,0,0,0]}", "state": "jscore:cable", "x": 2, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,28,0,0,0],Parts:[{Face:5b,Type:\"jsc:crafting_interface\",Data:{}}]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,40,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,36,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 2}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,16,0,0,0],Parts:[{Face:3b,Type:\"jsc:crafting_input_router\",Data:{}}]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 0}, {"data": "{Wires:[{cable:\"jsc:crafting_cable\"}],Links:[I;0,0,0,0,0,16,0,0,0],Parts:[{Face:2b,Type:\"jsc:receiving_bus\",Data:{}}]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 2}, {"state": "minecraft:furnace[facing=south]", "x": 4, "y": 0, "z": 1}], "caption": "A linha completa: um Computador de Crafting, o Cabo de Crafting e uma fornalha com as peças que abastecem ela e recolhem o que ela faz. Arraste para ver a parte de trás.", "height": 130, "view": {"zoom": 1.35}}
```

> [!DEFINE] Cabo de Crafting
> O cabo que liga o Computador de Crafting às máquinas que ele abastece, e onde ficam as peças de crafting.

> [!DEFINE] Placa de Crafting
> A placa que vai em um slot de expansão do Computador de Crafting, e que decide quantas interfaces ele comanda e quantas receitas ele guarda.

> [!DEFINE] Interface de Crafting
> A peça de cabo que fica encostada em uma máquina, guarda os padrões dela e abastece ela ([](jsc:crafting_interfaces)).

> [!DEFINE] Barramento de Recepção de Crafting
> A peça de cabo que fica encostada na saída de uma máquina e recolhe o que ela fez para um craft.

A máquina pode ser de qualquer mod: se ela deixa itens, fluidos ou químicos entrarem e saírem por cabos e canos, a rede consegue usar.

## O que acontece quando você pede

A {{table}} mostra o caminho de um craft, do pedido até o item pronto.

Table: As etapas de um craft

| Etapa | O que acontece |
| --- | --- |
| O pedido | O Mainframe só começa um craft se estiver ligado e com um sistema operacional. |
| O plano | A rede calcula o plano, e o craft espera até ele ficar pronto. |
| O computador | O plano vai para um Computador de Crafting que esteja ligado e tenha uma Placa de Crafting. |
| Um de cada vez | Cada Computador de Crafting faz um craft por vez, a não ser que a rede tenha um Supercomputador: aí todos os Computadores de Crafting trabalham juntos no mesmo craft, cada um numa etapa. |
| As receitas de crafting table | O próprio Computador de Crafting faz, com as receitas das placas dele. |
| As máquinas | As etapas de máquina rodam nas Interfaces de Crafting que o computador comanda. |
| A saída | O que a máquina faz volta para a rede pelo Barramento de Recepção de Crafting vinculado à interface dela. |

## Montando o seu autocrafting

1. Conferir se a rede tem um Mainframe ligado e com um sistema operacional ([](jsc:mainframes)).
2. Montar um Computador de Crafting. Clique com o botão direito no gabinete para abrir a tela de montagem, e coloque uma Placa de Crafting em um slot de expansão ([](jsc:assembly_screen)).
3. Ligar a traseira dele a um roteador da rede, com o cabo de acesso da era dele, como você faz com um Computador Pessoal ([](jsc:first_network)). Leve energia até ele, também do mesmo jeito, e ligue o computador.
4. Instalar nele um sistema com janelas, e depois o Estúdio de Patterns e o Gerenciador de Crafting.
5. Passar o Cabo de Crafting do computador até as suas máquinas. O Computador de Crafting aceita esse cabo em qualquer face, e o fio dele tem uma faixa só dele, então pode dividir o bloco com o seu cabo de dados ([](jsc:data_cable_colours)).
6. Colocar nesse cabo uma Interface de Crafting encostada em cada máquina, e um Barramento de Recepção de Crafting encostado na saída dela ([](jsc:crafting_interfaces)).
7. Escrever os padrões no Estúdio de Patterns e carregar eles no Computador de Crafting.
8. Abrir a janela Rede e olhar a aba Crafting ([](jsc:network_interactor)). Se o que os seus padrões fazem aparece lá, a rede já aprendeu, e é só pedir ([](jsc:asking_for_a_craft)).

Você também pode escrever um padrão em outro computador e levar até o Computador de Crafting em um disquete, em um disco ou em um pen drive. Quem grava a mídia é o Codificador de Padrões ([](jsc:pattern_encoders)).

## Até onde o cabo vai

Vários Computadores de Crafting podem encostar no mesmo cabo. Nesse caso, as placas deles dividem as interfaces do cabo entre si, na ordem em que o cabo chega nelas. Um Repetidor leva o Cabo de Crafting adiante, como faz com os cabos de dados. Mas tem um limite: os computadores seguem o cabo por até 1.024 blocos, e as máquinas depois disso ficam fora do alcance deles.

O Cabo de Crafting é um só para todas as eras, e as Bancadas de Eletrônica fazem ele, da Vintage em diante ([](jsc:electronics_workbench)).

```recipes
type: jsc:vintage_electronics
making: jsc:crafting_cable
```

## Se algo der errado

> [!PROBLEM] O craft falha com "nada na rede sabe fazer", e depois o nome do item.
> A rede não tem nenhum padrão que faça esse item. Escreva um e carregue em uma placa ou em uma interface ([](jsc:patterns)).

> [!PROBLEM] Nenhum craft começa.
> O Mainframe precisa estar ligado e com sistema operacional, e a rede precisa de um Computador de Crafting ligado, com uma Placa de Crafting dentro ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] Você carregou o padrão, mas o item não aparece na aba Crafting da janela Rede.
> A rede só conhece os padrões dos Computadores de Crafting que estão nela e ligados. Ligue o computador e confira o cabo dele até o roteador.

> [!PROBLEM] As máquinas do fim do Cabo de Crafting nunca trabalham.
> Os computadores seguem o cabo por até 1.024 blocos. Encurte o caminho, deixando essas máquinas e o Computador de Crafting mais perto um do outro.

> [!SEE] jsc:crafting_computers, jsc:crafting_interfaces, jsc:pattern_encoders, jsc:asking_for_a_craft
