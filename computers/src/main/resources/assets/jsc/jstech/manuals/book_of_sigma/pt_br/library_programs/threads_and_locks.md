---
section: library_programs
order: 444
---
# Threads e lock

Uma thread é uma linha de trabalho dentro de um programa. Todo programa tem uma, a thread principal, e pode iniciar outras para fazer várias coisas ao mesmo tempo: enquanto uma espera uma resposta da rede, outra continua contando. As threads de um programa dividem a mesma memória, e só uma roda por vez: a máquina vai dando a vez para cada uma.

O Thread fica em System.Threading, e só existe no Sigma#. O Sigma não tem threads, e também não tem a instrução lock.

```sgs Tally.sgs
using System.IO.*;
using System.Threading.*;

namespace Garage;

class Tally
{
    int total = 0;

    void Add()
    {
        for (int i = 0; i < 100; i++)
        {
            lock (this)
            {
                total = total + 1;
            }
        }
    }

    static void Main()
    {
        Tally tally = new Tally();
        Thread helper = Thread.Start(tally.Add);
        tally.Add();
        helper.Join();
        Console.PrintLine("" + tally.total);
    }
}
```

Aqui, duas threads somam 1 ao mesmo total, 100 vezes cada uma, e o programa mostra 200. É o Join que faz o Main esperar a ajudante. Sem ele, ela acabaria junto com o programa.

A {{table}} mostra os membros do Thread.

Table: Os membros do Thread

| Membro | O que faz |
| --- | --- |
| `Thread.Start(action)` | Inicia uma thread nova, que roda o método ou a lambda que você passar, e devolve um Thread. |
| `Thread.Current` | A thread que está rodando esta parte do seu programa. |
| `Thread.Sleep(ticks)` | Para a thread por essa quantidade de ticks. |
| `Thread.Yield()` | Passa a vez para a próxima thread. |
| `Thread.Id` | O número da thread. A principal é a número 1. |
| `Thread.Running` | Diz se a thread ainda está rodando. |
| `Thread.Join()` | Espera até a thread acabar. |
| `Thread.Join(ticks)` | Espera no máximo essa quantidade de ticks. Devolve verdadeiro se ela acabou nesse tempo. |
| `Thread.Stop()` | Para a thread. |

Start, Current, Sleep e Yield vão depois da palavra Thread. Os outros vão depois do nome da sua variável, como em helper.Join().

O método que uma thread roda não recebe nada e não devolve nada. Para passar o que ela precisa, use os campos de um objeto, como no exemplo, ou uma lambda, que enxerga as variáveis em volta dela ([](jsc:sigma_delegates_events)).

Uma thread roda poucas instruções por vez, no máximo 64, até chegar a vez de outra thread do mesmo programa. Iniciar uma custa 49 instruções, e um programa pode ter no máximo 64 threads ao mesmo tempo. Mais threads não deixam o programa mais rápido, porque todas dividem as instruções que a máquina dá para ele ([](jsc:credits_per_tick)). A vantagem é outra: uma pode esperar enquanto as outras trabalham.

O Sleep e o Join contam em ticks, e 20 ticks são um segundo. Uma thread que está dormindo ou esperando não custa nada.

Em um programa de console, as threads acabam quando o Main retorna. Em um programa residente, elas continuam de um tick para o outro, e voltam junto com o mundo depois de um save.

## Lock

Entre uma vez e outra, outra thread pode mexer justo no que a sua estava usando. Ler o total, somar 1 e gravar de volta leva várias instruções, e, se outra thread somar a dela no meio disso, uma das duas somas se perde. O lock evita isso: enquanto uma thread segura o lock de um objeto, qualquer outra que pedir o mesmo lock espera.

1. Escreva lock, e depois o objeto entre parênteses, como em lock (this).
2. Depois dos parênteses, escreva o bloco de instruções que o lock protege.
3. Use o mesmo objeto em todos os lugares que mexem nos mesmos dados. Um lock em outro objeto não protege nada.

O lock é solto quando o bloco acaba, não importa como: na última linha, ou por um return, um break ou um continue. Só um objeto pode ser bloqueado. Uma thread que encontra o lock ocupado espera, sem custar nada, até ele ficar livre. Já a thread que está com o lock pode pedir ele de novo sem problema.

> [!DEFINE] Thread
> Uma linha de trabalho dentro de um programa, que divide a memória com as outras threads dele.

> [!DEFINE] Lock
> Uma trava em um objeto, para que só uma thread por vez rode as instruções que pedem ela.

## Se algo der errado

> [!PROBLEM] O programa para e diz que não há corpo para executar na thread.
> Passe para o Thread.Start um método que tenha instruções para rodar. Uma variável com null não serve.

> [!PROBLEM] O programa para e diz que não há thread aqui.
> A variável está com null, porque nenhuma thread foi iniciada nela. Guarde nela o que o Thread.Start devolve.

> [!PROBLEM] O programa para e diz que um programa tem no máximo 64 threads ao mesmo tempo.
> Espere algumas acabarem com o Join antes de iniciar mais, ou use menos threads, com mais trabalho para cada uma.

> [!PROBLEM] Uma thread nunca termina o serviço dela.
> O programa é de console, e o Main retornou antes dela. Chame o Join da thread antes de o Main acabar.

> [!PROBLEM] O programa fica quieto, com duas threads esperando para sempre.
> Cada uma está segurando um lock que a outra quer. Peça os locks na mesma ordem em todas as threads, ou use um lock só.

> [!PROBLEM] O compilador diz que só um objeto pode ser bloqueado.
> Use um objeto no lock, como um de uma classe que você escreveu, e não um número.

> [!PROBLEM] O compilador recusa Thread ou lock no Sigma.
> Use o Sigma#, ou escreva o programa com um passo depois do outro.

> [!SEE] jsc:sigma_delegates_events, jsc:sigma_runtime_stops, jsc:running_programs
