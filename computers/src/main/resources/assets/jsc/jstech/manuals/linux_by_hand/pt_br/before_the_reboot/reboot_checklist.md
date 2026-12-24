---
section: before_the_reboot
order: 328
---
# O que o sistema novo precisa antes do reboot

Com o sistema novo instalado, é o comando reboot que reinicia a máquina nele. Só que antes disso o shell confere uma lista curta do que o sistema precisa para iniciar. Se faltar alguma coisa, a máquina não reinicia: o shell diz o que falta, e a sua sessão na mídia ao vivo continua aberta.

É isso que acontece no passo do reboot dos dois guias ([](jsc:arch_reboot), [](jsc:gentoo_reboot)). A lista tem duas partes: a que é sempre cobrada, com os passos que toda instalação precisa, e a opcional, com o resto do manual, que só é cobrada quando uma configuração pede.

## Como conferir

1. Fora do sistema novo, digite reboot e aperte [[Enter]].
2. Se aparecer "O sistema novo não vai inicializar:", leia as linhas de baixo.
3. Faça o passo que cada linha diz, de cima para baixo.
4. Digite reboot de novo.

Tentar não custa nada, então você pode digitar reboot a qualquer hora, só para ver o que ainda falta.

## A parte que é sempre cobrada

Cada linha da {{table}} mostra o que falta, a mensagem do shell e o passo que resolve.

Table: O que é sempre cobrado

| O que falta | O shell mostra | O passo que resolve |
| --- | --- | --- |
| O sistema base (Gentoo) | `nenhum sistema base instalado (descompacte o stage 3 de /mnt/cdrom/stages)` | Descompactar o stage 3 no disco ([](jsc:stage_three)). |
| O sistema base (Arch) | `nenhum sistema base instalado (pacstrap)` | Instalar o sistema base com o pacstrap ([](jsc:arch_base_system)). |
| A tabela do que montar (Gentoo) | `nenhum sistema de arquivos raiz em /etc/fstab (blkid, depois escreva a linha)` | Escrever a linha da partição raiz ([](jsc:fstab_by_hand)). |
| A tabela do que montar (Arch) | `nenhuma tabela de sistemas de arquivos (genfstab -U /mnt >> /mnt/etc/fstab)` | Escrever a tabela com o genfstab ([](jsc:arch_fstab)). |
| O kernel (Gentoo) | `nenhum kernel (genkernel all, ou make em /usr/src/linux)` | Compilar e instalar o kernel ([](jsc:kernel_gentoo)). |
| O bootloader (os dois) | `nenhum bootloader (grub-install)` | Instalar o GRUB ([](jsc:arch_bootloader) no Arch, [](jsc:gentoo_bootloader) no Gentoo). |
| A lista do bootloader (os dois) | `nada para o bootloader iniciar (grub-mkconfig -o /boot/grub/grub.cfg)` | Escrever a lista com o grub-mkconfig ([](jsc:arch_grub_config)). |

No Arch, o kernel vem junto com o sistema base. Se a linha do kernel aparecer lá, é porque o pacstrap não terminou: rode ele, e as duas linhas somem.

No Gentoo, a tabela é conferida pelo que está escrito no arquivo. Precisa ter uma linha que não comece com #, com pelo menos três campos, e com uma barra sozinha no segundo. O blkid, que a mensagem cita, é a ferramenta que mostra os dados de cada partição. A tabela que vem no stage 3 só tem comentários, então este item fica na lista até você escrever a linha da raiz. Se o arquivo tem linhas, mas nenhuma é a da raiz, o shell também mostra elas de volta, depois de "/etc/fstab diz:", para você ver o que ele leu. No Arch, o item some assim que o genfstab grava a tabela.

## A parte opcional

Esta parte só é cobrada quando a configuração daquele sistema está ligada no mundo. As duas vêm desligadas, então o normal é cobrar só o básico. Elas se chamam install_by_hand.gentoo_every_step e install_by_hand.arch_every_step, e ficam na configuração do servidor, o arquivo jscomputers-server.toml.

Table: A parte opcional, com a configuração ligada

| O que falta | O shell mostra | O passo que resolve |
| --- | --- | --- |
| Os bind mounts (Gentoo) | `/proc, /sys, /dev e /run não receberam o bind no sistema novo (mount --rbind, --types proc)` | Fazer o bind das quatro pastas ([](jsc:mounting)). |
| O perfil (Gentoo) | `nenhum perfil escolhido (eselect profile list, depois set)` | Escolher um perfil ([](jsc:package_tree_and_world)). |
| A atualização do @world (Gentoo) | `o sistema não foi atualizado (emerge --ask --verbose --update --deep --newuse @world)` | Rodar a atualização que a linha mostra ([](jsc:package_tree_and_world)). |
| O link do kernel (Gentoo) | `/usr/src/linux não aponta para lugar nenhum (eselect kernel set 1)` | Apontar /usr/src/linux para um kernel, com eselect kernel set ([](jsc:kernel_gentoo)). |
| O relógio de hardware (Arch) | `o relógio de hardware não foi ajustado (hwclock --systohc)` | Ajustar o relógio com o hwclock ([](jsc:arch_clock_and_name)). |
| O nome da máquina (os dois) | `a máquina não tem nome (echo <nome> > /etc/hostname)` | Dar um nome à máquina, como está logo abaixo. |

## O nome da máquina

O nome tem de 1 a 15 caracteres, só com letras, números e hífens, e começa com uma letra ou um número. Você dá o nome com o comando hostname, ou escrevendo ele em /etc/hostname, dentro do sistema novo. Os dois valem para a lista.

> [!DEFINE] Lista do reboot
> A lista do que ainda falta no sistema novo, que o shell da mídia monta antes de reiniciar a máquina.

## Se algo der errado

> [!PROBLEM] Um passo que você já fez voltou para a lista.
> Você rodou o pacstrap, ou descompactou o stage 3, de novo depois dele. Isso recomeça o sistema do zero, então refaça os passos que vêm depois.

> [!PROBLEM] hostname: o hostname especificado é inválido
> Use de 1 a 15 letras, números ou hífens, começando por uma letra ou um número.

> [!PROBLEM] hostname: não dá para trocar o hostname da mídia ao vivo
> Entre antes no sistema novo ([](jsc:arch_chroot) no Arch, [](jsc:mounts_and_chroot) no Gentoo), e dê o nome lá.
