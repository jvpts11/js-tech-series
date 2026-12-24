---
section: disks_and_partitions
order: 34
icon: jsc:disk_vaultis_trench_20m
---
# Swap e o arquivo de paginação

Quando os programas querem mais memória do que o computador tem, o sistema empresta um pedaço do disco para eles. No Linux, nos BSD e no UNIX isso se chama swap, e no Frames, arquivo de paginação. O computador conta a memória e o swap como se fossem uma coisa só, então cabem mais programas abertos. Você não precisa configurar nada, porque cada sistema cuida disso na instalação ou ao iniciar. Só o MC-DOS, o MC-NET e os sistemas da Quince não têm nenhum dos dois: neles, a memória é tudo o que existe ([](jsc:memory)).

O preço é a velocidade: a parte de um programa que foi parar no swap roda mais devagar, e quanto mais devagar depende do disco em que o swap está.

Table: A velocidade da parte que está no swap

| Disco | Velocidade |
| --- | --- |
| Disco rígido (HDD) | Um quarto da velocidade normal |
| SSD | 60% da velocidade normal |
| NVMe | 90% da velocidade normal |

O Frames escolhe o tamanho do arquivo de paginação toda vez que inicia: uma vez e meia a memória no Frames 95 e no XP, e o mesmo tamanho da memória do Frames 7 em diante. Esse arquivo ocupa espaço no disco do sistema como qualquer outro. Já os outros sistemas usam uma partição só para o swap, que o instalador cria do tamanho da memória, se tiver espaço no disco ([](jsc:partitions)). Se a máquina tiver mais de uma, ela usa todas.

> [!DEFINE] Swap
> O espaço em disco que um sistema empresta para os programas quando a memória acaba.

> [!DEFINE] Arquivo de paginação
> O swap do Frames: um arquivo no disco do sistema.

## Onde ver

Table: Onde ver o swap em cada sistema

| Sistema | Onde |
| --- | --- |
| Frames XP | Na guia Desempenho do Gerenciador de Tarefas, em Uso do Arq. Pag., e na Carga de confirmação, na barra de status |
| Frames 10 a 12 | Na página Memória do Gerenciador de Tarefas, com quanto de cada programa está no arquivo de paginação |
| Linux com desktop | Na linha Swap do Monitor do Sistema |
| Linux | `free -h, swapon --show, top` |
| FreeBSD | `swapinfo, sysctl vm.swap_total` |
| OpenBSD e NetBSD | `swapctl -l` |

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "swapon --show", "typed": true}, {"text": "NAME      TYPE      SIZE USED PRIO"}, {"text": "/dev/sda2 partition    4G   0B   -2"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

## Se algo der errado

> [!PROBLEM] Os programas ficam lentos quando tem muita coisa aberta.
> Uma parte deles está no swap. Coloque mais memória, ou um disco mais rápido para o swap.

> [!PROBLEM] Um programa não abre por falta de memória.
> A memória e o swap já estão todos ocupados. Feche algum programa, ou coloque mais memória.

```command
id: jsc:command/linux/free
```

```command
id: jsc:command/linux/swapon
```

```command
id: jsc:command/freebsd/swapinfo
```

> [!SEE] jsc:memory, jsc:system_monitor_and_task_manager
