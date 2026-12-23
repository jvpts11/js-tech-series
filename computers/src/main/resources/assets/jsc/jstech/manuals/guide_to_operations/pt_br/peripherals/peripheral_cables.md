---
section: peripherals
order: 68
icon: jsc:peripheral_cable
shows: [jsc:peripheral_cable]
covers_family: jsc:peripheral_cables
---
# Cabos periféricos e hubs

Um cabo periférico liga um computador aos seus dispositivos: monitores, alto-falantes, unidades, impressoras e Interfaces de Redstone. Ele não é um cabo de dados e não carrega rede. Um dispositivo colocado encostado no seu computador não precisa de cabo nenhum.

```scene
{"balloons": [{"number": 1, "part": {"x": 9, "y": 0, "z": 11}, "text": "O computador"}, {"detail": "Ele liga o computador aos seus dispositivos e não transporta rede.", "number": 2, "part": {"x": 10, "y": 0, "z": 11}, "text": "O Cabo Periférico"}, {"detail": "Ligue os alto-falantes ao cabo próprio do computador, antes do Hub: eles não passam por um Hub.", "number": 3, "part": {"x": 11, "y": 0, "z": 12}, "text": "Um alto-falante"}, {"detail": "Ele ocupa uma porta do computador e oferece mais portas próprias.", "number": 4, "part": {"x": 13, "y": 0, "z": 11}, "text": "O Hub"}, {"number": 5, "part": {"x": 13, "y": 0, "z": 12}, "text": "Uma Unidade de Disquete"}, {"detail": "Pressione o botão de ejeção ao lado de uma unidade para colocar a bandeja dela para fora.", "number": 6, "part": {"x": 14, "y": 0, "z": 12}, "text": "Uma Unidade de CD"}, {"number": 7, "part": {"x": 15, "y": 0, "z": 12}, "text": "A Impressora"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 9, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4144,0,0,0,0,0]}", "state": "jscore:cable", "x": 10, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2104,0,0,0,0,0]}", "state": "jscore:cable", "x": 11, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,10296,0,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 0, "z": 11}, {"data": "{LinkedOwner:2473901207552L}", "state": "jsc:standard_hub", "x": 13, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,6200,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 11}, {"data": "{LinkedOwner:2473901207552L,Powered:1b}", "state": "jsc:speaker[facing=south,lit=true]", "x": 11, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,Powered:1b}", "state": "jsc:speaker[facing=south,lit=true]", "x": 12, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:floppy_disk\",count:1}]}}", "state": "jsc:floppy_drive[facing=south,loaded=true]", "x": 13, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,TrayOpen:1b,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:cd_rom\",count:1}]}}", "state": "jsc:cd_drive[facing=south,loaded=true]", "x": 14, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L}", "state": "jsc:printer[facing=south]", "x": 15, "y": 0, "z": 12}], "caption": "Um Computador Pessoal com seus dispositivos em um Cabo Periférico: dois alto-falantes, um Hub, uma Unidade de Disquete, uma Unidade de CD e uma Impressora. Arraste a cena para ver a parte de trás.", "height": 130, "view": {"zoom": 1.35}}
```

Cada era tem o seu próprio cabo periférico, e cada um alcança um número fixo de cabos a partir do seu computador. Um dispositivo mais longe que isso não é reconhecido. A porta de um computador aceita o cabo da sua própria era e de todas as eras anteriores, nunca de uma mais nova. Um dispositivo aceita o cabo de qualquer era, então um dispositivo antigo funciona num computador mais novo, ligado com o cabo do próprio computador: uma Unidade de Disquete lê os seus disquetes num computador Standard.

> [!DEFINE] Porta
> Um soquete em um computador, em um hub ou em um aparelho. Cada soquete tem um tipo: dispositivo, vídeo ou áudio.

```table
source: jsc:peripheral_reach
caption: Até onde cada cabo alcança, em cabos
heads: Era | Cabo | Alcance
```

## Passando o cabo

Clique com o botão direito segurando o cabo para passá-lo, bloco a bloco, do computador até o dispositivo. Clique num bloco de cabo que já carrega outras linhas, e o seu cabo entra nele, ao lado delas; agache enquanto clica para pôr um bloco de cabo novo encostado na face em que você clicou.

Um cabo só se junta aos cabos da sua própria era, então passe cada trecho com o cabo de uma só era, de ponta a ponta. Clique num cabo com um corante para tingi-lo: dois cabos de cores diferentes lado a lado não se juntam, então os cabos de dois computadores podem correr um ao lado do outro, e um cabo sem tinta se junta a todas as cores. Um cabo só se conecta a um bloco numa face que o aceita:

Table: Onde o cabo se conecta

