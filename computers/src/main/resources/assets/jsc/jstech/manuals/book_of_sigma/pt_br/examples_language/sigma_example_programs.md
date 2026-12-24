---
section: examples_language
order: 511
---
# Programas

Um programa pode iniciar outros, conversar com eles e esperar eles terminarem. Este exemplo dá um nome a si mesmo, inicia três programas, manda uma mensagem para um deles, espera dois, para o terceiro e ainda roda uma thread ao lado.

Um processo é um programa rodando na máquina, e que aparece na lista de processos dela. Iniciar um custa mais do que quase qualquer chamada, porque a máquina precisa criar o processo inteiro ([](jsc:sigma_running)). Depois de iniciar, você pode esperar por ele ou deixar ele rodando.

## O programa

```sgs Programs.sgs
using System.*;
using System.IO.*;
using System.Collections.*;
using System.Execution.*;
using System.Threading.*;
namespace Corpus;
class ProgramsCorpus {
    static void Main() {
        Program.SetName("corpus");
        string name = Program.Name;
        List<string> args = Program.Args;
        long dropped = Program.DroppedEvents;
        Process self = Program.Current;
        Process one = Program.Start("C:\\tool.asm");
        Process two = Program.Start("C:\\tool.asm", args);
        Process three = Program.Start("C:\\tool.asm", args, "low");
        List<string> said = Program.Shell("dir");
        Program.OnMessage(m => Console.PrintLine(m.Text + m.From + m.Tick));
        Console.PrintLine(name + dropped + self.Id + said.Count);

        int id = one.Id;
        string oneName = one.Name;
        string host = one.Host;
        if (one.Running) {
            one.Wait();
        }
        bool done = two.Wait(20);
        int code = two.ExitCode;
        three.Kill();
        List<string> output = two.Output();
        bool sent = Process.Send(id, "hello");
        Console.PrintLine(oneName + host + done + code + output.Count + sent);

        Thread worker = Thread.Start(() => {
            Thread.Sleep(5);
            Thread.Yield();
        });
        Thread current = Thread.Current;
        int threadId = worker.Id;
        if (worker.Running) {
            worker.Join();
        }
        bool joined = worker.Join(10);
        worker.Stop();
        Console.PrintLine("" + current.Id + threadId + joined);
        Program.Exit(0);
    }
}
```

Ele inicia um programa que já precisa existir: uma listagem chamada tool.asm, no começo da unidade C:. Serve qualquer programa que termine sozinho, como o exemplo Valores compilado para C:\tool.asm. Em um sistema Unix, troque pelo caminho dele, como /home/tool.asm. Se o arquivo não estiver lá, o programa para no primeiro Start e avisa.

Quando dá certo, o prompt volta depois de três linhas. Na segunda, o true diz que o segundo programa terminou a tempo, e o número logo depois é o código de saída dele.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `Program.SetName("corpus")` | Dá um nome a este programa, que é o que aparece na lista de processos. Não custa nada. |
| `Program.Name, Args, DroppedEvents, Current` | Leem o nome do programa, os argumentos, quantos eventos ele perdeu, e o próprio processo dele. |
| `Program.Start(...)` | Inicia o programa de um caminho: sozinho, com uma list de argumentos, ou com a list e uma prioridade, que aqui é low. |
| `Program.Shell("dir")` | Roda uma linha no prompt desta máquina, até o fim, e devolve o que ela mostrou. |
| `Program.OnMessage(...)` | Pede para ser chamado a cada mensagem, e a lambda mostra a mensagem. |
| `one.Id, Name, Host` | O número, o nome e o computador de outro processo. O Host fica vazio quando ele está neste mesmo computador. |
| `one.Running, ExitCode` | Dizem se o processo ainda está rodando, e o número que ele devolveu quando terminou. |
| `one.Wait(), two.Wait(20)` | Esperam o processo terminar, ou esperam até 20 ticks e respondem se ele terminou. |
| `three.Kill()` | Para o processo. |
| `two.Output()` | Devolve as linhas que o processo escreveu. |
| `Process.Send(id, "hello")` | Manda o texto hello para o processo desse número. Aqui responde false, porque esse processo já terminou. |
| `Thread.Start(() => { ... })` | Inicia uma thread: um pedaço de código que roda ao lado do programa, revezando com ele. |
| `Thread.Sleep(5), Thread.Yield()` | Pausam a thread por 5 ticks, e dão a vez para o resto do código. |
| `Thread.Current, worker.Id, Running` | A thread que está rodando este código, o número da outra, e se ela ainda está rodando. |
| `worker.Join(), Join(10), Stop()` | Esperam a thread terminar, esperam até 10 ticks, ou param a thread. |
| `Program.Exit(0)` | Termina o programa e devolve 0 para a máquina, como código de saída. |

> [!DEFINE] Código de saída
> Um número que o programa devolve quando termina. O 0 costuma querer dizer que deu certo.

## Se algo der errado

> [!PROBLEM] O programa para logo no começo e diz que não achou ou não consegue rodar o C:\tool.asm.
> Compile um programa para esse lugar primeiro, ou troque o caminho das três linhas com Start por um que você tenha.

> [!PROBLEM] O programa fica esperando e não segue, porque o processo não terminou.
> Use o Wait com um tempo, que responde false quando ele acaba. Para parar este, aperte [[Ctrl]]+[[C]].

> [!PROBLEM] O compilador do Sigma recusa Thread, porque essas máquinas rodam uma coisa de cada vez.
> Compile o programa em Sigma#, a linguagem completa.

> [!SEE] jsc:sigma_running, jsc:sigma_library
