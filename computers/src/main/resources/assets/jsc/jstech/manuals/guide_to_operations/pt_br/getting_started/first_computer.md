---
section: getting_started
order: 2
icon: jsc:personal_computer
shows: [jsc:personal_computer, jsc:motherboard_atx_standard_lga1150, jsc:cpu_integra_centro_c5_4690k, jsc:ram_ddr3_8192, jsc:gpu_vertex_gtx_970, jsc:psu_650g, jsc:disk_ssd_1t, jsc:monitor, jsc:dock_station]
---
# Montando seu primeiro computador

Montar um computador é mais fácil do que parece: você coloca o gabinete, põe as peças dentro dele uma por uma, leva energia até ele e liga um monitor. O desta página é da era Standard, mas nas outras eras é tudo igual.

Você vai precisar de um gabinete com as peças dele, um cabo que traga energia, um monitor e a mídia de instalação de um sistema. No criativo, é só pegar tudo na aba J's Computers - Standard.

Coloque o Computador Pessoal no chão e clique nele: a janela que abre é o lado de dentro do gabinete, com um lugar para cada peça. Sozinho, um gabinete vazio ainda não faz nada.

## No survival

No survival há quatro jeitos de conseguir um computador e as peças dele, e dá para misturar todos:

1. Saquear uma construção abandonada: os baús e as caixas de hardware de lá guardam computadores e peças da era daquele lugar ([](jsc:abandoned_buildings)).
2. Comprar do Técnico de TI, um aldeão que vende placas já com o firmware, cabos de rede e monitores ([](jsc:computer_villagers)).
3. Montar as peças na Bancada de Eletrônica da era delas. Você começa pela bancada Vintage, e cada bancada faz a próxima ([](jsc:electronics_workbench)).
4. Fazer a partir do minério tudo o que a bancada pede, na cadeia de máquinas ([](jsc:fab_from_ore)).

> [!CAUTION] A placa-mãe que você monta na Bancada de Eletrônica sai sem firmware, e um computador feito com ela só gira as ventoinhas. Antes de usar, leve a placa até uma Pré-Instaladora ([](jsc:computer_making_machines)). Já as placas achadas ou compradas vêm com o firmware gravado.

## Como fazer as peças deste computador

Estas peças são da era Standard, então quem faz elas é a Bancada de Eletrônica Standard ([](jsc:electronics_workbench)): uma placa-mãe, um processador, memória, uma placa de vídeo, uma fonte, um disco, e depois o gabinete e o monitor.

```recipes
type: jsc:standard_electronics
making: jsc:motherboard_atx_standard_lga1150
```

```recipes
type: jsc:standard_electronics
making: jsc:cpu_integra_centro_c5_4690k
```

```recipes
type: jsc:standard_electronics
making: jsc:ram_ddr3_8192
```

```recipes
type: jsc:standard_electronics
making: jsc:gpu_vertex_gtx_970
```

```recipes
type: jsc:standard_electronics
making: jsc:psu_650g
```

```recipes
type: jsc:standard_electronics
making: jsc:disk_ssd_1t
```

```recipes
type: jsc:standard_electronics
making: jsc:personal_computer
```

```recipes
type: jsc:standard_electronics
making: jsc:monitor
```

## As peças

1. Coloque a placa-mãe. Todas as outras peças vão nela, e o gabinete só aceita uma placa da era dele ([](jsc:motherboards)).
2. Coloque o processador. O soquete dele tem que ser o mesmo da placa ([](jsc:processors)).
3. Coloque a memória. Cada placa aceita só alguns tipos ([](jsc:memory)).
4. Coloque a placa de vídeo. Sem ela não há imagem no monitor, a não ser que o processador tenha vídeo integrado ([](jsc:graphics_cards)).
5. Coloque o disco. É nele que o sistema é instalado e que os seus arquivos ficam ([](jsc:disks)).
6. Coloque a fonte. Ela é quem dá energia para as peças, e a potência dela, em watts (W), tem que cobrir o que elas consomem juntas ([](jsc:power_supplies)).
7. Abra a face REFRIGERAÇÃO da janela e coloque um cooler em cima do processador. Sem cooler o computador até liga, só que vai esquentando enquanto trabalha, fica lento e acaba se desligando sozinho ([](jsc:cooling)).

A palavra no canto de cima, à direita da janela, diz como você está indo: OFFLINE enquanto falta alguma peça ou alguma não serve, e PRONTO quando as peças já formam um computador.

Uma peça que não serve nem entra no slot, e a janela diz por quê. O processador e a memória têm que combinar com o soquete, a era e a geração de memória da placa, e a placa de vídeo tem que servir no barramento dela.

Sem disco o computador também liga, mas aí ele avisa que não há nenhum sistema para iniciar ([](jsc:no_bootable_device)).

## A energia

Computador roda com energia, e quem recebe ela é a fonte. Leve até qualquer face do gabinete um cabo que traga energia: serve a J's Energy, e serve também a Forge Energy (FE) dos outros mods ([](jsc:power_supplies)). O J's Computers não tem gerador próprio, então a energia vem de algum outro mod.

## O monitor

Um computador sem tela não serve para muita coisa. Encoste um Monitor ([](jsc:monitors)) no gabinete e os dois já ficam ligados. Se o monitor precisar ficar mais longe, passe um [Cabo Periférico](jsc:peripheral_cables) entre eles.

