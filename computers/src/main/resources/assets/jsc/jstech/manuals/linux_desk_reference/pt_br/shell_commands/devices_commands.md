---
section: shell_commands
order: 255
---
# Listas de hardware: lspci, lsusb, pciconf e usbconfig

Estes comandos listam as peças de um computador e os aparelhos ligados nele, sem você precisar abrir o gabinete. Servem para ver que placa de vídeo ou de rede um computador tem, ou se ele percebeu a impressora que você acabou de ligar. Eles já vêm com o sistema.

O hardware de um computador fica em dois lugares. O barramento Peripheral Component Interconnect (PCI) tem o que está na placa-mãe: as placas de expansão e as peças que já vêm nela. O Universal Serial Bus (USB) tem o que você liga nas portas.

> [!DEFINE] PCI
> Peripheral Component Interconnect: o barramento da placa-mãe em que ficam as placas de expansão e as peças que já vêm nela.

> [!DEFINE] USB
> Universal Serial Bus: o barramento dos aparelhos que você liga nas portas.

A {{table}} mostra qual comando lista cada um, nos dois sistemas que têm esses comandos.

Table: As listas de hardware

| Para listar | Linux | FreeBSD |
| --- | --- | --- |
| A placa-mãe e as placas dela | `lspci` | `pciconf -lv` |
| Os aparelhos nas portas | `lsusb` | `usbconfig` |

Cada linha do lspci começa pelo lugar da peça, um slot escrito como barramento:dispositivo.função, e depois diz o tipo dela e o nome: 01:00.0 VGA compatible controller, por exemplo, e o nome da placa de vídeo. O lsusb dá um número para cada aparelho, e o lsusb -t desenha as portas em árvore, inclusive as livres. Um aparelho que você desativou leva a marca [disabled].

```command
id: jsc:command/linux/lspci
```

```command
id: jsc:command/linux/lsusb
```

```command
id: jsc:command/freebsd/pciconf
```

```command
id: jsc:command/freebsd/usbconfig
```

O comando devices é uma lista mais curta, e todo sistema tem. Ele diz só os periféricos ligados ao computador ([](jsc:system_commands)).

## O que uma placa Envya está fazendo

O computador que tem uma placa de vídeo Envya tem também o envya-smi, no Linux, no FreeBSD e no Solarix, porque ele vem com o driver da placa. Ele mostra a temperatura de cada placa, quanto ela consome, quanto da memória dela está ocupada, quanto ela trabalha e o que está nela: os monitores, as janelas e os modelos de uma IA ([](jsc:models_on_the_cards)). Com envya-smi -l 1 ele mostra de novo a cada segundo, até você apertar [[Ctrl+C]].

```command
id: jsc:command/linux/envya-smi
```

## Se algo der errado

> [!PROBLEM] O shell diz que não encontrou o lspci.
> O lspci e o lsusb são do Linux. No FreeBSD, digite pciconf -lv e usbconfig; nos outros sistemas, digite devices.

> [!PROBLEM] O lsusb ou o usbconfig não mostra nada.
> A placa-mãe é de antes do USB: as portas dela são seriais e paralelas, que ficam fora destas listas. Digite devices.

> [!PROBLEM] O pciconf responde com uma linha que começa com "uso".
> Ele quer -l, ou -lv para mostrar também os nomes das peças.

> [!SEE] jsc:system_commands, jsc:expansion_cards
