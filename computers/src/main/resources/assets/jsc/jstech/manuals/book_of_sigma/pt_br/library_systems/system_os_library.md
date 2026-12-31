---
section: library_systems
order: 475
---
# System.OS: um sistema operacional só seu

Dá para escrever um sistema operacional só seu em Sigma#, e dar boot nele em qualquer computador da era dele. Ele é uma classe que implementa ISystem, do namespace System.OS. A máquina roda essa classe como o processo 1, e cuida de desenhar as telas, os arquivos e as janelas por ela, então até uma máquina fraca dá conta.

Esta página fala dessa classe. Também dá para fazer um sistema em partes, como um de verdade, com setor de boot, kernel e drivers em Sigma ([](jsc:player_os_parts)).

> [!DEFINE] Sistema
> A classe que implementa ISystem: ela diz o que o sistema é, e os eventos dela comandam a máquina.

> [!DEFINE] Kernel
> As regras do sistema: como ele divide o processador, o sistema de arquivos, os drivers, o que ele faz quando a memória acaba, e o shell.

## O que um sistema declara

A {{table}} mostra o que um sistema declara.

Table: O que um sistema declara

| Propriedade | O que diz |
| --- | --- |
| `Name, Version, Author` | O nome do sistema, a versão e quem escreveu, em texto. |
| `Era` | A era de hardware mais antiga em que ele instala. |
| `Isa` | O conjunto de instruções para o qual ele é compilado. |
| `MemoryMb` | A memória que ele reserva para si, em megabytes (MB). |
| `Kernel` | Um dos kernels do mod, ou um só do sistema. |

Cada uma é escrita com => e um valor que o compilador já conhece: um escrito ali mesmo, ou um que a biblioteca tem. É lendo esses valores que o compilador sabe o que é o sistema antes de ele rodar.

A {{table}} mostra os eventos de um sistema:

Table: Os eventos de um sistema

| Evento | Quando roda |
| --- | --- |
| `OnBoot()` | Uma vez, quando a máquina inicia. Ele precisa chamar Boot.Done, que avisa que o sistema está no ar. |
| `OnTick()` | A cada tick, enquanto o sistema está no ar. |
| `OnInput(InputEvent e)` | Quando alguém aperta uma tecla, digita uma letra, move o mouse ou clica na tela do próprio sistema. |
| `OnShutdown()` | Uma vez, quando a máquina desliga. |
| `int OnSchedule(List<int> ready)` | Opcional, em um kernel só do sistema. Roda antes de cada fatia, e recebe os números dos processos prontos para rodar. Devolve o número do próximo. |
| `int OnOutOfMemory(string asker, int mb)` | Opcional, em um kernel só do sistema. Roda quando um programa pede mais memória do que a máquina tem. Devolve Memory.Refuse, Memory.GoDown ou o número de um processo para encerrar. |

Para escolher a era e o conjunto de instruções, use estes membros:

Table: Membros de Era e Isa

| Membro | O que é |
| --- | --- |
| `Era.Vintage, Era.Legacy, Era.Transition, Era.Standard, Era.Advanced, Era.Exa` | As eras de hardware. |
| `Isa.IA16, Isa.IA32, Isa.X86_64` | Os conjuntos de instruções do PC, do mais antigo para o mais novo. |
| `Isa.M68K, Isa.PowerPC, Isa.ARM64` | Os do Macintosh, com o 68k em primeiro lugar. |
| `Isa.SPARCv7, Isa.SPARCv8, Isa.SPARCv9, Isa.IA64` | Os das workstations e dos servidores grandes. |
| `Isa.ARM32, Isa.ARMv9` | O ARM mais antigo e o mais novo. |
| `Era.Name, Isa.Name` | A era ou o conjunto de instruções, em texto. |

E, para usar um dos kernels do mod ou montar o seu, use estes:

Table: Membros do Kernel

| Membro | O que faz |
| --- | --- |
| `Kernel.Of(name)` | Pega um dos kernels do mod, com todas as regras dele: dos, win9x, nt, linux, freebsd, unix ou net_min. |
| `Kernel.Own()` | Cria um kernel só do sistema, com as regras que você escolher nos membros abaixo. |
| `Kernel.Scheduler(kind), Kernel.Scheduler(kind, slice)` | Como o processador é dividido: none, cooperative ou preemptive, em fatias de 16 a 256 instruções. Se você não disser o tamanho, a fatia tem 64. |
| `Kernel.FileSystem(kind)` | O sistema de arquivos: dos, posix ou flat. |
| `Kernel.Drivers(classes)` | Os dispositivos que o sistema controla, em um texto só, separados por vírgulas: text, graphics, sound, network, disks, optical, usb e printer. |
| `Kernel.MemoryRule(rule)` | O que acontece quando a memória acaba: refuse recusa, end encerra um processo e down derruba o sistema. |
| `Kernel.Shell(family)` | O shell: dos, posix, mc-net, ou own para uma tela que o próprio sistema escreve. |
| `Kernel.Name` | O nome do kernel, em texto. |

