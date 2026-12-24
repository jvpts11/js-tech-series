---
section: by_hand_basics
order: 300
---
# O que você precisa

Você precisa de quatro coisas antes de começar, e uma rede não é nenhuma delas, porque o CD já traz o sistema base inteiro. Se faltar uma, a máquina recusa e diz qual é, então a tabela mostra de onde vem cada coisa e o que aparece na tela sem ela.

> [!DEFINE] Firmware
> O programa da placa-mãe que liga o computador, antes de qualquer sistema rodar.

> [!DEFINE] Era
> Uma geração de hardware, como Vintage, Legacy ou Standard. A era de um computador é a da placa-mãe dele.

> [!DEFINE] Mainframe
> O computador que comanda uma rede, ou seja, todos os computadores e dispositivos ligados a ele por cabo de dados. É ele que hospeda os serviços da rede, como o Mirror.

Antes de tudo, o computador tem que ser da era Legacy ou mais nova. O que conta é a era da placa-mãe, e não a das peças que você coloca nela. Um computador Vintage não instala nenhum dos dois. Já o tipo de computador não importa: serve um Computador Pessoal, um servidor ou até um Mainframe.

A {{table}} mostra tudo o que você precisa.

Table: O que você precisa

| O quê | De onde vem | Se faltar |
| --- | --- | --- |
| Uma placa-mãe da era Legacy ou mais nova | É a placa-mãe do computador. | O firmware recusa: "O Arch Linux precisa de hardware da era Legacy ou mais recente; esta máquina é da era Vintage." |
| Um processador x86, e os de 64 bits também valem | Quase todos são. Os dos Quince mais antigos, os SPARC e os Itanic não são. | O firmware recusa: "O Arch Linux é feito para processadores x86; o processador desta máquina é PowerPC." |
| Um disco com espaço para o sistema: 2.048 MB livres para o Arch Linux, 4.096 MB para o Gentoo | Fica nos slots de disco do computador, que se chamam sda, sdb e assim por diante, na ordem. | `fdisk: não foi possível abrir /dev/sdb: Arquivo ou diretório inexistente` |
| O CD do Arch Linux ou do Gentoo, em uma unidade ligada ao computador | Uma Unidade de CD lê ele, e uma de DVD ou de Blu-ray também ([](jsc:drives)). | O firmware diz: "Nenhuma mídia de instalação está em uma unidade conectada a esta máquina." |

O disco não precisa estar vazio. O sistema novo entra ao lado do que já está lá, então os seus itens ficam, e outro sistema que esteja nele também. E nada disso muda até o reboot do final.

## De onde vem o CD

Quem vende ele é o Programador ([](jsc:computer_villagers)). Do nível Aprendiz em diante, ele pode oferecer um sistema da era Legacy por 16 esmeraldas, escolhido por sorteio, então talvez você tenha que falar com mais de um até achar o Arch Linux ou o Gentoo. Nos baús das construções abandonadas esses dois não aparecem, porque nenhum deles vem com janelas. Depois que você tem um CD, o Easy Disc Creator faz cópias dele ([](jsc:easy_disc_creator)). No criativo, os CDs estão na aba J's Computers - Legacy.

Também dá para instalar sem CD nenhum. Se um Mirror da sua rede tem a imagem de boot do sistema, o firmware abre esse mesmo shell pela rede ([](jsc:network_boot)).

> [!DEFINE] Mirror
> O repositório de pacotes da rede: um Mirror Server rodando em um dos computadores dela ([](jsc:mirror)). É de lá que todo gerenciador de pacotes da rede instala.

O Mirror só entra na história para o que o CD não tem: uma área de trabalho, outros programas e versões mais novas da base. Se a sua rede não tem um, instale só o sistema base agora e coloque o resto depois. A própria máquina que você está instalando pode virar o Mirror mais tarde, e quem enche ele é este mesmo CD, que traz as áreas de trabalho do sistema ([](jsc:mirror)).

## Como iniciar pelo CD

1. Coloque o CD na unidade e ligue o computador.
2. Se o computador ainda não tem sistema, o Setup do firmware abre sozinho. Se já tem um, aperte [[F12]] durante o autoteste para abrir o Menu de Inicialização ([](jsc:boot_menu)).
3. Escolha o CD, que aparece na lista como Arch Linux (live) ou Gentoo (live).

A máquina reinicia, faz o autoteste de novo, e aí abre o shell da mídia. Deu certo quando a última linha da tela é root@archiso ~ #, no Arch Linux, ou livecd ~ #, no Gentoo. Antes de seguir, descubra qual firmware o seu computador tem, porque alguns passos dependem disso ([](jsc:firmware_for_install)).

## Se algo der errado

> [!PROBLEM] A lista do firmware mostra "era Legacy ou mais recente" ao lado da mídia.
> Esta máquina é mais antiga do que a mídia pede. Coloque no computador uma placa-mãe da era Legacy ou mais nova.

> [!PROBLEM] A lista do firmware mostra "para processadores x86" ao lado da mídia.
> O processador desta máquina é de outro tipo. Use um computador com processador x86.

> [!PROBLEM] O firmware diz que não há mídia de instalação em uma unidade conectada.
> Coloque o CD em uma Unidade de CD e ligue essa unidade ao computador ([](jsc:drives)).

> [!PROBLEM] O shell diz que o disco não existe.
> Coloque um disco em um slot de disco. Depois digite lsblk para ver quais discos o shell enxerga ([](jsc:disks)).

> [!PROBLEM] Uma área de trabalho ou outro programa não instala, e o Mirror não responde.
> Termine a instalação sem ele, já que o sistema base vem do CD. Depois ligue o computador a uma rede que tenha um Mirror ([](jsc:mirror)) e instale o programa.

> [!SEE] jsc:disks, jsc:drives, jsc:mainframes
