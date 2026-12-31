---
section: racks
order: 61
icon: jsc:floor_server
shows: [jsc:floor_server]
covers: [jsc:sun_enterprise_450, jsc:floor_server_legacy, jsc:floor_server_transition, jsc:floor_server, jsc:floor_server_advanced, jsc:floor_server_exa, jsc:pakard_integrum_rx4640, jsc:pakard_integrum_rx3600]
---
# Servidores de Piso

O Servidor de Piso é um servidor de verdade que fica no chão, sem precisar de rack. É por ele que vale a pena começar numa rede pequena ou no começo do jogo. Ele tem um servidor dentro, que faz tudo o que um servidor de rack faz: entra na rede, roda os serviços ([](jsc:network_services)) e guarda os itens da rede nos discos das baias dele.

> [!DEFINE] Servidor de Piso
> Um servidor num gabinete só dele, deitado no chão: dois blocos de largura, um de altura e dois de profundidade, sem a tampa de cima, então dá para ver a placa-mãe, a memória, as placas e as fontes que você colocou, atrás de uma parede de cinco ventoinhas.

```scene
{"blocks": [{"data": "{ServerParts:['jsc:motherboard_eeb_s_2011','jsc:cpu_integra_servo_2620','jsc:cpu_integra_servo_2620','minecraft:air','minecraft:air','jsc:ram_ddr3_16384_rdimm','jsc:ram_ddr3_16384_rdimm','jsc:ram_ddr3_16384_rdimm','jsc:ram_ddr3_16384_rdimm','minecraft:air','minecraft:air','minecraft:air','minecraft:air','jsc:gpu_tessera_k40','minecraft:air','minecraft:air','jsc:optical_network_card','minecraft:air','minecraft:air','jsc:psu_1200p']}", "state": "jsc:floor_server[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "O Servidor de Piso da Standard, sem a tampa de cima. Arraste para girar.", "height": 110, "view": {"pitch": 30.0, "yaw": -35.0, "zoom": 1.0}}
```

## Como montar um

1. Coloque ele no chão. Como um rack, ele é colocado inteiro e precisa de quatro blocos de espaço: o que você coloca, o da esquerda, olhando de frente, e os dois atrás desses. Se tiver alguma coisa no caminho, nada é colocado, e partículas marcam os blocos que estão atrapalhando.
2. Use ele para abrir a janela e aperte MONTAGEM. Coloque uma placa-mãe, um processador, memória e uma fonte, como em qualquer computador ([](jsc:assembly_screen)). Se a placa-mãe saiu de uma Bancada de Eletrônica, ela ainda precisa do firmware, que uma Pré-Instaladora grava ([](jsc:computer_making_machines)).
3. Na mesma janela, coloque os discos nas baias da frente.
4. Leve energia a qualquer um dos blocos dele ([](jsc:power_supplies)).
5. Leve a rede até a traseira, em qualquer um dos dois blocos de trás. Ele aceita o cabo de backbone, que pode vir direto do Mainframe, ou o cabo de acesso, que vem de um roteador ([](jsc:data_cables)). Os dois precisam ser da era dele ou de uma anterior.
6. Aperte PWR. O cartão dele diz ONLINE quando ele entra na rede, e dali em diante os discos dele são espaço para os seus itens.

Para rodar programas e serviços nele, instale um sistema: ligue um monitor e uma unidade a ele com cabos periféricos, em qualquer face, ou encoste os dois nele ([](jsc:installing)). As placas de servidor de rack já dão imagem sozinhas. As da Sun e da Pakard não dão: nesses três, coloque uma placa de vídeo em um dos dois slots de placa antes de ligar o monitor.

## A janela dele

O servidor é do próprio Servidor de Piso: já vem com ele, vazio, e nunca sai dele. A janela mostra:

- as baias da frente, onde vão os discos, como na frente de um rack ([](jsc:rack_drive_bays)). Uma controladora RAID no servidor junta todos num array só ([](jsc:raid_arrays));
- PWR, o botão de energia;
- MONTAGEM, que abre a montagem do servidor. Ela só abre com o servidor desligado, então desligue ele antes;
- o cartão do servidor: o estado, o disco de onde ele inicia, o sistema, a rede e o array.