E qual escolher? Um sistema em cima de um kernel do mod instala o mesmo que os sistemas daquele kernel, então um em cima do linux aceita os programas do Linux. Já um sistema com um kernel só dele roda apenas programas em Sigma e Sigma#, e pacotes de desktop. Por isso, comece com um dos kernels do mod, e deixe o seu próprio para quando quiser escrever as regras.

## As regras de um kernel só seu

Depois de Kernel.Own(), você escolhe cada regra, uma emendada na outra: Kernel.Own().Scheduler("preemptive", 32).Drivers("text, disks").Shell("own"). O que você não escolher fica assim: preemptive com fatias de 64 instruções, sistema de arquivos e shell posix, todos os drivers, e a regra de memória end, que encerra o processo que mais ocupa memória.

Com none, só rodam o sistema e o programa que está na frente, e os outros esperam. Com cooperative, um programa roda até chamar Processes.Yield, esperar por alguma coisa ou terminar. Com preemptive, o processador é dividido em fatias: um programa de prioridade alta ganha duas por rodada, um de prioridade baixa fica de fora em uma rodada a cada duas, e um ocioso só roda quando todos os outros estão esperando.

Para o sistema, um dispositivo sem driver não existe: sem o driver de som ele não toca nada, e sem o de rede ele não entra em rede nenhuma.

Este sistema roda no kernel linux e abre um desktop só dele ([](jsc:system_desktop_library)):

```sgs LanternOs.sgs
using System.OS.*;
namespace Lantern;

class LanternOs : ISystem {
    public string Name => "Lantern OS";
    public string Version => "1.2";
    public string Author => "Alex";
    public Era Era => Era.Legacy;
    public Isa Isa => Isa.IA32;
    public int MemoryMb => 48;
    public Kernel Kernel => Kernel.Of("linux");

    public void OnBoot() {
        Boot.Line("Lighting the lantern...");
        Boot.Done();
        Desktop.Start("lantern-desktop");
    }
    public void OnTick() { }
    public void OnInput(InputEvent e) { }
    public void OnShutdown() { }
}
```

## Do código até uma máquina rodando

1. Coloque os arquivos do sistema em uma pasta só deles. O projeto Sistema operacional do Virtual Studio, em Sigma#, já cria uma, com um sistema que dá boot ([](jsc:virtual_studio)).
2. Se quiser o instalador pronto na hora, coloque um disco ou um pendrive virgem, que aceite gravação, em uma unidade do computador.
3. Digite sigma build --os e a pasta, como em sigma build --os Lantern. A compilação diz qual sistema ela leu, grava o instalador na mídia virgem e deixa a imagem do sistema e os arquivos de instalação na pasta out.
4. Ligue outro computador por essa mídia e instale o sistema como qualquer outro ([](jsc:installing)).

Tem mais dois jeitos de instalar. O Easy Disc Creator grava depois, em um disco, a imagem que ficou na pasta out ([](jsc:easy_disc_creator)). E sgpack --publish com o nome da pasta coloca o sistema no Mirror da rede, e aí qualquer máquina dela consegue abrir o instalador pelo firmware ([](jsc:network_boot)).

Uma classe na pasta do sistema que implementa IScript é um serviço dele: a compilação grava o serviço ao lado do sistema, e Services.Start inicia ele pelo nome da classe ([](jsc:system_processes_library)).

## Se algo der errado

> [!PROBLEM] A compilação para com o erro S3062.
> Falta no sistema uma propriedade obrigatória. Acrescente ela, escrita com =>.

> [!PROBLEM] A compilação para com o erro S3065.
> Você escolheu uma regra depois de Kernel.Of, que usa um kernel do mod do jeito que ele é. Para escolher as regras, comece com Kernel.Own().

> [!PROBLEM] A compilação diz que é o sistema de outro jogador.
> Alguém já compilou um sistema com o mesmo autor, nome e versão. Mude um dos três no seu.

> [!PROBLEM] A máquina não sai da tela de inicialização.
> Ninguém chamou o Boot.Done. Chame ele no fim do OnBoot.

> [!PROBLEM] O sistema cai na tela de erro dele assim que inicia.
> Essa tela diz qual foi o erro e em que linha. Corrija a linha, compile e instale de novo.

> [!SEE] jsc:system_screen_library, jsc:system_processes_library, jsc:system_desktop_library
