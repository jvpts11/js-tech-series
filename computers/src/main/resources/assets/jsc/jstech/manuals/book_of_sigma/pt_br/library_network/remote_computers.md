---
section: library_network
order: 448
---
# Os outros computadores da rede

Um programa pode trabalhar nos outros computadores da rede dele: iniciar um programa lá, digitar uma linha no prompt deles e ver o que eles estão rodando. Assim, um computador só toma conta de todos os seus. Cada um deles é um RemoteComputer, que você pega com Network.Computer(name), ou todos de uma vez com Network.Computers().

O RemoteComputer fica em System.Network, e só existe no Sigma#. O outro computador precisa estar na mesma rede, ligado, e aceitar os outros. Isso ele já faz, a não ser que alguém tenha digitado config remote off nele ([](jsc:remote_access)).

```sgs Rounds.sgs
using System.*;
using System.IO.*;
using System.Network.*;

namespace Garage;

class Rounds
{
    static void Main()
    {
        foreach (RemoteComputer one in Network.Computers())
        {
            Console.PrintLine(one.Host + ": " + one.Type + ", " + one.Os + ", on: " + one.Online);
        }
        RemoteComputer lab = Network.Computer("lab");
        if (lab == null || !lab.Online)
        {
            Console.PrintLine("lab is not there");
            return;
        }
        foreach (string line in lab.Shell("sigma ps"))
        {
            Console.PrintLine(line);
        }
    }
}
```

Este programa lista todos os outros computadores da rede, e depois mostra os programas que estão rodando no que se chama lab.

> [!DEFINE] Hostname
> O nome pelo qual uma máquina atende na rede. Para mudar, digite config hostname e o nome novo no prompt dela.

> [!DEFINE] Id do nó
> O identificador da própria máquina. Use ele quando várias máquinas têm o mesmo nome.

A {{table}} mostra os campos de um RemoteComputer:

Table: Os campos de um RemoteComputer

| Campo | O que há nele |
| --- | --- |
| `RemoteComputer.Host` | O hostname. |
| `RemoteComputer.Name` | O nome que o dono deu, ou o hostname se ele não deu nenhum. |
| `RemoteComputer.Type` | O tipo da máquina, em inglês: Mainframe, Computer, Crafting Computer, Personal Computer, Mining Computer, WAN Gateway Computer ou Cluster Management Computer. |
| `RemoteComputer.Os` | O sistema que o computador roda. |
| `RemoteComputer.Online` | Diz se o computador está ligado. |

Os campos são uma foto do momento em que você perguntou. Para saber se o computador continua ligado, chame o Network.Computer de novo.

Com um RemoteComputer na mão, o seu programa mexe naquele computador por estas chamadas:

Table: As chamadas de um RemoteComputer

| Chamada | O que faz |
| --- | --- |
| `RemoteComputer.Start(path)` | Inicia um programa naquele computador, como o Program.Start, e devolve um Process. Também aceita (path, args) ou (path, args, priority). |
| `RemoteComputer.Shell(line)` | Roda uma linha no prompt daquele computador, e devolve as linhas que ela escreveu. |
| `RemoteComputer.Send(id, text)` | Manda uma mensagem para um processo daquele computador. Devolve falso se não deu. |
| `RemoteComputer.Processes()` | Os processos daquele computador, em uma lista de Process. |

O caminho é nos discos do outro computador, e o programa roda lá, com o processador e a memória de lá. E o Process que você recebe funciona como um dos seus: Wait, Running, ExitCode, Output e Kill perguntam tudo ao outro computador ([](jsc:programs_and_processes)). O Start e o Shell custam 200 instruções, o Send custa 10, e o Processes custa 50 e mais uma por linha.

Quando o outro computador não faz o que você pediu, o seu programa para com uma destas mensagens:

Table: As recusas de outro computador

| Mensagem | O que significa |
| --- | --- |
| <nome> não pode executar programas | Aquela máquina não roda programas. |
| <nome> não aceita programas de outros computadores | A opção remote dela está desligada, então ela recusa todos os outros. |
| <nome> está desligado | Aquela máquina está desligada. |
| <nome>: computador inexistente nesta rede | Nenhuma máquina desta rede tem esse nome, ou mais de uma tem. |

## Se algo der errado

> [!PROBLEM] O programa para e diz que o computador está desligado.
> Ligue o computador e chame de novo. Confira o Online dele antes de chamar.

> [!PROBLEM] O programa para e diz que o computador não pode executar programas.
> Escolha outro computador da rede para esse programa.

> [!PROBLEM] O programa para e diz que o computador não aceita programas de outros computadores.
> Digite config remote on naquele computador, ou rode o programa você mesmo, lá.

> [!PROBLEM] O programa para porque não achou o arquivo do outro programa.
> O caminho é lido nos discos do outro computador, e não nos seus. Copie o arquivo para lá antes, por uma pasta compartilhada ([](jsc:shared_folders)).

> [!PROBLEM] O Network.Computer devolve null.
> Nenhum outro computador da rede tem esse nome, ou esse é o nome do computador em que o seu programa está rodando. Veja os nomes que o Network.Computers devolve.

> [!PROBLEM] Dois computadores têm o mesmo nome.
> Dê outro hostname para um deles: no prompt dele, digite config hostname e o nome novo.

> [!SEE] jsc:remote_access, jsc:program_messages, jsc:what_a_network_is
