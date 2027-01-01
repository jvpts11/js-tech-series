---
section: fab
order: 45
icon: jsc:prebuilder_robot_arm
covers: [jsc:prebuilder_case_lift, jsc:prebuilder_robot_arm, jsc:prebuilder_parts_tray, jsc:preinstaller_cradle, jsc:preinstaller_console, jsc:preinstaller_disk_dock, jsc:preinstaller_board_fixture, jsc:prebuilder_terminal, jsc:preinstaller_terminal]
---
# A Pré-Montadora e a Pré-Instaladora

Estas duas máquinas entregam computadores inteiros, prontos para colocar no chão e ligar, para você ou para o autocrafting da rede. A Pré-Montadora junta as peças, e a Pré-Instaladora grava o que o computador vai rodar.

Sem a Pré-Montadora você vive, já que dá para montar um computador à mão. Agora, da Pré-Instaladora você vai precisar: toda placa-mãe feita na bancada ou numa Linha de Montagem Eletrônica sai sem firmware, e um computador com uma placa dessas só gira as ventoinhas e mais nada ([](jsc:firmware)). As placas que você acha ou compra já vêm com o delas.

```table
{"caption": "O tamanho de cada máquina, o tempo da etapa e o consumo", "heads": ["Máquina", "Tamanho", "Etapa", "Consumo"], "rows": [[{"words": "Pré-Montadora"}, {"words": "3 × 3 × 2"}, {"words": "13 s, e mais 2 a cada 3 peças"}, {"amount": 1000, "unit": "W"}], [{"words": "Pré-Instaladora"}, {"words": "2 × 2 × 2"}, {"amount": 10, "unit": "s"}, {"amount": 1000, "unit": "W"}]]}
```

## A Pré-Montadora

Coloque um gabinete vazio no slot marcado GABINETE, e as peças que vão nele nos outros, em qualquer ordem, até 16 pilhas. O gabinete pode ser de um computador de um bloco só, como um Computador Pessoal, de Crafting ou de Gerenciamento de Cluster, ou de um servidor de rack. Notebook ela não monta, e Mainframe e as outras máquinas de vários blocos ficam com a irmã maior dela ([](jsc:large_computer_machines)). Ela segue as mesmas regras da tela de montagem ([](jsc:assembly_screen)): começa pela placa-mãe, encaixa cada peça no lugar e entrega o computador completo.

Se sobrar peça, como um módulo de memória a mais, ela fica na máquina para o próximo computador. Já se uma peça não couber de jeito nenhum naquele gabinete, ela não monta nada e explica o motivo, tanto na tela do terminal quanto na janela.

```multiblock
id: jsc:chain/prebuilder
caption: A Pré-Montadora, montada
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:prebuilder_terminal
```

## A Pré-Instaladora

A Pré-Instaladora grava o firmware da era da placa e depois, no disco do sistema, um sistema e os programas dele, como um instalador faria ([](jsc:installing)). Você coloca as mídias de instalação nas entradas dela, até 8, e ela só lê: nenhuma se gasta. São as mesmas mídias que você usaria para instalar à mão, das que se acham nas construções abandonadas ou se compram de um Programador ([](jsc:programs)).

Ela trabalha numa coisa por vez, que vai no slot marcado ALVO. A {{table}} mostra o que ela grava em cada uma.

Table: O que a Pré-Instaladora grava

| Você coloca | Ela grava |
| --- | --- |
| Um computador com as peças | o firmware, um sistema e programas |
| Uma placa-mãe solta | o firmware dela |
| Um disco solto | um sistema e programas |
| Um servidor de rack | só o firmware: coloque os discos dele um por um, como discos soltos |
| Um notebook | nada: tire o disco dele e coloque só o disco |

Cada trabalho leva o tempo da etapa mais um segundo a cada 100 MB gravados.

```multiblock
id: jsc:chain/preinstaller
caption: A Pré-Instaladora, montada
height: 160
```

```recipes
type: minecraft:crafting
making: jsc:preinstaller_terminal
```

Encoste uma Interface de Crafting na entrada de cada uma, e o autocrafting da rede faz computadores sozinho, do minério até a área de trabalho ([](jsc:crafting_interfaces)).

## Se algo der errado

> [!PROBLEM] A Pré-Montadora não monta nada e cita uma peça.
> Essa peça não tem mais lugar no gabinete, ou as regras dele não aceitam ela. Tire a peça, ou use um gabinete e uma placa-mãe que aceitem.

> [!PROBLEM] A Pré-Instaladora diz que não há nada para gravar.
> O firmware da placa já está gravado, e nenhuma das mídias traz um sistema ou um programa que o computador não tenha.

> [!PROBLEM] A Pré-Instaladora recusa um sistema.
> Ele pede um computador de uma era mais nova, outro processador ou mais espaço no disco, ou está faltando algum dos discos de instalação dele nas entradas. E só dá para gravar um sistema por vez, então não misture as mídias de dois.

> [!PROBLEM] A Pré-Instaladora diz que um programa precisa antes de um sistema.
> Programa só entra num disco que já tem um sistema. Coloque a mídia do sistema junto com a do programa.

> [!PROBLEM] Um programa gravado num disco solto não abre, e diz o que falta no computador.
> Um disco solto não está em computador nenhum, então a Pré-Instaladora não tem a quem perguntar e grava o que você der. Quem confere é o computador em que você colocar o disco, na hora de abrir o programa. Dê a ele o processador ou a memória que a mensagem pede, ou leve o disco para um que já tenha.

> [!SEE] jsc:building_chain_machines, jsc:firmware, jsc:crafting_interfaces
