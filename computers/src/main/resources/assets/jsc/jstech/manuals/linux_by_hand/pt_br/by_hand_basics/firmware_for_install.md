---
section: by_hand_basics
order: 301
icon: jsc:motherboard_atx_standard_lga1150
---
# BIOS ou UEFI

Existem dois tipos de firmware, e quem decide qual é o seu é a era da placa-mãe. O mais antigo é a BIOS (basic input/output system), e o mais novo é a UEFI (Unified Extensible Firmware Interface). Você precisa saber qual é o seu porque cada um inicia um disco de um jeito, e isso muda alguns passos da instalação.

> [!DEFINE] BIOS
> O tipo mais antigo de firmware, só com texto ou com um painel azul. Ele inicia o disco pelo comecinho dele.

> [!DEFINE] Partição
> Um pedaço de um disco que o sistema trata como se fosse um disco separado. Um disco pode ter vários.

> [!DEFINE] UEFI
> O tipo mais novo de firmware. Para achar o programa que inicia o sistema, ele lê uma partição pequena do disco, formatada em FAT (File Allocation Table).

A {{table}} mostra o firmware de cada era.

Table: O firmware de cada era

| Era | Firmware | O que a instalação precisa |
| --- | --- | --- |
| Vintage | BIOS em texto | Nada: nenhum dos dois sistemas instala em um computador Vintage. |
| Legacy e Transition | BIOS azul | O disco inteiro: o programa de inicialização fica no próprio disco. |
| Standard, Advanced e Exa | UEFI | Uma partição FAT pequena para o programa de inicialização, criada nos passos do disco. |

Dá para reconhecer pelo autoteste: a BIOS enche a tela de linhas de texto, e a UEFI mostra um logotipo em cima de uma barra.

Em um computador Legacy ou Transition, você digita menos passos. O passo a passo do CD, que é sempre em inglês, avisa logo no começo: "On older firmware the root is the whole disk, /dev/sda, and the steps that say so below are left out." Ou seja, você não divide o disco: cria o sistema de arquivos direto no /dev/sda, e usa /dev/sda onde o passo a passo diz /dev/sda2.

Já em um computador Standard ou mais novo, crie a partição primeiro. O passo a passo marca os passos do firmware moderno, e a ordem deles é: uma tabela nova, uma partição de 512 MB, o tipo dela mudado para EFI System (tipo 1), uma segunda partição com o resto do disco, e por fim a primeira formatada em FAT. O capítulo [Os discos](jsc:preparing_disks) mostra cada um.

Table: O que muda conforme o firmware

| Passo | BIOS | UEFI |
| --- | --- | --- |
| Dividir o disco | Não tem | Duas partições, sda1 e sda2 |
| A raiz | `/dev/sda` | `/dev/sda2` |
| A partição FAT pequena | Não tem | `/dev/sda1` |
| Instalar o bootloader | `grub-install /dev/sda` | `grub-install --efi-directory=`, e a pasta dela |

O bootloader é o próprio programa de inicialização: o firmware roda ele, e ele inicia o sistema ([](jsc:arch_bootloader)).

As teclas são as mesmas nos dois enquanto o computador inicia: [[DEL]] abre o Setup, que são as configurações do firmware, e [[F12]] abre o Menu de Inicialização ([](jsc:firmware)).

## Se algo der errado

> [!PROBLEM] O passo do bootloader é recusado em um computador Standard ou mais novo.
> O programa de inicialização precisa da partição FAT, montada onde aquele passo diz. Crie a partição antes, como mostram os passos do firmware moderno ([](jsc:the_walkthrough)).

> [!SEE] jsc:firmware, jsc:the_systems
