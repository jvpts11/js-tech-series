---
section: library_basics
order: 442
---
# Computer: o que a máquina é

Um programa pode perguntar para a máquina em que roda o que ela é: o nome, o processador, o sistema, a memória e os discos. É assim que um mesmo programa se adapta a vários computadores, ou avisa você quando um disco está quase cheio. Cada resposta é uma foto do momento em que você perguntou, então ela não se atualiza sozinha.

Quem responde é o Computer, um tipo que você lê direto: escreva Computer.Name, sem precisar criar nenhum objeto antes. No Sigma#, ele fica em System.Machine.

```sgs Room.sgs
using System.IO.*;
using System.Machine.*;

namespace Garage;

class Room
{
    static void Main()
    {
        Console.PrintLine(Computer.Name + ", " + Computer.RamMb + " MB");
        foreach (DiskInfo disk in Computer.Disks())
        {
            long free = disk.CapacityMb - disk.UsedMb;
            Console.PrintLine(disk.Mount + ": " + free + " MB free");
        }
    }
}
```

Este programa mostra o nome e a memória do computador, e depois quanto espaço sobra em cada unidade dele.

A {{table}} mostra os membros do Computer.

Table: Os membros do Computer

| Membro | O que devolve |
| --- | --- |
| `Computer.Name` | O nome que você deu para a máquina, ou, se não deu nenhum, o tipo de máquina que ela é. |
| `Computer.Cpu` | O processador (CPU), em um record CpuInfo. Só no Sigma#. |
| `Computer.Os` | O sistema, em um record OsInfo. Só no Sigma#. |
| `Computer.RamMb` | A memória em megabytes (MB), em um número inteiro. |
| `Computer.FreeRamMb` | A memória livre agora, em megabytes (MB). Só no Sigma#. |
| `Computer.Online` | Diz se a máquina está ligada. |
| `Computer.Disks()` | Uma lista de records DiskInfo, um para cada unidade. Só no Sigma#. |
| `Computer.Programs()` | Os ids dos programas instalados nela, em uma lista de textos. Só no Sigma#. |
| `Computer.Processes()` | Uma lista de records ProcessInfo, um para cada programa que está rodando. Só no Sigma#. |

Name, RamMb e Online também funcionam no Sigma. O resto é só do Sigma#. Cada valor custa 5 instruções, e cada uma das três listas custa 30.

O Computer.Online não fala da rede: para isso existe o Network.Online ([](jsc:network_watches)). E, para a energia, a temperatura, o wi-fi e a saúde dos discos da máquina, a versão 3 tem tipos próprios ([](jsc:library_readings)).

## Os records

Um record é um valor com campos fixos, e você lê cada campo pelo nome. A {{table}} mostra os que o Computer devolve.

Table: Os records do Computer

| Record | Campos | O que há em cada campo |
| --- | --- | --- |
| `CpuInfo` | `CpuInfo.Mhz, CpuInfo.Cores, CpuInfo.Era, CpuInfo.Architecture` | Mhz: o clock do processador mais rápido, em megahertz (MHz). Cores: os núcleos de todos os processadores somados. Era: a era do primeiro processador. Architecture: o id do conjunto de instruções que ele roda, como jsc:x86_64. |
| `DiskInfo` | `DiskInfo.Mount, DiskInfo.UsedMb, DiskInfo.CapacityMb` | Mount: a letra da unidade. UsedMb e CapacityMb: quantos megabytes estão ocupados, e quantos são no total. |
| `OsInfo` | `OsInfo.Id, OsInfo.Name` | O id e o nome do sistema. Os dois são textos vazios quando não há nenhum. |
| `ProcessInfo` | `ProcessInfo.Id, ProcessInfo.Name, ProcessInfo.State, ProcessInfo.HeldBytes` | O número do processo, o nome, o estado em texto (running, parked, input, finished ou halted), e quantos bytes de memória ele ocupa. |

Os nomes das eras são vintage, legacy, transition, standard, advanced, exa e singularity, em letras minúsculas. E uma unidade sem nada dentro mostra 0 nos dois tamanhos.

> [!DEFINE] Arquitetura
> O conjunto de instruções que um processador roda. Um programa feito para um conjunto roda nele e nos mais novos da mesma linha.

> [!DEFINE] Ponto de montagem
> A letra da unidade pela qual você chega a um disco.

> [!DEFINE] Propriedade
> Um valor que faz parte de um objeto ou de um record, e que você lê pelo nome, como Computer.Name.

## Se algo der errado

> [!PROBLEM] Um valor parece velho.
> Pergunte de novo. Cada leitura tira uma foto nova da máquina, e o record que você guardou em uma variável nunca muda.

> [!PROBLEM] O compilador diz que Sigma não tem 'Computer.Cpu'.
> Use o Sigma#, que tem, ou um dos três membros que o Sigma tem.

> [!PROBLEM] O programa compara a era ou a arquitetura e nunca acha igual.
> A era vem em letras minúsculas, como standard, e a arquitetura é um id, como jsc:x86_64, e não o nome que você vê na caixa. Mostre o valor na tela uma vez para conferir.

> [!SEE] jsc:library_readings, jsc:the_systems, jsc:processors, jsc:eras