## Os oito modelos

Em todos eles, o servidor leva dois processadores, oito módulos de memória e duas placas. Os genéricos usam as mesmas placas-mãe dos servidores de rack da era deles. Já os da Sun e da Pakard só aceitam a do próprio fabricante.

Table: Os Servidores de Piso

| Servidor de Piso | Era | Placa-mãe | Baias de disco |
| --- | --- | --- | --- |
| Sun Enterprise 450 | Vintage | Sun Gigaplane | 6 |
| Servidor de Piso Legacy | Legacy | uma placa de servidor | 6 |
| Pakard Integrum rx4640 | Legacy | Pakard zx1 | 8 |
| Servidor de Piso Transition | Transition | uma placa de servidor | 8 |
| Pakard Integrum rx3600 | Transition | Pakard zx2 | 8 |
| Servidor de Piso | Standard | uma placa de servidor | 12 |
| Servidor de Piso Advanced | Advanced | uma placa de servidor | 24 |
| Servidor de Piso Exa | Exa | uma placa de servidor | 16 |

Se você quebrar um Servidor de Piso, ele volta inteiro para você, com o servidor e os discos dentro. Colocado de novo, continua sendo o mesmo servidor, com o mesmo nome e o mesmo lugar na rede.

Ele tira 1.000 W de calor, como um rack sem nada, e não tem lugar para uma Unidade de Refrigeração. Então duas placas de vídeo grandes podem ser demais para ele ([](jsc:rack_cooling_and_heat)).

## Como fazer

A bancada de cada era faz o gabinete ([](jsc:electronics_workbench)), e a placa-mãe e as peças entram depois, na MONTAGEM. Aqui está a receita de cada um, do mais antigo ao mais novo.

```recipes
type: jsc:vintage_electronics
making: jsc:sun_enterprise_450
```

```recipes
type: jsc:legacy_electronics
making: jsc:floor_server_legacy
```

```recipes
type: jsc:legacy_electronics
making: jsc:pakard_integrum_rx4640
```

```recipes
type: jsc:transition_electronics
making: jsc:floor_server_transition
```

```recipes
type: jsc:transition_electronics
making: jsc:pakard_integrum_rx3600
```

```recipes
type: jsc:standard_electronics
making: jsc:floor_server
```

```recipes
type: jsc:advanced_electronics
making: jsc:floor_server_advanced
```

```recipes
type: jsc:exa_electronics
making: jsc:floor_server_exa
```

## Se algo der errado

> [!PROBLEM] A MONTAGEM não abre: "Desligue o servidor antes de abri-lo".
> O servidor está ligado. Desligue ele no PWR e aperte MONTAGEM de novo.

> [!PROBLEM] O Servidor de Piso não é colocado.
> Ele precisa dos quatro blocos de espaço. As partículas mostram o que está no caminho.

> [!PROBLEM] Uma placa-mãe não entra.
> O Sun Enterprise 450 só aceita a Gigaplane, o Integrum rx4640 só a zx1, e o rx3600 só a zx2. Os genéricos aceitam as placas de servidor de rack da era deles, nem mais antigas nem mais novas.

> [!PROBLEM] O monitor não se liga a ele.
> O Sun Enterprise 450, o rx4640 e o rx3600 só têm onde ligar uma tela depois que ganham uma placa de vídeo. Coloque uma na MONTAGEM.

> [!PROBLEM] O cabo de dados não se liga a ele.
> O cabo só entra pela traseira, e precisa ser da era do Servidor de Piso ou de uma anterior.

> [!PROBLEM] A janela diz OFFLINE.
> O cabo da traseira não chega a rede nenhuma. Siga ele até o Mainframe ou até o roteador ([](jsc:first_network)).

> [!SEE] jsc:server_racks, jsc:rack_drive_bays, jsc:raid_arrays
