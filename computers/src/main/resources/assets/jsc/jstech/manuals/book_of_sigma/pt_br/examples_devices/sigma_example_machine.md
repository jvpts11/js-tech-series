---
section: examples_devices
order: 505
---
# Máquina

Este exemplo lê a máquina em que está rodando: o nome, o processador, o sistema, a memória, os discos e os processos dela. Ele também grava, lê e apaga arquivos, com os mesmos caminhos que você usa no prompt.

O que a máquina responde é uma foto do momento em que o programa perguntou. Se alguma coisa mudar depois, a resposta que ele guardou continua igual, então pergunte de novo quando precisar do estado atual.

## O programa

```sgs Machine.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using System.Machine.*;
namespace Corpus;
class MachineCorpus {
    static void Main() {
        bool wrote = File.Write("a.txt", "x") && File.Append("a.txt", "y");
        bool there = File.Exists("a.txt");
        string text = File.Read("a.txt");
        if (File.TryRead("a.txt", out string held)) {
            Console.PrintLine(held);
        }
        bool tidied = File.Delete("a.txt") && File.MkDir("d");
        foreach (string entry in File.List("C:\\")) {
            Console.PrintLine(entry);
        }
        Console.PrintLine("" + there + text + wrote + tidied);

        string name = Computer.Name;
        CpuInfo cpu = Computer.Cpu;
        OsInfo os = Computer.Os;
        int ram = Computer.RamMb + Computer.FreeRamMb;
        bool online = Computer.Online;
        Console.PrintLine(name + cpu.Mhz + cpu.Cores + cpu.Era + cpu.Architecture
            + os.Id + os.Name + ram + online);
        foreach (DiskInfo disk in Computer.Disks()) {
            Console.PrintLine(disk.Mount + disk.UsedMb + disk.CapacityMb);
        }
        List<string> programs = Computer.Programs();
        foreach (ProcessInfo process in Computer.Processes()) {
            Console.PrintLine("" + process.Id + process.Name + process.State + process.HeldBytes + programs.Count);
        }
    }
}
```

Ele não precisa de nada além do computador. Só cuidado com uma coisa: ele cria um arquivo chamado a.txt na pasta em que você está, lê e depois apaga, então não rode ele em uma pasta onde você tenha um a.txt seu. Em um sistema Unix, escreva File.List("/") no lugar do caminho com C:, senão essa list vem vazia.

A primeira linha que aparece é xy, o texto que ele gravou. Depois vêm os nomes da pasta, o nome e as peças da máquina, uma linha para cada disco e uma linha para cada programa rodando, incluindo este mesmo.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `File.Write, File.Append` | Gravam um texto no arquivo, ou colocam um texto no fim dele. Os dois respondem true quando deu certo. |
| `File.Exists("a.txt")` | Diz se o arquivo está lá. |
| `File.Read("a.txt")` | Lê o arquivo inteiro como texto. Se ele não estiver lá, o programa para. |
| `File.TryRead("a.txt", out string held)` | Lê o arquivo e responde true se conseguiu. O texto vai para held. |
| `File.Delete, File.MkDir` | Apagam um arquivo, ou criam uma pasta. Os dois respondem true quando deu certo, então o MkDir responde false na segunda vez que você roda o exemplo, porque a pasta d já existe. |
| `File.List(...)` | Devolve os nomes de uma pasta, que o foreach percorre um por um. |
| `Computer.Name, Cpu, Os` | O nome da máquina, o processador (velocidade, núcleos, era e arquitetura) e o sistema. |
| `Computer.RamMb, FreeRamMb` | A memória da máquina em megabytes, e quanto dela está livre. |
| `Computer.Online` | Diz se a máquina está em uma rede. |
| `Computer.Disks()` | Junta os discos, cada um com a letra ou o lugar dele, os megabytes usados e a capacidade. |
| `Computer.Programs()` | Lista os programas instalados na máquina. |
| `Computer.Processes()` | Junta os processos, cada um com o número, o nome, o estado e os bytes que ocupa. |

> [!DEFINE] Caminho
> O lugar de um arquivo ou de uma pasta, escrito com as pastas em que ele está.

> [!DEFINE] Bloco
> A unidade em que um arquivo é lido ou gravado, de 4 KB. Quanto mais blocos, mais caro fica ler ou gravar.

O processador também diz a era dele, que é a era de hardware da máquina ([](jsc:eras)).

## Se algo der errado

> [!PROBLEM] O File.Read pede um arquivo que não está lá, e o programa para.
> Use o File.TryRead, que só responde false quando o arquivo não existe.

> [!PROBLEM] A gravação não acontece, porque o disco está cheio, e responde false.
> Confira a resposta de cada gravação, e libere espaço no disco. O Program.LastError diz por que não deu certo.

> [!PROBLEM] Ler ou gravar um arquivo grande custa mais, bloco por bloco.
> Leia o arquivo uma vez só, e guarde o texto em uma variável.

> [!SEE] jsc:sigma_library, jsc:eras
