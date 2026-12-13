---
section: fed_program_parts
order: 603
---
# A janela do BorderLink

O Nouvell BorderLink é o serviço do próprio gateway, com uma versão para cada era; sem ele, as linhas do gateway ficam caídas. Numa área de trabalho do Frames ele é uma janela. No MC-NET ele ocupa a tela, com Ports, Log e Console na sua barra.

```drawing jsc:desktop 97 O BorderLink num gateway Standard: uma federação no ar, uma extensão no ar, uma linha caída, e uma porta sem placa.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:borderlink","x":6,"y":6,"w":330,"h":200,"example":"ports"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

A janela lista as quatro portas: a linha em cada uma, o gateway na outra ponta, o que a linha faz (Extension ou Federation) e se ela está UP ou DOWN. Escolha uma porta, e abaixo da lista você vê o que o outro lado pode fazer aqui, se a porta faz relay para outras redes, e se ela está ligada. As suas mudanças chegam ao gateway quando você aperta Apply ou OK.

Uma linha sobe quando os gateways das suas duas pontas rodam o BorderLink, as duas portas estão ligadas, e cada placa aceita a linha entre elas.

> [!SEE] jsc:fed_borderlink_command, jsc:fed_rights_table
