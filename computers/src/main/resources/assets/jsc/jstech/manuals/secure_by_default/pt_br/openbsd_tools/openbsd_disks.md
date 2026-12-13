---
section: openbsd_tools
order: 414
---
# Os discos: fdisk e disklabel

Um disco OpenBSD é dividido duas vezes: a tabela do próprio disco, o MBR, dá ao OpenBSD uma parte dele, e a etiqueta do OpenBSD divide essa parte nas suas partições, de a a p ([](jsc:openbsd_install_disk)). Uma ferramenta lê cada uma, e nenhuma muda nada, então você pode rodar as duas num disco em uso.

A {{table}} mostra as duas ferramentas.

Table: As duas ferramentas

| Comando | O que mostra |
| --- | --- |
| `fdisk wd0` | O MBR do disco: a sua geometria, e as quatro entradas da sua tabela, a do OpenBSD marcada com uma estrela quando é a que inicia. |
| `disklabel -h wd0` | A etiqueta do OpenBSD no disco: o seu tipo, o seu modelo, os seus setores, e cada partição com o seu tamanho, o seu deslocamento e o seu sistema de arquivos. |

Chame o disco como o kernel o chama: wd0 para o primeiro disco IDE, sd0 para o primeiro SATA ([](jsc:openbsd_boot_log)).

```command
id: jsc:command/openbsd/fdisk
```

```command
id: jsc:command/openbsd/disklabel
```

## Se algo der errado

> [!PROBLEM] O fdisk responde usage: fdisk disk.
> Ele precisa do disco a ler. Digite o nome dele depois, como fdisk wd0.

> [!SEE] jsc:openbsd_install_disk, jsc:openbsd_swap_net_raid
