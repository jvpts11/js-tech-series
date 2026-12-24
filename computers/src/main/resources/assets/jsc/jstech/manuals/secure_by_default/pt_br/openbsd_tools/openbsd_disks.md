---
section: openbsd_tools
order: 414
---
# Os discos: fdisk e disklabel

Um disco do OpenBSD é dividido duas vezes. A tabela do próprio disco, o MBR, dá um pedaço dele ao OpenBSD, e a etiqueta do OpenBSD divide esse pedaço nas partições dele, de a até p ([](jsc:openbsd_install_disk)). Cada ferramenta lê uma das duas, e nenhuma muda nada, então pode rodar sem medo, até num disco em uso.

A {{table}} mostra as duas ferramentas.

Table: As duas ferramentas

| Comando | O que ele mostra |
| --- | --- |
| `fdisk wd0` | O MBR do disco: a geometria e as quatro entradas da tabela, com um asterisco na do OpenBSD quando é por ela que o disco liga. |
| `disklabel -h wd0` | A etiqueta do OpenBSD no disco: o tipo, o modelo, os setores e cada partição, com o tamanho, a posição e o sistema de arquivos. |

Use o nome que o kernel dá ao disco: wd0 é o primeiro disco IDE, e sd0 o primeiro SATA ([](jsc:openbsd_boot_log)).

```command
id: jsc:command/openbsd/fdisk
```

```command
id: jsc:command/openbsd/disklabel
```

## Se algo der errado

> [!PROBLEM] O fdisk só responde como ele deve ser usado.
> Faltou dizer qual disco ele deve ler. Digite o nome dele depois, como em fdisk wd0.

> [!SEE] jsc:openbsd_install_disk, jsc:openbsd_swap_net_raid
