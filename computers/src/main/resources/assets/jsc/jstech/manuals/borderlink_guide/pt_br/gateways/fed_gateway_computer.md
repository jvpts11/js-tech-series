---
section: fed_gateway_parts
order: 601
icon: jsc:wan_gateway
---
# O gabinete

Um gateway é um computador como qualquer outro: leva placa-mãe, processadores, memória, fonte e discos, e roda um sistema. O serviço dele é segurar a ponta de uma linha de longa distância. Existe um para cada era, da Vintage à Exa, e cada um usa uma placa-mãe MTX da era dele, igual a um Mainframe. Você faz o seu na bancada da era dele ([](jsc:electronics_workbench)).

```scene
{"balloons": [{"detail": "Um para cada Placa de Interface WAN, com as luzes da linha dela na frente.", "number": 1, "part": {"box": [0, 6, 11, 13, 16, 13], "x": 18, "y": 0, "z": 16}, "text": "Módulos de linha"}, {"detail": "Clique nele para ligar ou desligar o gateway.", "number": 2, "part": {"box": [7, 3, 14, 9, 6, 16], "x": 16, "y": 0, "z": 16}, "text": "Botão de energia"}, {"detail": "Elas mostram que ele está ligado, que está numa rede e quando tem algum defeito.", "number": 3, "part": {"box": [0, 9, 14, 11, 11, 16], "x": 17, "y": 1, "z": 16}, "text": "Luzes de status"}], "blocks": [{"data": "{VisualSystems:0,VisualFlags:15,Lines:37}", "state": "jsc:wan_gateway[facing=south,optical=false]", "x": 16, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 0, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=1]", "x": 18, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=2]", "x": 17, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=3]", "x": 16, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=4]", "x": 15, "y": 0, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 16}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 18, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 17, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 16, "y": 1, "z": 15}, {"state": "jsc:wan_gateway_part[facing=south,era=3,optical=false,port=0]", "x": 15, "y": 1, "z": 15}], "caption": "Um Computador Gateway WAN Standard, ligado, com três Placas de Interface WAN: duas linhas no ar e uma caída. Arraste para girar.", "height": 130}
```

O gabinete tem quatro blocos de largura, dois de altura e dois de profundidade. Coloque ele na fileira de baixo, na frente, no segundo bloco a partir da esquerda, olhando para ele. Se o espaço todo estiver livre, o gabinete se forma. Se não, umas partículas contornam o que está ocupado. Ele entra na rede pelo backbone, em qualquer face, como um Mainframe, e qualquer bloco dele aceita energia, de qualquer cabo que leve energia ([](jsc:power_supplies)).

> [!DEFINE] Placa de Interface WAN
> A placa que faz funcionar uma porta de um Computador Gateway WAN, para a linha de longa distância da era dela e as mais antigas.

Cabem nele até seis placas de expansão, e até quatro delas podem ser Placas de Interface WAN. Para usar o BorderLink, ligue um monitor nele com um Cabo Periférico, ou encoste um monitor no gabinete ([](jsc:fed_borderlink_window)).

E não economize nos processadores. O que atravessa a cada tick é o menor de dois números: o que a linha aguenta, e a CAPACIDADE que aparece na tela de montagem dele, que é a soma dos processadores.

> [!PROBLEM] O gateway não é colocado.
> Tem alguma coisa no espaço de quatro por dois por dois blocos que ele ocupa. As partículas mostram o que está no caminho: tire dali e coloque de novo.

> [!SEE] jsc:fed_wan_lines, jsc:wan_gateways
