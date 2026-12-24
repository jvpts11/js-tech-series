---
section: before_the_reboot
order: 330
---
# Quais arquivos chegam ao sistema instalado

Boa parte da instalação à mão são arquivos que você digita ou edita no shell da mídia: a tabela, o nome, o kernel, a lista do bootloader. Mas nem todos vão para o sistema instalado. O que a lista do reboot confere são os passos que você fez, e, no Gentoo, também a tabela que você escreveu.

Enquanto você trabalha, tudo isso fica na pasta raiz do sistema novo, dentro da sessão da mídia: /mnt no Arch, e /mnt/gentoo no Gentoo.

## O que vai para o disco

Table: O que a instalação copia para o disco

| Arquivo | Vai para o disco? |
| --- | --- |
| O nome da máquina | Sim: o que você escolheu. |
| Os pacotes que você pediu | Sim. |
| `/etc/fstab` | Sim: é a tabela do que montar. |
| `/etc/portage/make.conf` | Sim: são as opções de compilação (Gentoo). |
| `/boot/grub/grub.cfg` | Sim: é a lista do bootloader. |
| O arquivo do kernel que você instalou (/boot/vmlinuz-6.11.5-gentoo-x86_64 no Gentoo, /boot/vmlinuz-linux no Arch) | Não: o sistema instalado tem o dele, explicado abaixo. |
| Qualquer outro arquivo que você escreveu | Não: escreva de novo com o sistema rodando. |

Depois a instalação coloca os arquivos do próprio sistema, que são os mesmos não importa o que você digitou. O kernel dele fica em /boot/vmlinuz, e o sisteminha com que ele começa, em /boot/initrd.img.

Dá para ler no sistema instalado os arquivos que foram copiados. Digite cat /etc/fstab, ou cat /boot/grub/grub.cfg, e lá está o que você fez à mão. Só tome cuidado para não apagar esses dois, porque sem eles o sistema não inicia ([](jsc:after_reboot_checks)).
