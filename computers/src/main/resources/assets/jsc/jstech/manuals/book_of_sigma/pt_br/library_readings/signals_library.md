---
section: library_readings
order: 461
---
# Signals: rádios e as frequências no ar

O J's Core consegue mandar redstone sem fio, por frequência: um transmissor manda um valor de 0 a 15, e todo receptor na mesma frequência repete esse valor. Com o Signals, o seu programa manda um valor, lê um rádio e lista as frequências que chegam até a máquina dele. O Signals já vem na biblioteca, em System.Machine, então escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

Os rádios em si, que são os transmissores, os receptores e os repetidores, vêm de mods feitos em cima do J's Core. Nem o J's Core nem este mod têm um próprio, então, sem um mod desses instalado, não existe por onde mandar nem o que ouvir.

O programa alcança um rádio como alcança um sensor: por uma Interface de Redstone ligada à máquina, com a lente virada para o rádio ([](jsc:redstone_interfaces)). Você dá um nome à interface na janela dela, e é esse nome que passa para as chamadas abaixo.

A {{table}} mostra os membros do Signals:

Table: Membros do Signals

| Membro | O que faz |
| --- | --- |
| `Signals.Radio(name)` | Devolve o rádio na frente da interface com esse nome, como um record RadioInfo, ou null quando nenhuma interface tem o nome ou quando não tem rádio na frente dela. |
| `Signals.Send(name, value)` | Manda o valor, de 0 a 15, pelo transmissor na frente da interface com esse nome. Para isso, ele faz a interface emitir o valor. Devolve false quando não tem transmissor ali, ou quando o computador desativou a interface. |
| `Signals.Heard()` | Todas as frequências que chegam até a máquina, como uma List de records HeardSignal, as mesmas que uma Sonda de Sinal mostraria ali. |

Um rádio e cada sinal ouvido vêm nestes records:

Table: Records do Signals

| Record | Campos | O que cada campo guarda |
| --- | --- | --- |
| `RadioInfo` | `RadioInfo.Role, RadioInfo.Band, RadioInfo.Frequency, RadioInfo.Value, RadioInfo.Clash` | Role: transmitter, receiver ou relay, ou seja, transmissor, receptor ou repetidor. Band: de quem são as frequências, private (do dono), team (da equipe) ou pair (de um par). Frequency: o número dela. Value: o que o transmissor manda, ou o que o receptor ouve. Clash: true quando dois transmissores do mesmo dono usam a mesma frequência. |
| `HeardSignal` | `HeardSignal.Band, HeardSignal.Frequency, HeardSignal.Bars, HeardSignal.Value, HeardSignal.Clash, HeardSignal.Relayed` | Band e Frequency: qual é a frequência. Bars: se ela chega bem, de 1, no limite do alcance, a 4, bem perto. Value: o valor que ela traz. Clash: true quando ela não traz nada por causa de um conflito. Relayed: true quando ela chega por um repetidor. |

O Send faz o mesmo que um Redstone.Out nessa interface, porque o transmissor manda o que a lente entrega para ele. Se dois comandos mexerem nela, vale o último, não importa qual foi.

Estas linhas mandam 15 pelo transmissor na frente da interface Gate, e depois escrevem cada frequência ouvida:

```sgs Gate.sgs
if (!Signals.Send("Gate", 15)) {
    Console.PrintLine("Gate faces no transmitter");
}
foreach (HeardSignal heard in Signals.Heard()) {
    Console.PrintLine(heard.Band + " " + heard.Frequency + ": " + heard.Value);
}
```

> [!DEFINE] Frequência
> Um canal numerado, de 1 a 9999, em que um transmissor manda um valor só. Um par, que é um transmissor com receptores só dele, não tem número, e aí o RadioInfo.Frequency é 0.

> [!DEFINE] Conflito
> Dois transmissores do mesmo dono na mesma frequência. Enquanto um deles não sai, os receptores não repetem nada.

## Se algo der errado

> [!PROBLEM] O programa para e diz que nenhuma Interface de Redstone com esse nome está ligada a esta máquina.
> Ligue a interface à máquina com o cabo, e confira o nome na janela dela.

> [!PROBLEM] O programa para e diz que o número não é uma força de redstone.
> Passe para o Signals.Send um número inteiro de 0 a 15.

> [!PROBLEM] Signals.Send devolve false.
> A lente não está virada para um transmissor, ou o computador desativou a interface.

> [!SEE] jsc:redstone_interfaces, jsc:redstone_library, jscore:signal_probe
