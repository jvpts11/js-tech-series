---
section: shell_commands
order: 256
---
# Discos, swap e snapshots

Estes comandos mostram como os discos do computador estão divididos, dão um sistema de arquivos a uma partição, mostram o swap e guardam snapshots. Você vai precisar deles para um segundo disco, para um computador sem área de trabalho, ou para descobrir por que falta memória. Cada sistema já vem com os seus: o que é uma partição e o que é um sistema de arquivos está em [](jsc:partitions).

## Linux

O lsblk lista os discos com as partições em árvore, cada uma com o tamanho e a pasta em que está; já o lsblk -f mostra o sistema de arquivos de cada uma. O fdisk -l mostra a tabela de partições completa de cada disco. Nenhum dos dois muda nada. Para criar, redimensionar ou apagar partições, use o KDE Partition Manager ou o Discos, na área de trabalho ([](jsc:disk_tools_of_each_system)).

Para formatar uma partição pelo prompt:

1. Digite lsblk e ache a partição, como a sdb1, que é a primeira do segundo disco.
2. Tire de lá o que você quer guardar, porque formatar apaga tudo.
3. Digite o mkfs do sistema de arquivos que você quer e a partição, como em mkfs.ext4 /dev/sdb1.
4. Digite lsblk -f para ver o novo sistema de arquivos dela.

```command
id: jsc:command/linux/fdisk
```

```command
id: jsc:command/linux/lsblk
```

Cada mkfs formata uma partição com o sistema de arquivos que está no nome dele, e recusa aquela de onde o sistema está rodando. O ext4 é o normal no Linux ([](jsc:file_commands)), o btrfs é o que guarda snapshots, e o vfat, o exfat e o ntfs são os que o Frames também lê.

```command
id: jsc:command/linux/mkfs.ext3
```

```command
id: jsc:command/linux/mkfs.ext2
```

```command
id: jsc:command/linux/mkfs.xfs
```

```command
id: jsc:command/linux/mkfs.btrfs
```

```command
id: jsc:command/linux/mkfs.vfat
```

```command
id: jsc:command/linux/mkfs.exfat
```

```command
id: jsc:command/linux/mkfs.ntfs
```

O free -h mostra a memória e o swap, o swapon --show, as partições de swap, e o top, o que está rodando e quanto disso está no swap ([](jsc:swap)). O btrfs tira e guarda os snapshots de uma partição btrfs ([](jsc:snapshots)).

```command
id: jsc:command/linux/free
```

```command
id: jsc:command/linux/swapon
```

```command
id: jsc:command/linux/top
```

```command
id: jsc:command/linux/btrfs
```

## FreeBSD e Solarix

O gpart show mostra as tabelas de partições. O zfs tira, lista e desfaz até um snapshot de um pool ZFS, e o zpool faz o scrub de um pool e mostra o que o espelho dele consertou ([](jsc:zfs_mirrors)). O Solarix também tem esses dois, do Solarix 10 em diante. O swapinfo e o sysctl vm.swap_total mostram o swap.

```command
id: jsc:command/freebsd/gpart
```

```command
id: jsc:command/freebsd/zfs
```

```command
id: jsc:command/freebsd/zpool
```

```command
id: jsc:command/freebsd/swapinfo
```

```command
id: jsc:command/freebsd/sysctl
```

## OpenBSD e UNIX

No OpenBSD, o fdisk mostra o Master Boot Record, e o disklabel -h, as partições do próprio sistema dentro dele. No UNIX System V, o fdisk abre um menu que cria e apaga partições e escolhe a ativa, que é a partição de onde a máquina inicia. Nada é gravado até você escolher Sair.

```command
id: jsc:command/openbsd/fdisk
```

```command
id: jsc:command/openbsd/disklabel
```

```command
id: jsc:command/unix/fdisk
```

## Se algo der errado

> [!PROBLEM] O mkfs diz que a partição está montada e que não será criado um sistema de arquivos ali.
> É a partição de onde o sistema está rodando, ou o swap dele. Formate outra, ou inicie o computador por uma mídia ao vivo.

> [!PROBLEM] O mkfs diz que o arquivo não existe e nenhum tamanho foi especificado.
> Não existe partição com esse nome. Digite lsblk e use uma das que ele mostra: uma partição termina com um número, como sdb1.

> [!PROBLEM] Um disco novo aparece no lsblk sem nenhuma partição embaixo.
> Ele está vazio. Crie uma partição nele primeiro, com a ferramenta de discos da sua área de trabalho ([](jsc:disk_tools_of_each_system)).

> [!PROBLEM] O btrfs diz que uma partição não é um sistema de arquivos btrfs.
> Só uma partição btrfs guarda snapshots. O lsblk -f mostra o sistema de arquivos de cada uma.

> [!PROBLEM] O zfs diz que o dataset não existe.
> Escreva o nome do pool como o zpool status mostra: zroot é o do próprio sistema.

> [!SEE] jsc:partitions, jsc:disk_tools_of_each_system, jsc:file_commands
