---
section: starting_a_computer
order: 4
icon: jsc:motherboard_atx_standard_lga1150
---
# O firmware: a BIOS e a UEFI

O firmware fica gravado na placa-mãe, e não num disco, então ele já está lá antes de qualquer sistema. É o primeiro programa que roda quando o computador liga: ele confere as peças ([](jsc:turning_on)), procura os discos e as unidades e passa a vez para um sistema. Se não achar nenhum, ele fica na tela esperando você.

O tipo dele depende da era da placa-mãe. As placas mais antigas têm uma BIOS e as mais novas têm uma UEFI, mas as duas são firmware e fazem o mesmo trabalho. O que muda é a cara dele em cada era:

Table: O firmware de cada era

| Era | O firmware na tela |
| --- | --- |
| Vintage | Uma BIOS só de texto: um menu em letras maiúsculas na tela de tubo. |
| Legacy | Uma BIOS azul: letras amarelas no azul, com uma barra vermelha na linha escolhida. |
| Transition | Uma BIOS cinza, com abas no alto. |
| Standard | Uma UEFI com desenhos: o Modo EZ mostra a máquina inteira num painel só. |
| Advanced | Uma UEFI gamer, preta e vermelha, com mostradores. |
| Exa | Uma UEFI em titânio e ciano, que pergunta o que você quer iniciar. |

As máquinas da Sun, da Pakard, da IMB e da Quince são a exceção: essas casas escreveram o próprio firmware, e um Mainframe é uma delas. Veja [](jsc:house_firmware).

Uma placa também pode estar sem firmware nenhum, e nesse caso a dica dela avisa. Toda placa montada numa Bancada de Eletrônica sai assim; já as que você acha em construções abandonadas, compra de um aldeão ou pega no criativo vêm com o firmware gravado. Um computador feito com uma placa vazia liga, gira as ventoinhas e mais nada: não faz autoteste, não dá imagem, e o monitor diz que a placa-mãe não tem firmware. Quem grava o firmware é a Pré-Instaladora, na placa solta ou no computador já montado ([](jsc:computer_making_machines)).

Você encontra o firmware em três lugares: no autoteste, toda vez que o computador liga ([](jsc:turning_on)); no Menu de Inicialização, onde você escolhe o que iniciar só daquela vez ([](jsc:boot_menu)); e no Setup, onde ficam os ajustes dele ([](jsc:setup_utility)).

A ordem de inicialização é a ordem em que o firmware tenta os discos. Para mudar, coloque o disco que você quer em primeiro no Setup ([](jsc:setup_utility)).

```drawing jsc:firmware 97 A BIOS de texto de uma placa Vintage, no menu dela.
{"look":"vintage"}
```

```drawing jsc:firmware 97 A UEFI de uma placa Standard, no Modo EZ.
{"look":"standard"}
```

```drawing jsc:firmware 97 A UEFI de uma placa Exa, perguntando o que iniciar.
{"look":"exa"}
```

> [!DEFINE] Ordem de inicialização
> A ordem em que o firmware tenta os discos quando o computador liga. Vale o primeiro disco que tiver um sistema.

O Menu de Inicialização ([](jsc:boot_menu)) faz essa mesma escolha, só que para uma vez só. O disco escolhido lá não fica guardado, então na próxima vez volta a valer a ordem do Setup.

Um disco com dois sistemas pode mostrar um menu antes de iniciar. Veja [Dois sistemas em um computador](jsc:two_systems).

O Setup também lista tudo o que o firmware achou na máquina e diz a temperatura dela. Num servidor com controladora de armazenamento, é nele que você define o array dos discos ([](jsc:raid_arrays)). E num computador montado por você, é nele que você ajusta a velocidade do processador ([](jsc:overclocking)).

> [!DEFINE] BIOS
> Basic Input/Output System, o tipo mais antigo de firmware. É o das placas Vintage, Legacy e Transition.

> [!DEFINE] UEFI
> Unified Extensible Firmware Interface, o tipo mais novo de firmware. É o das placas Standard, Advanced e Exa.

## Se algo der errado

> [!PROBLEM] As ventoinhas giram, e o monitor diz que a placa-mãe não tem firmware.
> A placa está vazia. Leve o computador, ou só a placa, até uma Pré-Instaladora ([](jsc:computer_making_machines)).

> [!PROBLEM] A tela diz que não há nada para iniciar, com palavras que mudam conforme a era.
> Nenhum disco tem sistema ainda, e não há mídia de instalação em nenhuma unidade. Coloque uma e inicie por ela ([](jsc:installing)). As palavras de cada era estão na página sobre isso ([](jsc:no_bootable_device)).

> [!PROBLEM] Um disco não aparece na lista.
> Ou ele não está ligado ao computador, ou a mídia está na unidade errada: disquete vai na Unidade de Disquete, e CD vai na Unidade de CD ([](jsc:drives)).

> [!PROBLEM] O computador inicia pelo disco errado.
> Coloque o disco certo em primeiro no Setup, ou escolha ele no Menu de Inicialização ([](jsc:setup_utility)).
