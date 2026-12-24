---
section: disks_and_partitions
order: 30
icon: jsc:disk_vaultis_trench_20m
---
# As ferramentas de disco

Uma ferramenta de disco cria, formata, muda de tamanho e exclui as partições de um disco ([](jsc:partitions)). Quase todo sistema já vem com as suas, e como todas leem os mesmos discos, elas sempre concordam sobre o que tem neles. Você só precisa de uma se quiser mexer num disco por conta própria, porque o instalador de um sistema já prepara o disco que vai usar ([](jsc:installing)).

A {{table}} mostra as ferramentas de cada sistema.

Table: As ferramentas de cada sistema

| Sistema | Numa janela | No prompt |
| --- | --- | --- |
| MC-DOS | \- | `FDISK` |
| Frames 95 | \- | `diskpart` |
| Frames XP a 12 | Gerenciamento de Disco | `diskpart` |
| Linux com KDE | KDE Partition Manager | `fdisk -l, lsblk, mkfs` |
| Linux com outros desktops | Discos | `fdisk -l, lsblk, mkfs` |
| UNIX System V | \- | `fdisk` |
| FreeBSD | \- | `gpart show` |
| OpenBSD | \- | `fdisk, disklabel -h` |
| Solarix 10 em diante | Administração do ZFS, só para pools ZFS | `zpool, zfs` |
| Quince System e Quince OS 9 | Apagar Disco, no menu Especial | \- |

O gpart show do FreeBSD e as ferramentas do OpenBSD só mostram os discos, não mudam nada. Se o seu sistema não tem ferramenta, mexa no disco por outro sistema, no mesmo computador ou com o disco em outro.

O Gerenciamento de Disco mostra os volumes numa lista e cada disco como uma barra. Clique com o botão direito num volume para formatar, diminuir, estender ou excluir, e num espaço livre para criar um volume novo. No Frames XP ele não muda o tamanho de um volume, e chama o volume novo de Nova Partição.

O Novo Volume Simples é um assistente de três páginas. A primeira pede o tamanho, entre o mínimo e o máximo que o espaço livre permite. A segunda pergunta se é para formatar, com qual sistema de arquivos, qual rótulo e se a formatação é rápida. A última, Concluindo o Assistente para Novo Volume Simples, mostra o que você escolheu, e o botão Concluir cria o volume. Voltar e Avançar andam entre as páginas. Já o Diminuir Volume mostra o tamanho total antes, o espaço que dá para liberar, a quantidade que você digita e o tamanho total depois. Formatar e Excluir ficam apagados no volume em que o sistema está rodando e na partição EFI, porque esses dois nunca podem ser formatados nem excluídos. O KDE Partition Manager guarda as suas mudanças numa lista de operações pendentes, e só mexe no disco quando você aperta Aplicar. O Discos mostra um disco de cada vez, com os volumes dele numa barra.

## O que nenhuma ferramenta faz

A partição em que o sistema está rodando, e o swap que ele está usando, nunca são excluídos nem formatados. Uma partição também nunca fica menor do que aquilo que ela guarda, e cada sistema de arquivos tem a sua regra para mudar de tamanho, na tabela de [](jsc:partitions): uma ext4 em uso, por exemplo, só aumenta. Um disco só passa de MBR para GPT, ou o contrário, se estiver vazio, e uma tabela de partições nova apaga o disco inteiro.

> [!WARNING] Formatar uma partição, excluir ela ou gravar uma tabela nova apaga tudo o que ela guarda, inclusive os itens da rede.

## Abrindo espaço para um volume novo

1. Abra o Gerenciamento de Disco, ou a ferramenta do seu sistema.
2. Clique com o botão direito no volume e escolha Diminuir Volume.
3. Digite quantos megabytes quer liberar, confira o tamanho total depois da redução e aperte Diminuir.
4. Clique com o botão direito no espaço livre e crie um volume nele.

## No prompt

O FDISK do MC-DOS e o fdisk do UNIX abrem um menu, com as opções de criar uma partição, escolher qual é a ativa, excluir uma ou mostrar todas. O diskpart do Frames recebe comandos num prompt dele mesmo: "list disk", "select disk 1", "list volume" para ver todos os volumes de todos os discos, "select volume 0" e "detail volume" para ver a capacidade e o espaço livre do que você escolheu, depois "create partition primary", "format fs=ntfs quick" e "exit". Ele também tem "extend", "shrink", "active", "convert" e "delete partition". No Linux, mkfs.ext4 /dev/sdb1 formata uma partição, e se recusa a formatar aquela em que o sistema está rodando.

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "mkfs.ext4 /dev/sda1", "typed": true}, {"text": "/dev/sda1 is mounted; will not make a filesystem here!"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

## Se algo der errado

> [!PROBLEM] A ferramenta diz que o volume está em uso.
> É a partição do próprio sistema, ou o swap dele. Para mexer nela, inicie o computador por uma mídia live ou por outro sistema.

> [!PROBLEM] A opção Converter em Disco GPT está apagada.
> O disco ainda tem partições. Exclua todas antes, ou grave uma tabela nova, que apaga o disco.

```command
id: jsc:command/frames/diskpart
```

```command
id: jsc:command/mc_dos/fdisk
```

```command
id: jsc:command/linux/fdisk
```

```command
id: jsc:command/linux/lsblk
```

```command
id: jsc:command/linux/mkfs.ext4
```

```command
id: jsc:command/unix/fdisk
```

```command
id: jsc:command/freebsd/gpart
```

```command
id: jsc:command/openbsd/disklabel
```

> [!SEE] jsc:partitions, jsc:two_systems_on_a_disk
