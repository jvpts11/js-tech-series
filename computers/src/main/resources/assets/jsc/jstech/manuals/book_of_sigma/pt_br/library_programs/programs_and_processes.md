---
section: library_programs
order: 443
---
# Programas, processos e mensagens

Um programa pode iniciar outros programas, esperar eles acabarem, ler o que eles escreveram e mandar linhas de texto para eles. Com isso dá para dividir um serviço grande em programas pequenos, ou ter um programa que toma conta dos outros. Todo programa iniciado vira um processo ([](jsc:running_programs)), com o próprio número, a própria memória e o próprio serviço para fazer.

No Sigma#, o Program e o Process ficam em System.Execution. O Program é o seu próprio programa, e é também quem inicia os outros. Já um Process é um handle: um valor que aponta para um programa em execução pelo número dele.

```sgs Parent.sgs
using System.IO.*;
using System.Collections.*;
using System.Execution.*;

namespace Garage;

class Parent
{
    static void Main()
    {
        List<string> args = new List<string>();
        args.Add("iron_ingot");
        Process child = Program.Start("C:/tools/count.asm", args);
        child.Wait();
        foreach (string line in child.Output())
        {
            Console.PrintLine(line);
        }
        Console.PrintLine("It ended with " + child.ExitCode);
    }
}
```

Este programa inicia outro com um argumento, espera ele acabar e mostra o que ele escreveu. Um programa iniciado assim não ocupa o terminal: o que ele escreve fica guardado para quem iniciou ele.

A {{table}} mostra os membros do Program.

Table: Os membros do Program

| Membro | O que faz |
| --- | --- |
| `Program.SetName(name)` | Dá um nome ao programa, que aparece na lista de processos da máquina. Sem um nome, ele aparece como sigma. Só no Sigma#. |
| `Program.Name` | O nome que o programa tem, em texto. |
| `Program.Args` | Os argumentos com que o programa foi iniciado, em uma lista de textos. |
| `Program.Exit(status)` | Termina o programa com esse código, junto com todas as threads dele. |
| `Program.LastError()` | Por que não deu certo a última chamada da biblioteca que falhou, ou um texto vazio; no Sigma, é `last_error()`. |
| `Program.DroppedEvents` | Quantos eventos o programa perdeu porque a fila dele estava cheia. Só no Sigma#. |
| `Program.Start(path)` | Inicia o programa que está nesse caminho e devolve um Process. Depois do caminho, também aceita uma lista de argumentos, e depois dela uma prioridade. Só no Sigma#. |
| `Program.Current` | O próprio programa, em um Process. Só no Sigma#. |
| `Program.Shell(line)` | Roda uma linha no prompt desta máquina, espera acabar e devolve as linhas que ela escreveu. Só no Sigma#. |
| `Program.OnMessage(handler)` | Diz qual manipulador roda para cada mensagem que outros programas mandam para este. Só no Sigma#. |

O Program.Start compila um arquivo-fonte (.sg ou .sgs) antes de iniciar. Um arquivo já compilado roda do jeito que está: uma listagem (.asm), ou um programa montado pelo Virtual Studio.

O Start recebe o caminho, depois os argumentos, se houver, e depois uma prioridade, se você quiser, como em Program.Start(path, args, "low"). A prioridade é um nome: low, medium, high ou idle, em maiúsculas ou minúsculas. Qualquer outro nome, ou nenhum, vale medium. Um programa low só tem a vez dele em uma rodada sim, outra não. Um idle só roda quando todos os outros estão esperando. E um high roda igual a um medium.

Um programa iniciado por outro ganha 1 megabyte (MB) de memória, que é o heap dele. Já um programa iniciado no prompt pode pedir mais, até 64 MB ([](jsc:sigma_run)).

## Process

Um Process é um handle para um programa em uma máquina. Quem devolve um é o Start, o Current, e o Processes de outra máquina ([](jsc:remote_computers)).

A {{table}} mostra os membros do Process. Todos, menos o Process.Send, você escreve depois do nome da sua variável, como em child.Wait().

Table: Os membros do Process

| Membro | O que faz |
| --- | --- |
| `Process.Id` | O número do processo. |
| `Process.Name` | O nome do processo, em texto. Para um que você iniciou, é o nome do arquivo dele. |
| `Process.Host` | Vazio nesta máquina. Para um processo de outra máquina da rede, o hostname dela. |
| `Process.Running` | Diz se o processo ainda está rodando. |
| `Process.ExitCode` | O código com que ele terminou: 0 se deu tudo certo, 1 se um erro parou ele, ou o número que ele mesmo deu. |
| `Process.Wait()` | Espera até o processo acabar. |
| `Process.Wait(ticks)` | Espera no máximo essa quantidade de ticks. Devolve verdadeiro se ele acabou nesse tempo. |
| `Process.Kill()` | Para o processo, que ainda pode rodar a despedida dele antes. |
| `Process.Output()` | As linhas que o processo escreveu, em uma lista: no máximo as últimas 200. |
| `Process.Send(id, text)` | Manda uma mensagem para o programa com esse número nesta máquina. Devolve falso se ele não recebeu. |