```scene
{"balloons": [{"number": 1, "part": {"x": 14, "y": 0, "z": 15}, "text": "O Computador Pessoal"}, {"detail": "Aperte para ligar o computador.", "number": 2, "part": {"box": [12, 9, 15, 14, 12, 16], "x": 14, "y": 0, "z": 15}, "text": "Botão de energia"}, {"number": 3, "part": {"x": 16, "y": 0, "z": 15}, "text": "O Monitor"}, {"detail": "Liga o monitor ao computador quando não dá para encostar um no outro.", "number": 4, "part": {"x": 15, "y": 0, "z": 15}, "text": "O Cabo Periférico"}], "blocks": [{"data": "{Hardware:{Size:15,Items:[{Slot:0,id:\"jsc:motherboard_atx_standard_lga1150\",count:1},{Slot:1,id:\"jsc:cpu_integra_centro_c5_4690k\",count:1},{Slot:2,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:3,id:\"jsc:ram_ddr3_8192\",count:1},{Slot:6,id:\"jsc:gpu_vertex_gtx_970\",count:1},{Slot:10,id:\"jsc:psu_650g\",count:1},{Slot:11,id:\"jsc:disk_ssd_1t\",count:1}]},ManualOn:1b,Lamps:1}", "state": "jsc:personal_computer[facing=south]", "x": 14, "y": 0, "z": 15}, {"data": "{Lit:1b,SwitchedOn:1b}", "state": "jsc:monitor[facing=north,button=true,lit=true,on=true]", "x": 16, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4116,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 15}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,40,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 14}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 16, "y": 0, "z": 14}], "caption": "Um Computador Pessoal e o Monitor dele, ligados por um Cabo Periférico. Arraste para ver a parte de trás.", "height": 120}
```

O sistema e os programas você usa no monitor, e não na janela do gabinete: clique na tela do monitor para se sentar na frente do computador.

## Ligando pela primeira vez

Um computador novo vem sem sistema, então a primeira coisa a fazer é instalar um. Os sistemas da era Standard, como o Frames 10, vêm num pen drive. Dá para achar o pen drive em construções abandonadas, comprar de um aldeão Programador ou pegar na aba do criativo.

> [!DEFINE] Mídia de instalação
> O disquete, CD, DVD ou pen drive de onde um sistema é instalado. O programa que vem dentro dele é o instalador.

1. Com o pen drive do instalador do Frames 10 na mão, clique numa das portas USB da frente do gabinete para conectar ele ([](jsc:case_front)). Uma Dock Station ligada ao computador também serve ([](jsc:dock_station)).
2. Aperte o botão de energia na frente do gabinete e acompanhe pelo monitor ([](jsc:turning_on)).
3. Como o disco ainda não tem sistema, o computador abre o Setup. Escolha o pen drive e aperte [[Enter]] para iniciar o instalador, depois é só seguir o que ele pede ([](jsc:installing)).

Está pronto quando a área de trabalho aparece no monitor. Daí em diante, a faixa à esquerda da tela do monitor tem dois botões, Desligar o PC e Reiniciar o PC.

## Se algo der errado

> [!PROBLEM] A dica do botão ENERGIA diz "Ainda não é um computador".
> Ele precisa de uma placa-mãe, um processador, memória e uma fonte. A dica também fala de um disco: coloque um, para o computador ter de onde iniciar o sistema.

> [!PROBLEM] Nada acontece quando você aperta o botão de energia.
> Não está chegando energia no computador. Leve um cabo que traga energia até qualquer face dele ([](jsc:power_supplies)).

> [!PROBLEM] As ventoinhas giram, mas o monitor diz que a placa-mãe não tem firmware.
> A placa foi montada na Bancada de Eletrônica e ainda está vazia. Leve ela até uma Pré-Instaladora, que grava o firmware ([](jsc:firmware)).

> [!PROBLEM] O botão liga, mas o computador não roda.
> As peças não combinam. Confira uma com a outra: o soquete, a era, a geração da memória e a potência da fonte ([](jsc:build_refusals)).

> [!PROBLEM] O computador vai ficando lento e depois se desliga sozinho.
> Ele está quente demais. Coloque um cooler em cima do processador e ventoinhas no gabinete ([](jsc:cooling)).

> [!PROBLEM] O monitor diz "Nenhum computador encontrado ao alcance por um Cabo Periférico".
> Encoste o monitor no gabinete, ou passe um Cabo Periférico entre os dois ([](jsc:peripheral_cables)).

> [!PROBLEM] O monitor diz "O computador não tem saída de vídeo: instale uma placa de vídeo".
> Coloque uma placa de vídeo no gabinete, ou use um processador com vídeo integrado ([](jsc:graphics_cards)).

> [!PROBLEM] O monitor diz "Sem sinal - o computador está desligado".
> Aperte o botão de energia na frente do gabinete ([](jsc:case_front)).

> [!PROBLEM] O monitor diz que as peças do computador não formam um computador.
> Até a era Transition o computador também apita um erro. Falta uma peça, uma delas não serve, ou a fonte dá menos do que as peças consomem. Abra o computador e compare com a lista das recusas ([](jsc:build_refusals)).

> [!PROBLEM] Um processador ou um módulo de memória não entra no slot.
> Confira a placa-mãe: o soquete, a era e a geração da memória têm que combinar com ela ([](jsc:motherboards)).

> [!PROBLEM] O firmware diz que não há nenhum sistema para iniciar.
> Nenhum disco tem sistema ainda. Instale um ([](jsc:installing)).

> [!SEE] jsc:turning_on, jsc:installing
