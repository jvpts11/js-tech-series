---
section: gentoo_system
order: 326
---
# Reiniciar no Gentoo

O reboot é o último passo. Antes de iniciar o sistema novo, a máquina confere se ele tem tudo de que precisa. Se você pulou alguma coisa, ela lista o que falta e recusa ([](jsc:reboot_checklist)).

Se você quer dar um nome à máquina, faça isso antes, ainda dentro do sistema novo: digite hostname e o nome, como hostname jgentoo.

1. Digite exit e aperte [[Enter]].
2. Digite cd e aperte [[Enter]].
3. Digite umount -R /mnt/gentoo e aperte [[Enter]]. Ele não responde nada.
4. Digite reboot e aperte [[Enter]].

O que está na primeira tabela é sempre conferido. Cada item que falta aparece com a solução entre parênteses.

A {{table}} mostra o que é sempre conferido.

Table: O que é sempre conferido

| O que falta | O que a máquina diz |
| --- | --- |
| A base | nenhum sistema base instalado (descompacte o stage 3 de /mnt/cdrom/stages) |
| A raiz no fstab | nenhum sistema de arquivos raiz em /etc/fstab (blkid, depois escreva a linha) |
| O kernel | nenhum kernel (genkernel all, ou make em /usr/src/linux) |
| O bootloader | nenhum bootloader (grub-install) |
| O menu do GRUB | nada para o bootloader iniciar (grub-mkconfig -o /boot/grub/grub.cfg) |

Se install_by_hand.gentoo_every_step estiver em true, a máquina confere também o que está na segunda tabela (a {{table}}).

Table: O que é conferido quando todos os passos são pedidos

| O que falta | O que a máquina diz |
| --- | --- |
| Os binds | /proc, /sys, /dev e /run não receberam o bind no sistema novo (mount --rbind, --types proc) |
| O perfil | nenhum perfil escolhido (eselect profile list, depois set) |
| O @world | o sistema não foi atualizado (emerge --ask --verbose --update --deep --newuse @world) |
| O link do kernel | /usr/src/linux não aponta para lugar nenhum (eselect kernel set 1) |
| O nome | a máquina não tem nome (echo <nome> > /etc/hostname) |

O nome é dado dentro do sistema novo, com echo <nome> > /etc/hostname ou com hostname <nome>. Ele começa com uma letra ou um número, tem até 15 caracteres e pode ter hífens.

Quando não falta mais nada, o sistema é gravado no disco, e esse disco passa a ser o primeiro a iniciar. A máquina responde "Instalação concluída. Reiniciando no novo sistema ...". Ela faz o autoteste, o GRUB mostra o Gentoo, e o sistema abre em um prompt com o nome dele. Agora já pode tirar o CD.

Daqui você pode colocar uma área de trabalho e outros programas ([](jsc:building_from_source)), e aprender a usar o prompt no capítulo [O shell](jsc:shell).

## Se algo der errado

> [!PROBLEM] O reboot diz "você está dentro do sistema novo. saia primeiro."
> Digite exit para sair do sistema novo, e depois reboot de novo.

> [!PROBLEM] A máquina diz "O sistema novo não vai inicializar" e lista o que falta.
> Cada item traz a solução entre parênteses. Faça esse passo, e digite reboot de novo.

> [!PROBLEM] A máquina diz "A instalação não pôde ser gravada no disco (sem espaço ou sem disco)."
> O disco tem menos de 4.096 MB livres, ou não está mais no computador. Coloque o disco de volta, ou tire itens dele, e digite reboot de novo.

> [!PROBLEM] O hostname diz "o nome de host especificado é inválido".
> Use até 15 letras, números e hífens, começando por uma letra ou um número.

> [!PROBLEM] O hostname diz "você não pode alterar o nome de host da mídia live".
> Entre antes no sistema novo, com chroot /mnt/gentoo /bin/bash, e só então dê o nome.

> [!SEE] jsc:reboot_checklist, jsc:will_not_boot_messages, jsc:after_reboot_checks
