---
section: library_toolkit
order: 466
---
# Calendar e Stopwatch

O Calendar lê o calendário do mundo onde a máquina está. Com ele, o seu programa faz alguma coisa ao meio-dia, uma vez por semana ou só no inverno. Já o Stopwatch é um cronômetro, que mede um trecho do seu programa. Os dois ficam em System.Utils: escreva using System.Utils.\*; no topo do arquivo. Eles existem desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do Calendar:

Table: Os membros do Calendar

| Membro | O que devolve |
| --- | --- |
| `Calendar.Hour, Calendar.Minute` | A hora do relógio, de 0 a 23, e os minutos. Um dia começa às seis da manhã. |
| `Calendar.Day, Calendar.Week, Calendar.Year` | O dia, a semana e o ano do mundo, contados a partir de 0. |
| `Calendar.DayOfWeek, Calendar.DayOfSeason` | O dia da semana, de 0 a 6, e o dia da estação, a partir de 0. |
| `Calendar.Season` | A estação, em texto: spring (primavera), summer (verão), autumn (outono) ou winter (inverno). |

Uma estação dura 28 dias, a não ser que o servidor tenha mudado isso.

Para medir um trecho do programa, o Stopwatch tem estes membros:

Table: Os membros do Stopwatch

| Membro | O que devolve |
| --- | --- |
| `Stopwatch.Start()` | Um cronômetro que começa a contar agora. |
| `Stopwatch.Ticks` | Quantos ticks do mundo passaram desde que ele começou. Um segundo tem 20 ticks. |
| `Stopwatch.Credits` | Quantos créditos o seu programa gastou desde que ele começou. |
| `Stopwatch.Restart()` | Faz ele começar de novo, do zero. |

Estas linhas descobrem quanto custa um método seu, que aqui se chama Report:

```sgs Timing.sgs
Stopwatch watch = Stopwatch.Start();
Report();
Console.PrintLine("The report cost " + watch.Credits + " credits");
```

> [!DEFINE] Crédito
> A unidade do trabalho de um programa: uma instrução custa um crédito, e perguntar alguma coisa à máquina custa mais.

## Se algo der errado

> [!PROBLEM] Stopwatch.Ticks não sai de 0 ticks.
> O seu programa não deixou nenhum tick passar: o relógio anda entre um tick e outro, nunca no meio de um.

> [!PROBLEM] A hora não bate com a do céu.
> O calendário é o do lugar em que a máquina está, e outra dimensão pode ter um relógio só dela.

> [!SEE] jsc:numbers_and_time, jsc:credits_per_tick
