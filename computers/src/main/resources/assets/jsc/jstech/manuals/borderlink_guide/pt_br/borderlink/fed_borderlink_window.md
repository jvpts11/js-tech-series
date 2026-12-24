---
section: fed_program_parts
order: 603
---
# A janela do BorderLink

O Nouvell BorderLink é o serviço do gateway, com uma versão para cada era. Sem ele, as linhas do gateway não sobem. Ele só se instala num Computador Gateway WAN, em qualquer sistema, como qualquer outro programa ([](jsc:programs)). Numa área de trabalho do Frames, ele é uma janela. No MC-NET, ele ocupa a tela inteira, com PORTAS, LOG e o console na barra ao lado.

```drawing jsc:desktop 97 O BorderLink num gateway Standard: uma federação e uma extensão no ar, uma linha caída e uma porta sem placa.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:borderlink","x":6,"y":6,"w":330,"h":200,"example":"ports"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

A janela mostra as quatro portas: a linha de cada uma, o gateway da outra ponta, o que a linha faz (Extensão ou Federação) e se ela está ATIVA ou INATIVA. Escolha uma porta e, embaixo da lista, aparecem o que a outra ponta pode fazer aqui, se a porta retransmite para outras redes e se ela está ligada. As mudanças só chegam ao gateway quando você aperta Aplicar ou OK.

Para uma linha entrar no ar, os gateways das duas pontas precisam rodar o BorderLink, as duas portas precisam estar ligadas, e cada placa precisa aceitar a linha que está entre elas.

> [!PROBLEM] A instalação diz que ele só instala em um Computador Gateway WAN.
> Você está em outro computador. Instale pelo monitor do próprio gateway, ou pelo Controle Remoto ([](jsc:remote_control)).

> [!SEE] jsc:fed_borderlink_command, jsc:fed_rights_table
