---
section: quince_systems_section
order: 355
---
# Os sistemas da Quince

A Quince faz os próprios computadores e os próprios sistemas para eles. Cada sistema roda só nos processadores para os quais foi feito: um sistema para PowerPC, por exemplo, não instala num processador Integra. Os computadores dela estão em [](jsc:quince_computers).

> [!DEFINE] Quince System
> O primeiro sistema da Quince, para o Russet 128K e o processador 68k dele.

> [!DEFINE] Quince OS 9
> O último dos sistemas clássicos, para o PowerPC dos PowerQ G3 e G4.

> [!DEFINE] Quince OS X
> O sistema que veio depois, para PowerPC e para processadores Integra.

> [!DEFINE] Quince OS X Server
> O Quince OS X para servidores, com o Server Admin para cuidar dos serviços.

> [!DEFINE] quinceOS
> O sistema para o Q1, o Q2 e o Q3, os chips da própria Quince.

> [!DEFINE] quinceOS 30
> O sistema mais novo da Quince, da era Exa, para os chips dela.

Pegue o mais novo que a era e o processador da sua máquina aceitarem ({{table}}). Todos abrem direto na área de trabalho.

Table: Os sistemas

| Sistema | Primeira era | Processadores | Disco | Memória |
| --- | --- | --- | --- | --- |
| Quince System | Vintage | 68k | 1 MB | 1 MB |
| Quince OS 9 | Legacy | PowerPC | 400 MB | 32 MB |
| Quince OS X | Legacy | PowerPC, x86-64 | 2.048 MB | 128 MB |
| Quince OS X Server | Transition | x86-64, ARM64 | 4.096 MB | 256 MB |
| quinceOS | Advanced | ARM64 | 16.384 MB | 4.096 MB |
| quinceOS 30 | Exa | ARM64 | 24.576 MB | 8.192 MB |

O Quince System e o Quince OS 9 são os sistemas clássicos. O kernel deles, o quince_classic, deixa um programa rodar até ele passar a vez para o próximo, e não existe linha de comando: tudo é feito com o mouse. Já o Quince OS X, o Server dele e o quinceOS rodam no kernel wallace, que é um UNIX por baixo, com Terminal e o shell zsh. É por causa desse UNIX que a Quince tem um capítulo neste manual.

> [!DEFINE] Sistema clássico
> O Quince System ou o Quince OS 9: sem linha de comando, e com a memória dada em blocos fixos.

O Quince OS X traz o Champollion, que roda num processador x86-64 um programa feito para PowerPC, na metade da velocidade. O Quince OS X Server e o quinceOS trazem o Champollion 2, que roda programas x86-64 nos chips da Quince a quatro quintos da velocidade ([](jsc:processors)).

Table: Como cada um formata o disco

| Sistema | Sistema de arquivos |
| --- | --- |
| Quince System | HFS |
| Quince OS 9 | HFS+ |
| Quince OS X e o Server dele | HFS+ (Journaled) |
| quinceOS | APFS |

## Se algo der errado

> [!PROBLEM] O instalador não oferece o sistema.
> O processador do computador não é um dos que ele roda. Instale num Quince com o processador certo.

> [!PROBLEM] Um programa não roda, mesmo sendo feito para Quince.
> Ele foi feito para o outro tipo de processador, e este sistema não traz tradutor para ele. Procure uma cópia mais nova do programa, ou use um sistema mais novo.

> [!SEE] jsc:the_systems, jsc:quince_installing, jsc:quince_desktop
