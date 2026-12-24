---
section: psg_computer_first
order: 2
icon: jsc:mono_i_monitor
---
# Montando tudo

1. Passe a placa-mãe pela Pré-Instaladora, que grava o firmware nela, como a próxima seção explica.
2. Coloque o gabinete no chão e abra a janela dele: tem um lugar para cada peça.
3. Coloque a placa-mãe, o processador com o cooler, a memória, a placa de vídeo, o disco e a fonte ([](jsc:first_computer)).
4. Encoste o monitor no gabinete, e a Unidade de Disquete do lado.
5. Ligue o gabinete na sua energia.

## O firmware

> [!DEFINE] Firmware
> O programinha gravado na própria placa-mãe, que testa as peças quando você liga o computador e carrega o sistema do disco.

Uma placa-mãe feita na sua bancada sai sem firmware nenhum: o computador só gira as ventoinhas, e a janela dele mostra SEM FIRMWARE. Quem grava é a Pré-Instaladora: deixe a placa solta no Suporte de Placa dela antes de colocar no gabinete, ou coloque o computador inteiro no Berço. A Pré-Instaladora é uma máquina pequena da cadeia, feita com materiais da era Vintage, e a tela do console dela é uma tela de tubo da Linha de Telas ([](jsc:computer_making_machines)).

Já uma placa-mãe comprada ou achada vem com o firmware gravado.

## O primeiro sistema

Programa não se crafta: um sistema vem num disquete de instalação, que você acha ou compra ([](jsc:psg_shortcuts)). Em compensação o disquete nunca se gasta, então um só instala todos os computadores que você montar.

1. Coloque o disquete do sistema na Unidade de Disquete.
2. Aperte o botão de ligar, na frente do gabinete.
3. Aperte [[F12]] enquanto ele liga, escolha o disquete no Menu de Inicialização e siga o instalador ([](jsc:installing)).

O MC-DOS precisa de 4 MB de disco e 1 MB de memória, e o UNIX System V de 10 MB de disco e 2 MB de memória. O disco de 20 MB e a SIMM-4 dão conta de qualquer um dos dois. No fim, tire o disquete: o computador passa a ligar pelo próprio disco, e um prompt fica lá piscando, à sua espera.

## Se algo der errado

> [!PROBLEM] A janela diz SEM FIRMWARE.
> A placa-mãe ainda não tem firmware. Tire ela do gabinete e passe pela Pré-Instaladora.

> [!PROBLEM] O botão liga, mas o computador não funciona.
> A montagem foi recusada, porque uma peça não combina com outra. Os testes da janela dizem qual ([](jsc:build_refusals)).

> [!PROBLEM] O computador liga e diz que não achou nenhum sistema.
> O disquete não está na unidade, ou a unidade não encosta no gabinete nem tem cabo até ele. Ligue ela e tente de novo ([](jsc:no_bootable_device)).

> [!SEE] jsc:first_computer, jsc:installing, jsc:computer_making_machines