Um programa que acabou guarda o que escreveu e o código de saída até acabar também o programa que iniciou ele. Depois disso, o Output devolve uma lista vazia e o ExitCode devolve 0. E um programa que você iniciou continua rodando quando o seu acaba, a não ser que você pare ele antes.

Os tempos são em ticks, e um tick está explicado em [](jsc:credits_per_tick).

## Mensagens e eventos

Uma mensagem é um texto que um programa manda para outro. Quem recebe ganha um ProcessMessage, com o número de quem mandou (ProcessMessage.From), o texto (ProcessMessage.Text) e o tick em que foi mandado (ProcessMessage.Tick).

```sgs Listener.sgs
using System.*;
using System.IO.*;
using System.Execution.*;

namespace Garage;

class Listener : IScript
{
    public void OnInit()
    {
        Program.SetName("listener");
        Program.OnMessage(m => Console.PrintLine(m.From + ": " + m.Text));
    }

    public void OnTick() { }

    public void OnDestroy() { }
}
```

Este programa fica no ar e mostra cada mensagem que recebe. Outro programa manda uma com Process.Send(id, "hello"), em que id é o número que a lista de processos mostra para o listener.

Um programa não reage na hora em que a mensagem chega. Cada mensagem, cada clique e cada mudança em um total vigiado entra em uma fila, como um evento. O programa roda os manipuladores um por vez, na ordem em que os eventos chegaram, quando a thread principal dele não tem mais nada para fazer. É por isso que o listener é um programa residente ([](jsc:sigma_entry_points)): um programa de console fica ocupado com o Main até acabar, então os manipuladores dele não ouviriam nada a tempo.

Um programa guarda no máximo 256 chamadas esperando, com até 64 KB no total. Um evento que não acha lugar é jogado fora e contado em Program.DroppedEvents. A mensagem é a exceção: ela é recusada, e quem mandou fica sabendo. Já fechar uma janela sempre passa na frente.

A {{table}} mostra os estados de um processo, com os nomes que o Computer.Processes ([](jsc:computer_info)) e o sigma ps usam.

Table: Os estados de um processo

| Estado | O que significa |
| --- | --- |
| `running` | O processo ainda tem o que rodar. |
| `parked` | O processo está esperando algo de fora dele. |
| `input` | O processo está esperando uma linha digitada no terminal. |
| `finished` | O processo acabou. |
| `halted` | Um erro parou o processo. |

> [!DEFINE] Handle
> Um valor que aponta para um processo pelo número dele.

> [!DEFINE] Heap
> A memória que um programa tem para os próprios valores. São 1 MB quando quem inicia ele é outro programa.

> [!DEFINE] Manipulador
> A parte do seu programa que roda quando um evento chega.

> [!DEFINE] Evento
> Algo que avisam ao programa: uma mensagem, um clique, ou uma mudança no que ele vigia.

## Se algo der errado

> [!PROBLEM] O Program.Start para o programa: nada instalado executa um programa deste tipo.
> O caminho não leva a um programa. Inicie uma listagem (.asm), um programa montado, ou um arquivo-fonte (.sg ou .sgs).

> [!PROBLEM] O Program.Start para o programa: arquivo não encontrado.
> Confira o caminho, e escreva ele inteiro, com a unidade na frente. Se o arquivo pode não existir, pergunte antes com o File.Exists.

> [!PROBLEM] O Program.Start para o programa: ele não cabe na memória livre.
> Feche um programa para liberar memória, e inicie de novo.

> [!PROBLEM] O programa para com uma mensagem do compilador, porque o arquivo-fonte não compila.
> Leia o erro e corrija a linha que ele indica. Os erros estão explicados em [](jsc:sigma_reading_an_error).

> [!PROBLEM] O programa para e diz que não há processo aqui.
> A variável está com null, porque nenhum programa foi iniciado nela. Guarde nela o que o Program.Start devolve.

> [!PROBLEM] O Process.Output devolve uma lista vazia.
> O outro programa ainda não escreveu nada, então espere ele antes. E, se quem iniciou ele já acabou, as linhas se perderam.

> [!PROBLEM] Um programa que você iniciou acaba na hora em que pede uma linha.
> Só dá para digitar para o programa que está na frente do terminal, então o computador para ele. Passe o que ele precisa como argumento.

> [!PROBLEM] O Process.Send devolve falso.
> Nenhum programa rodando tem esse número, ou a fila dele está cheia. Confira o número, ou mande mais tarde.

> [!SEE] jsc:running_programs, jsc:threads_and_locks, jsc:program_messages, jsc:sigma_runtime_stops
