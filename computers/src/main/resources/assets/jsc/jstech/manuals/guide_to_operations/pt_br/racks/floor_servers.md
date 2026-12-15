---
section: racks
order: 61
icon: jsc:floor_server
shows: [jsc:floor_server]
covers: [jsc:sun_enterprise_450, jsc:floor_server_legacy, jsc:floor_server_transition, jsc:floor_server, jsc:floor_server_advanced, jsc:floor_server_exa, jsc:pakard_integrum_rx4640, jsc:pakard_integrum_rx3600]
---
# Servidores de Piso

Um Servidor de Piso é um servidor de verdade que fica no chão, sem rack: o caminho para os servidores numa rede pequena ou no começo do jogo. Ele guarda um servidor, que faz tudo o que um servidor de rack faz: entra na rede, roda os serviços ([](jsc:server_racks)) e guarda os itens da rede nos discos das suas baias.

> [!DEFINE] Servidor de Piso
> Um servidor num gabinete próprio, deitado no chão: dois blocos de largura, um de altura e dois de fundo, com a tampa de cima tirada, para que a placa, a memória, as fontes e as placas de expansão fiquem à vista.

```scene
{"blocks": [{"state": "jsc:floor_server[facing=south]", "x": 0, "y": 0, "z": 0}], "caption": "O Servidor de Piso do Standard, sem a tampa de cima. Arraste para girá-lo.", "height": 110, "view": {"pitch": 30.0, "yaw": -35.0, "zoom": 1.0}}
```

## Como colocar

Um Servidor de Piso é colocado inteiro, como um rack: precisa de espaço para os seus quatro blocos no chão, o que você coloca e o que fica à esquerda dele quando você o olha de frente, e os dois atrás deles. Se houver algo no caminho, nada é colocado e os blocos que atrapalham ficam contornados.

O cabo de dados entra pela traseira, em qualquer dos blocos de trás: o cabo de acesso ou de backbone da sua era ou de uma anterior. A energia entra por qualquer dos seus blocos, como num rack.

## O servidor lá dentro

O servidor é do próprio Servidor de Piso: vem com ele, vazio, e nunca sai dele. Use o Servidor de Piso para abrir a janela:

- as baias da frente, onde entram os discos, como na frente de um rack ([](jsc:rack_drive_bays)); uma controladora RAID no servidor junta-os num arranjo ([](jsc:raid_arrays));
- PWR, o botão de ligar;
- MONTAGEM, que abre a montagem do servidor, onde entram a placa, os processadores, a memória, as placas e a fonte. Só abre com o servidor desligado: desligue-o primeiro;
- o cartão do servidor: o estado, o disco de onde ele dá boot, o sistema, a rede e o arranjo.

O servidor de todo Servidor de Piso leva dois processadores, oito módulos de memória e duas placas. Os genéricos levam as placas dos servidores de rack; os da Sun e da Pakard, só a do próprio fabricante.

Table: Os Servidores de Piso

| Servidor de Piso | Era | Placa | Baias de disco |
| --- | --- | --- | --- |
| Sun Enterprise 450 | Vintage | Sun Gigaplane | 6 |
| Servidor de Piso Legacy | Legacy | uma placa de servidor | 6 |
| Pakard Integrum rx4640 | Legacy | Pakard zx1 | 8 |
| Servidor de Piso Transition | Transition | uma placa de servidor | 8 |
| Pakard Integrum rx3600 | Transition | Pakard zx2 | 8 |
| Servidor de Piso | Standard | uma placa de servidor | 12 |
| Servidor de Piso Advanced | Advanced | uma placa de servidor | 24 |
| Servidor de Piso Exa | Exa | uma placa de servidor | 16 |

Quebrado, o Servidor de Piso volta inteiro, com o servidor e os discos das baias dentro dele; colocado de novo, é o mesmo servidor, com o mesmo nome e o mesmo lugar na rede.

Faça o gabinete: dez chapas de aço, quatro chapas de alumínio, cinco ventoinhas de gabinete da era, duas placas gravadas da era, seis fios de cobre, duas folhas de alumínio e a sua própria moldura. A placa e as peças do servidor entram depois, na MONTAGEM.

## Se algo der errado

> [!PROBLEM] A MONTAGEM não abre.
> O servidor está ligado. Desligue-o no PWR e então aperte MONTAGEM.

> [!PROBLEM] O Servidor de Piso não é colocado.
> Ele precisa de espaço para os seus quatro blocos: os blocos contornados estão no caminho.

> [!PROBLEM] Uma placa-mãe não entra.
> O Sun Enterprise 450 só leva a Gigaplane, o Integrum rx4640 só a zx1 e o rx3600 só a zx2; os Servidores de Piso genéricos levam as placas de servidor de rack da sua era ou de uma anterior.

> [!SEE] jsc:server_racks, jsc:rack_drive_bays, jsc:raid_arrays
