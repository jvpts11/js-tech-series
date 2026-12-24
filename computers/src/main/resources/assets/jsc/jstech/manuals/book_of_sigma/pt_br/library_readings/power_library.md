---
section: library_readings
order: 455
---
# Power: o consumo, a fonte e o nobreak

O Power diz ao seu programa como anda a energia da máquina em que ele roda: quanto ela puxa da linha, como está a fonte e se tem um nobreak segurando ela. Com isso, o programa pode salvar o trabalho antes de a bateria acabar, ou avisar que a fonte está gasta. O Power já vem na biblioteca, em System.Machine, e você lê ele do mesmo jeito que o Computer: escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do Power:

Table: Membros do Power

| Membro | O que devolve |
| --- | --- |
| `Power.DrawWatts` | Quanto a máquina puxa da linha agora, em watts (W): o consumo das peças mais o que a fonte perde. Uma máquina parada puxa menos que uma trabalhando pesado. |
| `Power.Supply` | A fonte, como um record SupplyInfo, ou null quando a máquina não tem uma. |
| `Power.Ups` | O nobreak que segura a máquina, como um record UpsInfo, ou null quando não tem nenhum. |

A fonte e o nobreak vêm nestes records:

Table: Records do Power

| Record | Campos | O que cada campo guarda |
| --- | --- | --- |
| `SupplyInfo` | `SupplyInfo.Name, SupplyInfo.RatingWatts, SupplyInfo.Units, SupplyInfo.UnitsFailed, SupplyInfo.Degraded, SupplyInfo.Failed` | Name: o nome da fonte. RatingWatts: o máximo que ela entrega, em watts. Units: quantas unidades ela tem, mais de uma quando é uma fonte redundante. UnitsFailed: quantas delas falharam. Degraded: true quando uma unidade está gasta ou falhou, mas a fonte ainda segura a máquina. Failed: true quando todas falharam. |
| `UpsInfo` | `UpsInfo.Name, UpsInfo.OnBattery, UpsInfo.Bypass, UpsInfo.ChargePercent, UpsInfo.MinutesLeft` | Name: o nome do nobreak. OnBattery: true quando a linha caiu e é a bateria que segura a máquina. Bypass: true quando a máquina puxa mais do que o nobreak aguenta, e aí ela roda direto da linha, sem proteção. ChargePercent: quanto tem na bateria, de 0 a 100. MinutesLeft: quantos minutos a bateria dura com esse consumo. |

Um servidor em um rack lê a fonte dele mesmo, mas o nobreak é o do rack, que segura todos os servidores juntos.

Estas linhas, no OnTick de um programa que fica rodando, percebem que a bateria está no fim:

```sgs Power.sgs
UpsInfo ups = Power.Ups;
if (ups != null && ups.OnBattery && ups.MinutesLeft < 5) {
    Console.PrintLine("Saving: the battery is almost empty");
}
```

Quando a bateria chega a 10%, a máquina se desliga sozinha, do jeito certo. Então faça o que precisa ser feito antes disso ([](jsc:upses)).

> [!DEFINE] Nobreak (UPS)
> Uma bateria que mantém a máquina ligada quando a linha de energia cai. UPS é a sigla em inglês, e é ela que aparece no código.

> [!DEFINE] Fonte redundante
> Uma fonte feita de várias unidades: se uma falha, as outras continuam segurando a máquina.

## Se algo der errado

> [!PROBLEM] Power.Ups devolve null.
> Nenhum nobreak segura a máquina. O bloco de nobreak precisa ficar encostado no computador, já um rack leva um Nobreak de Rack.

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar.
> Ele leu um membro do Power.Ups em uma máquina sem nobreak. Antes, confira se o Power.Ups não é null, como no código acima.

> [!PROBLEM] SupplyInfo.Degraded devolve true.
> Uma unidade da fonte está gasta ou já falhou. Troque a fonte antes que a máquina caia junto com ela ([](jsc:power_supplies)).

> [!SEE] jsc:power_supplies, jsc:upses, jsc:computer_info
