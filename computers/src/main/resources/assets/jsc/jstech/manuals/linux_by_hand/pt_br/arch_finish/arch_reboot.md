---
section: arch_finish
order: 316
icon: jsc:cd_rom
---
# Conferir e reiniciar

Antes de reiniciar, a máquina confere se o sistema novo tem tudo para iniciar. Se faltar alguma parte, ela diz qual é, e recusa o reboot até você resolver.

Quando está tudo certo, o sistema novo é copiado para o disco que está em /mnt, e a máquina reinicia já nele. Vão junto a tabela de sistemas de arquivos que você escreveu, a lista de boot, o nome que você escolheu e os programas que você pediu com pacman -S.

1. Digite exit e aperte [[Enter]]. O prompt volta a ser o da mídia ao vivo.
2. Digite umount -R /mnt e aperte [[Enter]]. Ele não responde nada.
3. Digite reboot e aperte [[Enter]].

Deu certo se aparecer "Instalação concluída. Reiniciando no novo sistema ...". O computador faz o autoteste, o GRUB mostra Arch Linux, e o sistema abre em um prompt com o nome que você deu à máquina. Daqui para a frente ele inicia pelo próprio disco, então já pode tirar o CD.

A {{table}} mostra o que a máquina confere.

Table: O que a máquina confere

| O que falta | A mensagem que aparece |
| --- | --- |
| O sistema base | `nenhum sistema base instalado (pacstrap)` |
| A tabela de sistemas de arquivos | `nenhuma tabela de sistemas de arquivos (genfstab -U /mnt >> /mnt/etc/fstab)` |
| O bootloader | `nenhum bootloader (grub-install)` |
| A lista de boot | `nada para o bootloader iniciar (grub-mkconfig -o /boot/grub/grub.cfg)` |

As imagens de boot não entram nessa lista. Já se o servidor estiver com a configuração Todos os passos do Arch ligada, entram também o relógio de hardware e o nome da máquina ([](jsc:arch_clock_and_name)).

Quando falta alguma parte, o reboot para e mostra a lista:

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "reboot", "typed": true}, {"text": "The new system will not boot:"}, {"text": "  - no bootloader (grub-install)"}, {"text": "  - nothing for the bootloader to start (grub-mkconfig -o /boot/grub/grub.cfg)"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Nesse caso, faça cada passo da lista, que está neste capítulo, e tente o reboot de novo.

## E agora?

O seu Arch Linux inicia em um prompt, sem janelas. A partir daqui você pode instalar uma área de trabalho ([](jsc:install_a_desktop)) e outros programas com o pacman ([](jsc:arch_pacman_in_system)), desde que o computador esteja em uma rede com um Mirror. Para aprender a usar o prompt em si, leia o capítulo [O shell](jsc:shell).

## Se algo der errado

> [!PROBLEM] Aparece "reboot: você está dentro do sistema novo. saia primeiro."
> Você ainda está dentro do sistema novo. Digite exit, e depois reboot.

> [!PROBLEM] Aparece "O sistema novo não vai inicializar:" e a lista do que falta.
> Faça cada passo da lista, e tente o reboot de novo.

> [!PROBLEM] Aparece "A instalação não pôde ser gravada no disco (sem espaço ou sem disco)."
> O disco que está em /mnt tem menos de 2.048 MB livres, ou não está mais no computador. Coloque o disco de volta, ou tire itens dele, e digite reboot de novo.

> [!SEE] jsc:when_reboot_refuses
