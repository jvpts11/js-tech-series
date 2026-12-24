---
section: peripherals
order: 68
icon: jsc:peripheral_cable
shows: [jsc:peripheral_cable]
covers_family: jsc:peripheral_cables
---
# Cabos periféricos e hubs

O cabo periférico liga um computador aos aparelhos dele: monitores, alto-falantes, unidades de disco, impressoras, scanners e Interfaces de Redstone. Ele não é um cabo de dados, então não leva rede, e também não leva energia. Um aparelho encostado no computador não precisa de cabo nenhum, e se as portas do computador acabarem, um hub dá mais lugares para ligar coisas.

```scene
{"balloons": [{"number": 1, "part": {"x": 9, "y": 0, "z": 11}, "text": "O computador"}, {"detail": "Liga o computador aos aparelhos dele e não leva rede.", "number": 2, "part": {"x": 10, "y": 0, "z": 11}, "text": "O Cabo Periférico"}, {"detail": "Ligue os alto-falantes no cabo do próprio computador, antes do hub: eles não passam por um hub.", "number": 3, "part": {"x": 11, "y": 0, "z": 12}, "text": "Um alto-falante"}, {"detail": "Ocupa uma porta do computador e oferece mais portas.", "number": 4, "part": {"x": 13, "y": 0, "z": 11}, "text": "O hub"}, {"number": 5, "part": {"x": 13, "y": 0, "z": 12}, "text": "Uma Unidade de Disquete"}, {"detail": "Aperte o botão de ejetar, ao lado da bandeja, para ela sair.", "number": 6, "part": {"x": 14, "y": 0, "z": 12}, "text": "Uma Unidade de CD"}, {"number": 7, "part": {"x": 15, "y": 0, "z": 12}, "text": "A impressora"}], "blocks": [{"state": "jsc:personal_computer[facing=south]", "x": 9, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,4144,0,0,0,0,0]}", "state": "jscore:cable", "x": 10, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2104,0,0,0,0,0]}", "state": "jscore:cable", "x": 11, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,10296,0,0,0,0,0]}", "state": "jscore:cable", "x": 12, "y": 0, "z": 11}, {"data": "{LinkedOwner:2473901207552L}", "state": "jsc:standard_hub", "x": 13, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,6200,0,0,0,0,0]}", "state": "jscore:cable", "x": 14, "y": 0, "z": 11}, {"data": "{Wires:[{cable:\"jsc:peripheral_cable\"}],Links:[I;0,0,0,2072,0,0,0,0,0]}", "state": "jscore:cable", "x": 15, "y": 0, "z": 11}, {"data": "{LinkedOwner:2473901207552L,Powered:1b}", "state": "jsc:speaker[facing=south,lit=true]", "x": 11, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,Powered:1b}", "state": "jsc:speaker[facing=south,lit=true]", "x": 12, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:floppy_disk\",count:1}]}}", "state": "jsc:floppy_drive[facing=south,loaded=true]", "x": 13, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L,TrayOpen:1b,MediaSlot:{Size:1,Items:[{Slot:0,id:\"jsc:cd_rom\",count:1}]}}", "state": "jsc:cd_drive[facing=south,loaded=true]", "x": 14, "y": 0, "z": 12}, {"data": "{LinkedOwner:2473901207552L}", "state": "jsc:printer[facing=south]", "x": 15, "y": 0, "z": 12}], "caption": "Um Computador Pessoal com os aparelhos dele num Cabo Periférico: dois alto-falantes, um hub, uma Unidade de Disquete, uma Unidade de CD e uma impressora. Arraste a cena para ver a parte de trás.", "height": 130, "view": {"zoom": 1.35}}
```

Cada era tem o seu cabo periférico, e cada cabo alcança uma distância máxima, contada em blocos de cabo a partir do computador. Se o aparelho estiver mais longe do que isso, o computador não enxerga ele. A porta de um computador aceita o cabo da era dele e os de todas as eras anteriores, nunca um mais novo. Já um aparelho aceita o cabo de qualquer era, então coisa velha funciona em computador novo, basta usar o cabo do computador: uma Unidade de Disquete, por exemplo, lê disquetes num computador da Standard.

> [!DEFINE] Porta
> Um encaixe num computador, num hub ou num aparelho. Cada porta é de um tipo: dispositivo, vídeo ou áudio.

```table
source: jsc:peripheral_reach
caption: Até onde cada cabo alcança, em blocos de cabo
heads: Era | Cabo | Alcance
```

## Passando o cabo

Com o cabo na mão, clique com o botão direito para ir colocando, bloco por bloco, do computador até o aparelho. Se você clicar num bloco de cabo que já tem outros cabos, o seu entra no mesmo bloco, ao lado deles. Se quiser um bloco novo em vez disso, encostado na face em que você clicou, agache na hora de clicar.

Um cabo só se junta com cabos da mesma era, então use o cabo de uma era só do começo ao fim. Dá para pintar também: clique no cabo com um corante. Dois cabos de cores diferentes, um ao lado do outro, não se juntam, e é assim que você passa os cabos de dois computadores lado a lado sem misturar nada. Um cabo sem cor se junta com qualquer cor. E o cabo só encaixa num bloco pela face certa:

Table: Onde o cabo encaixa

