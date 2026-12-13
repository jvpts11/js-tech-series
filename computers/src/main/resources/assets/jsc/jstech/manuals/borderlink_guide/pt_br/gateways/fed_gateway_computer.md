---
section: fed_gateway_parts
order: 601
icon: jsc:wan_gateway
---
# O gabinete

Um gateway é um computador como qualquer outro: leva uma placa-mãe, processadores, memória, uma fonte e discos, e roda um sistema. Há um para cada era, da Vintage à Advanced, cada um com uma placa MTX da sua era, como um Mainframe.

```scene
{"balloons": [{"detail": "Um para cada Placa de Interface WAN, com as luzes da sua linha descendo pela frente.", "number": 1, "part": {"box": [0, 6, 11, 13, 16, 13], "x": 18, "y": 0, "z": 16}, "text": "Módulos de linha"}, {"detail": "Clique nele para ligar ou desligar o gateway.", "number": 2, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Botão de energia"}, {"detail": "Elas mostram que ele está em execução, que está em uma rede e quando tem uma falha.", "number": 3, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Luzes de estado"}], "blocks": [{"data": "{VisualSystems:0,VisualFlags:15,Lines:37}", "state": "jsc:wan_gateway[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=1]", "x": 18, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=2]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=3]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=4]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 15}], "caption": "Um Computador Gateway WAN Standard, em execução, com três Placas de Interface WAN: duas linhas ativas e uma caída. Arraste para girá-lo.", "height": 130}
```

Ele é um gabinete de quatro blocos de largura, dois de altura e dois de fundo. Ponha-o na fileira de baixo da frente, o segundo a partir da esquerda olhando para ele; se o espaço todo estiver livre, o gabinete se forma, e se não, partículas contornam os espaços ocupados. Ele entra na rede onde está pelo backbone, por qualquer face, como um Mainframe, e todo bloco dele recebe energia de qualquer cabo que leve energia.

> [!DEFINE] WAN Interface Card
> A placa que opera uma porta de um WAN Gateway Computer, para a linha de longa distância da sua era e das mais antigas.

Ele aceita até seis placas de expansão, até quatro delas WAN Interface Cards. Um monitor num cabo periférico, ou encostado nele, é onde você roda o BorderLink ([](jsc:fed_borderlink_window)).

> [!SEE] jsc:fed_wan_lines, jsc:wan_gateways
