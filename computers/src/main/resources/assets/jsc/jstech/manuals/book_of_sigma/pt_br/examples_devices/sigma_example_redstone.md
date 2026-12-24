---
section: examples_devices
order: 506
---
# Redstone

A redstone é o sinal de energia do mundo, com uma força de 0 a 15. A Interface de Redstone liga a máquina à redstone do mundo, assim um programa consegue ler um sinal ou emitir um ([](jsc:redstone_interfaces)). Com ela, o seu programa abre uma porta, acende uma lâmpada, ou fica sabendo que um baú encheu.

Este exemplo procura uma interface chamada Gate, faz ela ler e depois emitir a força 15, e mostra o nome e a força dela. Dá para acompanhar cada linha pela {{table}}. No fim, ele procura outra interface, chamada Lever, e mostra o nome dela.

## O programa

```sgs Redstone.sgs
using System.*;
using System.IO.*;
using System.Machine.*;
namespace Corpus;
class RedstoneCorpus {
    static void Main() {
        Redstone gate = redstone("Gate");
        if (gate != null) {
            gate.In().Out(15);
            Console.PrintLine(gate.Name + Convert.ToString(gate.Level()));
        }
        Redstone lever = Redstone.Named("Lever");
        if (lever != null) {
            Console.PrintLine(lever.Name);
        }
    }
}
```

Para ver ele funcionando, coloque uma Interface de Redstone com a lente virada para uma lâmpada de redstone, ligue ela ao computador com um Cabo Periférico, e dê a ela o nome Gate na janela dela. Aí rode o programa: a lâmpada acende, e o prompt mostra Gate15. Ela continua acesa depois que o programa acaba, porque a interface guarda o que foi ajustado. Sem nenhuma interface com esses nomes, o programa não mostra nada.

## O que cada linha faz

Table: As linhas do programa

| Linha | O que faz |
| --- | --- |
| `redstone("Gate")` | Procura a Interface de Redstone chamada Gate, entre as que estão ligadas a este computador. Se nenhuma tem esse nome, devolve null. |
| `gate.In()` | Faz a interface ler o sinal que chega na lente dela. |
| `gate.Out(15)` | Faz a interface emitir a força 15, a mais forte. Isso desfaz o In, porque a interface faz uma coisa ou a outra. |
| `gate.Level()` | A força que a interface está lendo ou emitindo. É 0 quando nada dá energia a ela. |
| `gate.Name` | O nome da interface. |
| `Redstone.Named("Lever")` | Procura outra interface pelo nome, do mesmo jeito. |

> [!DEFINE] Interface de Redstone
> Um bloco que liga a máquina à redstone do mundo, para um programa ler ou emitir um sinal.

> [!DEFINE] Força
> O quanto um sinal de redstone é forte, de 0 a 15: a força 0 é desligado, e a força 15 é o máximo.

## Se algo der errado

> [!PROBLEM] Nenhuma interface tem esse nome, e o valor vem null.
> Dê esse nome à interface, confira se o cabo dela chega a este computador, e teste se o valor não é null antes de usar.

> [!PROBLEM] O Out recebe um número fora de 0 a 15, e o programa para com "16 não é uma força de redstone, que vai de 0 a 15".
> Use uma força de 0 a 15.

> [!PROBLEM] A interface não está mais ligada à máquina, e o programa para com "nenhuma Interface de Redstone chamada 'Gate' está ligada a esta máquina".
> Ligue a interface à máquina de novo.

> [!SEE] jsc:redstone_interfaces, jsc:sigma_library
