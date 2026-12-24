---
section: midsoft_installs
order: 200
icon: jsc:cd_rom
---
# Dois sistemas em um computador

Um computador pode ter mais de um sistema, e você escolhe qual vai iniciar cada vez que liga ele: um Frames XP para um programa antigo e um Frames 11 para o resto, ou um Frames e um Linux. Para que escolher, se dá para ter os dois?

Existem dois jeitos de fazer isso. O mais fácil é um disco para cada sistema. O outro é um disco só, com uma partição para cada um, e aí precisa sobrar espaço livre no disco ([](jsc:two_systems_on_a_disk)).

## Instalando o segundo sistema

1. Coloque um segundo disco no computador ([](jsc:disks)), ou deixe espaço livre no primeiro na hora de instalar o primeiro sistema.
2. Abra o instalador do segundo sistema pela mídia dele ([](jsc:installing)).
3. Na página do disco, escolha o disco vazio ou o espaço livre. O instalador já sugere o primeiro lugar em que ele cabe.
4. Termine a instalação e reinicie.

O instalador não mexe no primeiro sistema, a não ser que você mesmo apague o disco ou a partição dele. Um disco guarda até 16 sistemas, desde que caiba cada um, só que um disco com a tabela de partições antiga (MBR) tem no máximo quatro partições.

O último sistema que você instala vira o padrão, aquele que o computador inicia sozinho. Para mudar isso, coloque o outro disco em primeiro lugar na ordem de inicialização, no Setup do firmware ([](jsc:firmware), [](jsc:setup_utility)).

Instalar um sistema que já está no disco não cria uma segunda cópia. O instalador grava de novo os arquivos do sistema e deixa os seus como estão, e é assim que se conserta um sistema estragado.

## Escolhendo na hora de ligar

Quem faz a pergunta depende do sistema que inicia por padrão:

Table: Quem pergunta qual sistema iniciar

| Sistema padrão | Quem pergunta |
| --- | --- |
| Frames | O Midsoft Boot Manager, quando há dois ou mais Frames. Ele só mostra Frames. |
| Linux | O GRUB, que mostra todos os sistemas, os Frames também. |
| FreeBSD, OpenBSD | O carregador de cada um, que só inicia o próprio sistema. |

Então, se você tem um Frames e um Linux, deixe o Linux como padrão, que o GRUB mostra os dois ([](jsc:midsoft_boot_manager)). E sempre resta o [[F12]]: apertado durante o autoteste, ele abre o Menu de Inicialização do firmware, que tem uma linha para cada sistema ([](jsc:boot_menu)).

Um servidor pode desligar os gerenciadores de inicialização, e aí o computador inicia direto o sistema padrão, sem lista nenhuma. A opção é boot.show_boot_menu, no arquivo jscomputers-server.toml.

> [!DEFINE] Gerenciador de inicialização
> O programa que lista os sistemas de um computador para você escolher qual vai iniciar.

> [!DEFINE] Midsoft Boot Manager
> A lista dos Frames de uma máquina, que aparece quando ela liga e tem dois ou mais.

> [!DEFINE] Ordem de inicialização
> A ordem em que o firmware procura um sistema nos discos quando o computador liga. Inicia o primeiro disco que tiver um.

## Se algo der errado

> [!PROBLEM] O computador inicia o sistema errado.
> Escolha o que você quer no gerenciador ou no Menu de Inicialização, ou então mude a ordem de inicialização no firmware ([](jsc:firmware)).

> [!PROBLEM] O instalador diz que não há espaço para o segundo sistema.
> O primeiro ficou com o disco inteiro. Instale o segundo em outro disco, ou abra espaço diminuindo a partição do primeiro com uma ferramenta de disco ([](jsc:disk_tools_of_each_system)).

> [!PROBLEM] O computador inicia direto, sem lista, mesmo tendo dois sistemas.
> Um Frames só mostra outros Frames, então use o [[F12]] para o resto. Se os dois são Frames, a opção boot.show_boot_menu do servidor está desligada.

> [!SEE] jsc:midsoft_boot_manager, jsc:two_systems_on_a_disk, jsc:installing, jsc:firmware
