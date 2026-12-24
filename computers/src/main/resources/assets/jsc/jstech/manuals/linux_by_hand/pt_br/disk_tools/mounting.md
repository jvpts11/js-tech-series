---
section: disk_tools
order: 307
---
# Como montar os discos

Para mexer nos arquivos de um sistema de arquivos, ele precisa estar montado, ou seja, preso a uma pasta. A partir daí, tudo o que você faz naquela pasta acontece nele. O sistema novo é construído dentro de /mnt, no Arch, ou de /mnt/gentoo, no Gentoo, e é lá que os discos são montados.

Monte a raiz primeiro. Quando dá certo, o mount não responde nada, e esse é o sim dele. Você digita mount, a partição e a pasta. O /dev/ antes do nome é opcional.

Table: Onde cada partição é montada

| Partição | Ponto de montagem, no Arch | Ponto de montagem, no Gentoo |
| --- | --- | --- |
| A raiz | `/mnt` | `/mnt/gentoo` |
| A partição de sistema EFI | `/mnt/boot` | `/mnt/gentoo/efi` |

Esses são os lugares que o passo a passo usa. Nos dois sistemas, a partição de sistema EFI também pode ir para a pasta boot, boot/efi ou efi dentro da raiz, sempre depois da raiz. Guarde qual você escolheu, porque é lá que o bootloader vai ser instalado. E escreva a pasta exatamente assim, sem barra no final.

## Os passos no Arch

1. Digite mount /dev/sda2 /mnt e aperte [[Enter]], para montar a raiz.
2. Digite mount --mkdir /dev/sda1 /mnt/boot e aperte [[Enter]], para montar a partição de sistema EFI.

## Os passos no Gentoo

1. Digite mount /dev/sda2 /mnt/gentoo e aperte [[Enter]], para montar a raiz.
2. Digite mount /dev/sda1 /mnt/gentoo/efi e aperte [[Enter]], para montar a partição de sistema EFI.

Em um computador com BIOS só existe a raiz, e ela é o disco inteiro: digite mount /dev/sda /mnt no Arch, ou mount /dev/sda /mnt/gentoo no Gentoo, e pule o segundo passo.

A pasta da partição de sistema EFI é criada de qualquer jeito, então o --mkdir é opcional. O mount também aceita -o com uma opção depois, como noatime, mas não faz nada com ela.

Para conferir, digite lsblk: a pasta tem que aparecer no fim da linha da partição dela ([](jsc:seeing_the_disks)).

## O bind das pastas da mídia

O manual do Gentoo manda ligar quatro pastas da mídia ao vivo ao sistema novo antes de entrar nele: /proc, /sys, /dev e /run. Um sistema de verdade precisa delas enquanto é configurado. Aqui, o reboot só cobra isso quando a configuração Todos os passos do Gentoo está ligada ([](jsc:the_walkthrough)).

O bind vem depois de montar a raiz. Primeiro você diz a pasta da mídia, e depois a mesma pasta dentro do sistema novo. Quando dá certo, ele também não responde nada.

1. Digite mount --types proc /proc /mnt/gentoo/proc e aperte [[Enter]].
2. Digite mount --rbind /sys /mnt/gentoo/sys e aperte [[Enter]].
3. Digite mount --rbind /dev /mnt/gentoo/dev e aperte [[Enter]].
4. Digite mount --rbind /run /mnt/gentoo/run e aperte [[Enter]].

> [!DEFINE] Bind mount
> Uma pasta da mídia que aparece também dentro do sistema novo, com o mesmo conteúdo.

## Se algo der errado

> [!PROBLEM] mount: uso incorreto
> Faltou uma das duas partes. Digite mount /dev/sda2 /mnt, com a partição e a pasta.

> [!PROBLEM] mount: opção não reconhecida '--rbind/sys'
> Faltou um espaço entre duas palavras, ou essa opção não existe. Digite mount --rbind /sys /mnt/gentoo/sys, com espaço depois de cada parte.

> [!PROBLEM] mount: /mnt/boot: o ponto de montagem não existe.
> A raiz ainda não foi montada, e a partição de sistema EFI vem depois dela. Monte a raiz antes, com mount /dev/sda2 /mnt.

> [!PROBLEM] mount: /mnt/boot: tipo de sistema de arquivos errado em /dev/sda1.
> Essa não é a partição FAT que ele espera. Rode mkfs.fat -F 32 /dev/sda1 antes, e confira o nome.

> [!PROBLEM] mount: /mnt: tipo de sistema de arquivos errado, opção inválida, superbloco inválido em /dev/sda2.
> A raiz ainda não tem um ext4. Rode mkfs.ext4 /dev/sda2 antes.

> [!PROBLEM] mount: /mnt/gentoo: o ponto de montagem não existe.
> Você tentou o bind antes de montar a raiz. Monte a raiz, e depois faça o bind.

> [!PROBLEM] mount: /mnt/data: o ponto de montagem não existe.
> Essa pasta não serve para montar um disco. Use /mnt no Arch ou /mnt/gentoo no Gentoo, ou então a pasta boot, boot/efi ou efi dentro dela.

> [!PROBLEM] mount: /mnt: /dev/sdb1 já montado ou ponto de montagem ocupado.
> A raiz é outra partição, e o sistema base já está nela. Continue com ela. Se você quer mesmo usar outra, comece uma instalação nova, escolhendo o CD de novo na lista do firmware.

> [!PROBLEM] Você montou a partição errada como raiz.
> Enquanto não houver um sistema base nela, basta montar a certa na mesma pasta, que ela entra no lugar. Depois monte a partição de sistema EFI de novo.

> [!SEE] jsc:arch_chroot, jsc:arch_fstab, jsc:when_a_tool_refuses