| Bloco | Faces que aceitam o cabo |
| --- | --- |
| Computador Pessoal | Todas as faces |
| Hub | Todas as faces, cabos de todas as eras |
| Monitor | O meio da parte de trás, atrás do vidro |
| Unidade, Estação de Encaixe, impressora, scanner, alto-falante | O meio da parte de trás |
| Interface de Redstone | O meio da parte de trás, que fica voltada para você quando você a coloca |

Um dispositivo vira a frente para você quando você o coloca, então a parte de trás fica do lado oposto a você. Alguns computadores só aceitam o cabo na parte de trás. Encoste um cabo numa face que não o aceita, e o jogo diz qual face aceita.

Quando um dispositivo encontra o seu computador, a linha acima da sua barra de itens avisa: o dispositivo, o computador, onde o computador está e quantos blocos de cabo há entre os dois, ou que o dispositivo está encostado nele. Um dispositivo perde a ligação no instante em que você corta o cabo dele, e encontra o computador de novo quando você repõe o cabo.

Cada tipo de porta aceita o seu próprio tipo de dispositivo. Uma unidade, uma impressora, uma Interface de Redstone ou um hub ocupam uma porta de dispositivo. Um monitor ocupa uma saída de vídeo de uma placa de vídeo. Um alto-falante ocupa uma saída de áudio, e cada saída de áudio alimenta dois alto-falantes. O número de portas depende da era da placa-mãe e da placa de vídeo.

A {{table}} mostra as portas de dispositivo de cada era da placa:

Table: Portas de dispositivo por era da placa

| Era da placa | Portas de dispositivo |
| --- | --- |
| Vintage | 2 portas |
| Legacy | 4 portas |
| Transition | 6 portas |
| Standard | 8 portas |
| Advanced | 10 portas |
| Exa | 12 portas |

Um monitor usa uma saída de vídeo, e cada placa de vídeo tem esta quantidade:

Table: Saídas de vídeo por era da placa de vídeo

| Era da placa de vídeo | Saídas de vídeo |
| --- | --- |
| Vintage | 1 saída |
| Legacy | 2 saídas |
| Transition | 2 saídas |
| Standard | 4 saídas |
| Advanced | 4 saídas |
| Exa | 4 saídas |

Uma placa-mãe de servidor acrescenta uma saída de console própria. Um processador com gráficos integrados acrescenta uma saída à placa-mãe. As saídas de áudio vêm da placa de som, e da própria placa-mãe a partir da era Transition ([](jsc:sound_cards)).

Quando a placa-mãe fica sem portas de dispositivo, um hub ocupa uma porta e oferece portas próprias. Um hub é um dispositivo, e cada dispositivo ligado a ele ocupa uma das portas do hub.

> [!DEFINE] Hub
> Um aparelho que ocupa uma porta e oferece mais portas do mesmo tipo, para que mais dispositivos se conectem a um computador.

A {{table}} mostra os hubs e as portas que eles oferecem.

Table: Hubs e as portas que oferecem

| Hub | Portas que oferece |
| --- | --- |
| Hub Vintage | 2 portas |
| Hub Legacy | 4 portas |
| Hub Transition | 4 portas |
| Hub Standard | 7 portas |
| Hub Advanced | 7 portas |
| Hub Exa | 10 portas |

Um cabo depois de um hub alcança tanto quanto o cabo antes dele, e um hub pode ficar pendurado em outro hub. Só os links de dispositivos passam por um hub. Telas e alto-falantes não passam, então conecte-os ao computador. Se você quebrar um hub, os dispositivos atrás dele perdem a conexão.

O Gerenciador de Dispositivos, a ferramenta do Frames que lista o hardware, mostra o que está em cada porta ([](jsc:device_manager)).

## Como fazer

A bancada de cada era monta a sua própria versão ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga à mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_peripheral_cable
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_peripheral_cable
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_peripheral_cable
```

```recipes
type: jsc:standard_electronics
making: jsc:peripheral_cable
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_peripheral_cable
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_peripheral_cable
```

## Se algo der errado

> [!PROBLEM] O dispositivo não é reconhecido.
> Confira se o cabo está dentro do alcance da sua era, e se ele não é mais novo que o computador.

> [!PROBLEM] Um monitor conectado por um hub fica apagado.
> Telas e alto-falantes não passam por um hub. Conecte-os ao computador.

> [!PROBLEM] O jogo diz que o bloco "não aceita este cabo deste lado".
> Encoste o cabo na face que a mensagem indica: a parte de trás de um dispositivo ou de um monitor, e a parte de trás de um computador que só aceita o cabo ali.

> [!PROBLEM] Dois cabos estão lado a lado e não se juntam.
> Cabos de eras diferentes nunca se juntam, e dois cabos tingidos de cores diferentes também não. Passe o trecho inteiro com o cabo de uma só era, de uma só cor ou sem tinta. Para um dispositivo que passa por um hub, um Hub entre os dois cabos os junta, já que ele aceita o cabo de todas as eras em todas as faces.

> [!SEE] jsc:monitors, jsc:drives, jsc:device_manager
