---
section: freebsd_tools
order: 340
---
# pciconf e usbconfig: o que tem no computador

O pciconf e o usbconfig mostram, pelo prompt, as peças que estão no computador e o que está ligado nele. Eles servem para conferir se a placa que você colocou foi reconhecida, ou se uma unidade responde.

A placa-mãe tem dois barramentos com os dispositivos: o PCI (Peripheral Component Interconnect), com as partes da própria placa e as placas de expansão, e o USB (Universal Serial Bus), com o que você liga por fora. O pciconf lista os do PCI, e o usbconfig os do USB. Os dois comandos estão explicados junto com as outras listas de hardware ([](jsc:devices_commands)), e aqui você vê o que o FreeBSD escreve.

> [!DEFINE] Nome do driver
> O nome que o FreeBSD dá a um dispositivo. O número conta os daquele tipo.

> [!DEFINE] ugen
> O nome que o FreeBSD dá a um dispositivo USB, como ugen0.2.

Digite pciconf -lv, com as duas letras juntas, para listar os dispositivos do PCI com os detalhes. Digite só usbconfig para listar os do USB.

```table
{"caption": "A linha do pciconf -l", "heads": ["Parte", "O que ela diz"], "rows": [[{"literal": "<nome do driver>@pci0:<barramento>:<dispositivo>:<função>:"}, {"words": "O nome do driver, e depois o slot: barramento, dispositivo e função."}], [{"literal": "class=0x<seis dígitos hex>"}, {"words": "O tipo do dispositivo, em código."}], [{"literal": "device   = '<nome>'"}, {"words": "Com -lv: o nome do dispositivo."}], [{"literal": "class    = <nome da classe>"}, {"words": "Com -lv: o tipo do dispositivo por extenso."}]]}
```

## Os dispositivos da placa

Table: Os dispositivos que o pciconf lista

| Dispositivo | Nome do driver |
| --- | --- |
| Ponte do host, no slot 00:00.0 | `hostb0` |
| Portas serial e paralela, ou um controlador USB, no slot 00:14.0 | uart0 para serial e paralela, ehci0 para USB 2, xhci0 para USB 3 |
| Áudio: o da própria placa, no slot 00:1b.0 | `hdac0, hdac1` |
| Rede: a primeira, no slot 00:19.0 | `em0, em1` |
| Vídeo | `vgapci0` |
| Placas de processamento | `none<n>` |

## usbconfig

O usbconfig não tem opções. A primeira linha diz qual é o controlador, USB 2 ou USB 3, e quantas portas ele tem.

Cada linha seguinte é um dispositivo, com os números ugen0.2, ugen0.3 e assim por diante, na ordem das portas. Um hub aparece antes do que está ligado nele.

Um dispositivo desativado aparece com cfg=255. Ele não está em uso.

## Se algo der errado

> [!PROBLEM] O pciconf diz uso: pciconf -l [-v] depois que você digitou -l -v.
> Digite as duas letras juntas: pciconf -lv.

> [!PROBLEM] O usbconfig diz opção inválida.
> Ele não tem opções. Digite só usbconfig.

> [!PROBLEM] Um dispositivo aparece com cfg=255.
> Ele está desativado, por isso não está em uso. O Guia de Operações explica como desativar e ativar de novo ([](jsc:disable_device)).

> [!PROBLEM] O pciconf diz nenhum hardware para ler.
> Rode o comando no computador cujas peças você quer ver.

> [!SEE] jsc:devices_commands, jsc:system_commands
