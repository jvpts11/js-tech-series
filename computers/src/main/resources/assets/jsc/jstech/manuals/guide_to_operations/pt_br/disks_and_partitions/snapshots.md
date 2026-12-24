---
section: disks_and_partitions
order: 32
icon: jsc:disk_vaultis_trench_20m
---
# Snapshots

Um snapshot guarda uma partição do jeito que ela está agora, para você poder voltar a esse ponto se algo der errado: um arquivo que você mudou sem querer, uma atualização da qual se arrependeu, itens corrompidos ([](jsc:corruption_and_the_defrag)). Só dois sistemas de arquivos fazem isso ([](jsc:partitions)): o btrfs, em que o Fedora se instala da Standard em diante, e o ZFS, usado pelo FreeBSD e pelo Solarix 10 em diante. O ideal é tirar um antes de mexer em algo que você pode querer de volta.

Quando você volta a um snapshot, os arquivos ficam como eram: os que mudaram voltam atrás, os excluídos reaparecem e os novos somem. Já com os itens é diferente, porque um item nunca pode estar em dois lugares. Os que foram corrompidos voltam bons, na quantidade que a partição tinha na época, mas os que você tirou depois continuam onde estão, e os que você colocou depois continuam lá.

Tirar um snapshot é na hora, e no começo ele não ocupa nada. Com o tempo ele passa a ocupar o que só ele guarda: a versão antiga de cada arquivo que você mudou ou excluiu, e uma cópia boa de cada item que foi corrompido. Isso gasta espaço do disco, então exclua os snapshots de que você não precisa mais. Cada partição guarda no máximo 64.

> [!DEFINE] Snapshot
> Uma partição guardada como ela estava num certo momento, dividindo com a partição de hoje tudo o que não mudou desde então.

## btrfs, no Linux

O comando btrfs subvolume snapshot tira um snapshot, com o caminho que você escolher. A volta só acontece na próxima vez que a máquina ligar: o set-default escolhe o snapshot, e ela monta ele como / ao iniciar de novo.

```session
{"lines": [{"prompt": "[player@fedora ~]$ ", "text": "btrfs subvolume snapshot / /.snapshots/day4", "typed": true}, {"text": "Create a snapshot of '/' in '/.snapshots/day4'"}, {"prompt": "[player@fedora ~]$ ", "text": "btrfs subvolume list /", "typed": true}, {"text": "ID 256 gen 1842 top level 5 path root"}, {"text": "ID 257 gen 1842 top level 5 path home"}, {"text": "ID 258 gen 1842 top level 5 path .snapshots/day4"}, {"prompt": "[player@fedora ~]$ ", "text": "btrfs subvolume set-default 258 /", "typed": true}], "look": "jsc:guide/terminal/bash", "title": "Fedora"}
```

O btrfs filesystem du -s mostra quanto um snapshot guarda e, na coluna Exclusive, quanto só ele guarda, que é o espaço que você ganha ao excluir. Para excluir um, use btrfs subvolume delete com o caminho dele. Se for em outra partição, use o nome do dispositivo dela, como /dev/sdb1.

## ZFS, no FreeBSD e no Solarix

O zfs snapshot tira um snapshot de um pool, com o nome dele depois de uma arroba, e o zfs rollback volta para ele na hora. Se existirem snapshots mais novos, o rollback se recusa, a não ser que você use -r, que joga eles fora.

```session
{"lines": [{"prompt": "root@freebsd:~ # ", "text": "zfs snapshot zroot/usr/home@day4", "typed": true}, {"prompt": "root@freebsd:~ # ", "text": "zfs list -t snapshot", "typed": true}, {"text": "NAME                    USED  AVAIL  REFER  MOUNTPOINT"}, {"text": "zroot/usr/home@day4       0B      -  41.2G  -"}, {"prompt": "root@freebsd:~ # ", "text": "zfs rollback zroot/usr/home@day4", "typed": true}], "look": "jsc:guide/terminal/sh", "title": "FreeBSD"}
```

O pool do próprio sistema se chama zroot no FreeBSD e rpool no Solarix, e os outros levam o rótulo da partição. O zfs destroy exclui um snapshot. No Solarix, a aba Snapshots da Administração do ZFS faz tudo isso numa janela, com Tirar Snapshot e Reverter.

## Se algo der errado

> [!PROBLEM] O disco encheu depois de um snapshot.
> Ele guarda a versão antiga de cada arquivo que você mudou ou excluiu desde então. Exclua os snapshots de que não precisa.

> [!PROBLEM] Você voltou a um snapshot, e os itens que tinha tirado não voltaram.
> Eles estão onde você colocou. Um snapshot só traz de volta os itens que foram corrompidos.

> [!PROBLEM] O comando diz que a partição não é btrfs.
> Só o btrfs e o ZFS guardam snapshots. Se a partição não for a raiz, use o nome do dispositivo dela.

```command
id: jsc:command/linux/btrfs
```

```command
id: jsc:command/freebsd/zfs
```

> [!SEE] jsc:zfs_mirrors, jsc:corruption_and_the_defrag
