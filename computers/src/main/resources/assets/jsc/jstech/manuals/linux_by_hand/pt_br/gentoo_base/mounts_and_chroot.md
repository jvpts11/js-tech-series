---
section: gentoo_base
order: 321
---
# As montagens e o chroot

O sistema novo mora no seu disco, e não na mídia. Para alcançar ele, você monta as partições do disco em pastas da mídia ([](jsc:mounting)). A raiz vai em /mnt/gentoo, e isso você já fez antes de descompactar o stage 3.

Agora falta entrar nele, com o chroot ([](jsc:arch_chroot)). O chroot faz a pasta /mnt/gentoo passar pela /, então tudo o que você digita acontece no sistema novo.

1. Digite lsblk e confira se a raiz está montada em /mnt/gentoo. Se não estiver, digite mount /dev/sda2 /mnt/gentoo e aperte [[Enter]].
2. Só com UEFI (Unified Extensible Firmware Interface), digite mount /dev/sda1 /mnt/gentoo/efi e aperte [[Enter]]. É a partição de sistema EFI, também chamada de ESP.
3. Digite mount --types proc /proc /mnt/gentoo/proc e aperte [[Enter]].
4. Faça o bind das outras três pastas: digite mount --rbind /sys /mnt/gentoo/sys, e depois o mesmo com /dev e com /run.
5. Digite chroot /mnt/gentoo /bin/bash e aperte [[Enter]].
6. Digite source /etc/profile e aperte [[Enter]]. Ele não responde nada.

As pastas /proc, /sys, /dev e /run não são arquivos do disco. Quem enche elas é o kernel, com informações da máquina naquele instante, e um sistema de verdade precisa delas para chegar aos dispositivos. O bind mostra a mesma pasta em um segundo lugar, e assim o sistema novo também enxerga. Aqui você pode pular os binds, a não ser que o servidor cobre todos os passos ([](jsc:reboot_checklist)).

Lá dentro, o prompt vira (chroot) livecd / #, e os comandos agem no sistema novo. Todos os próximos passos, até o bootloader, são digitados ali. Para sair, digite exit, e o shell da mídia volta. Você pode entrar e sair quantas vezes quiser.

## Se algo der errado

> [!PROBLEM] O mount diz "tipo de sistema de arquivos errado, opção inválida, superbloco inválido" para a raiz.
> A partição raiz ainda não tem um ext4. Crie antes: mkfs.ext4 /dev/sda2 ([](jsc:filesystems_and_mkfs)).

> [!PROBLEM] O mount diz "o ponto de montagem não existe" para /mnt/gentoo/efi.
> Monte a raiz antes. A partição de sistema EFI fica dentro dela.

> [!PROBLEM] O mount diz "tipo de sistema de arquivos errado" para a partição EFI.
> Formate essa partição antes: mkfs.fat -F 32 /dev/sda1.

> [!PROBLEM] O mount diz "o ponto de montagem não existe" quando você faz o bind de uma pasta.
> Monte a raiz antes, e só depois faça os binds.

> [!PROBLEM] O chroot diz "não foi possível mudar o diretório raiz" e mostra o caminho.
> O caminho tem que ser exatamente /mnt/gentoo: chroot /mnt/gentoo /bin/bash.

> [!PROBLEM] O chroot diz "falha ao executar o comando '/bin/bash': Arquivo ou diretório inexistente".
> O stage 3 ainda não foi descompactado, ou o disco não está montado. Monte a raiz e descompacte o stage 3 em /mnt/gentoo ([](jsc:stage_three)).

> [!PROBLEM] O bash diz "arch-chroot: comando não encontrado".
> O Gentoo não tem o arch-chroot. Entre com chroot /mnt/gentoo /bin/bash.

> [!SEE] jsc:arch_chroot, jsc:mounting, jsc:stage_three, jsc:gentoo_reboot