| Bloco | Faces que aceitam o cabo |
| --- | --- |
| Computador Pessoal | Qualquer face |
| Hub | Qualquer face, com cabos de qualquer era |
| Monitor | O meio da parte de trás, do lado oposto ao vidro |
| Unidade, Dock Station, impressora, scanner, alto-falante | O meio da parte de trás |
| Interface de Redstone | O meio da parte de trás, que fica virada para você quando você coloca o bloco |

Quando você coloca um aparelho, a frente dele vira para você, então a parte de trás fica do outro lado. Alguns computadores também só aceitam o cabo por trás. Se você encostar o cabo na face errada, o jogo avisa e diz qual é a certa.

Quando o aparelho encontra o computador, uma linha em cima da sua hotbar confirma: diz o nome do aparelho, o do computador, onde ele está e quantos blocos de cabo existem entre os dois, ou avisa que o aparelho está encostado nele. Se você cortar o cabo, a ligação cai na mesma hora, e volta quando você colocar o cabo de novo.

Cada tipo de porta serve para um tipo de aparelho. Unidades, impressoras, Interfaces de Redstone e hubs ocupam uma porta de dispositivo. O monitor ocupa uma saída de vídeo da placa de vídeo. O alto-falante ocupa uma saída de áudio, e cada saída de áudio serve para dois alto-falantes. A quantidade de portas depende da era da placa-mãe e da placa de vídeo. E como as portas vêm da placa-mãe, um computador com as peças ainda incompletas não tem porta nenhuma, e nada se liga a ele.

A {{table}} mostra as portas de dispositivo de cada era de placa-mãe:

Table: Portas de dispositivo por era da placa-mãe

| Era da placa-mãe | Portas de dispositivo |
| --- | --- |
| Vintage | 2 portas |
| Legacy | 4 portas |
| Transition | 6 portas |
| Standard | 8 portas |
| Advanced | 10 portas |
| Exa | 12 portas |

Já o monitor usa uma saída de vídeo, e cada placa de vídeo tem estas:

Table: Saídas de vídeo por era da placa de vídeo

| Era da placa de vídeo | Saídas de vídeo |
| --- | --- |
| Vintage | 1 saída |
| Legacy | 2 saídas |
| Transition | 2 saídas |
| Standard | 4 saídas |
| Advanced | 4 saídas |
| Exa | 4 saídas |

Uma placa de computação, feita só para calcular, não tem saída nenhuma. Uma placa-mãe de servidor tem uma saída de console a mais, dela mesma, e um processador com gráficos integrados acrescenta uma saída à placa-mãe. As saídas de áudio vêm da placa de som e, da Transition em diante, também da própria placa-mãe ([](jsc:sound_cards)).

Quando as portas de dispositivo acabam, é hora de usar um hub: ele ocupa uma porta do computador e oferece várias. Cada aparelho ligado no hub ocupa uma porta dele, e não do computador.

> [!DEFINE] Hub
> Um aparelho que ocupa uma porta e oferece mais portas do mesmo tipo, para você ligar mais aparelhos no mesmo computador.

A {{table}} mostra os hubs e quantas portas cada um oferece.

Table: Hubs e as portas que eles oferecem

| Hub | Portas que oferece |
| --- | --- |
| Hub Vintage | 2 portas |
| Hub Legacy | 4 portas |
| Hub Transition | 4 portas |
| Hub Standard | 7 portas |
| Hub Advanced | 7 portas |
| Hub Exa | 10 portas |

Depois de um hub, a contagem do alcance recomeça: o cabo que sai dele vai tão longe quanto o que chegou nele, e dá para ligar um hub em outro hub. Só que monitores e alto-falantes não passam por um hub, então esses você liga direto no computador. Se você quebrar um hub, tudo o que estava ligado nele perde a conexão.

Para ver o que está em cada porta, use o Gerenciador de Dispositivos, a ferramenta do Frames que lista o hardware ([](jsc:device_manager)).

## Como fazer

A bancada de cada era monta o cabo dela, e também o hub, por outra receita ([](jsc:electronics_workbench)). Aqui está o cabo de cada era, do mais antigo ao mais novo.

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

> [!PROBLEM] O computador não enxerga o aparelho.
> Veja se o cabo não passou do alcance da era dele, e se ele não é mais novo que o computador.

> [!PROBLEM] O cabo está certo, e mesmo assim o aparelho não se liga.
> Ou todas as portas daquele tipo já estão ocupadas, ou as peças do computador ainda não formam um computador. Coloque um hub, ou tire um aparelho: o Gerenciador de Dispositivos conta as portas em uso.

> [!PROBLEM] Um monitor ligado num hub fica apagado.
> Monitores e alto-falantes não passam por um hub. Ligue direto no computador.

> [!PROBLEM] O jogo diz que o bloco "não aceita este cabo deste lado".
> Encoste o cabo na face que a mensagem diz: a parte de trás de um aparelho ou de um monitor, ou a parte de trás do computador, se ele só aceitar o cabo por ali.

> [!PROBLEM] Dois cabos estão lado a lado e não se juntam.
> Cabos de eras diferentes nunca se juntam, e cabos de cores diferentes também não. Use o cabo de uma era só do começo ao fim, todo da mesma cor ou sem cor. Se for para um aparelho que passa por hub, dá para juntar dois cabos de eras diferentes com um hub no meio, já que ele aceita o cabo de qualquer era em qualquer face.

> [!SEE] jsc:monitors, jsc:drives, jsc:device_manager
