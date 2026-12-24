---
section: library_readings
order: 456
---
# Thermal: a temperatura da máquina

Com o Thermal, um programa acompanha o calor da máquina em que roda: a temperatura dela, o calor que as peças geram, o que a refrigeração consegue tirar e quanto do clock sobra depois disso. Isso interessa ao programa porque uma máquina quente roda tudo mais devagar, e uma que chega a 100 °C desliga. O Thermal já vem na biblioteca, em System.Machine: escreva using System.Machine.\*; no topo do arquivo. Ele existe desde o Sigma# 3 ([](jsc:sigma_version_three)).

A {{table}} mostra os membros do Thermal.

Table: Membros do Thermal

| Membro | O que devolve |
| --- | --- |
| `Thermal.Known` | True quando a máquina tem uma temperatura só dela. Quando é false, o ClockPercent dá 100 e as outras leituras dão 0 ou false. |
| `Thermal.Celsius` | A temperatura da máquina agora, em graus Celsius (°C). |
| `Thermal.AmbientCelsius` | A temperatura do lugar em volta, em °C. |
| `Thermal.HeatWatts` | O calor que as peças geram, em watts. |
| `Thermal.BudgetWatts` | O orçamento de calor: quanto a refrigeração consegue tirar, em watts. |
| `Thermal.ClockPercent` | A parte do clock que sobra com o calor, de 25 a 100. É nessa velocidade que os programas rodam. |
| `Thermal.Throttled` | True enquanto a máquina baixa o clock para não passar de 90 °C. |
| `Thermal.LastTripCelsius` | A temperatura em que ela estava quando desligou por calor pela última vez, em °C, ou 0 se isso nunca aconteceu. |

Quando as peças geram mais calor do que o orçamento, a máquina esquenta até ter que baixar o clock. Já um servidor em um rack lê o calor do rack, que é o mesmo para todos os servidores dele.

Estas linhas, dentro de um método do programa, avisam quando o calor deixa a máquina mais lenta:

```sgs Heat.sgs
if (Thermal.Throttled) {
    Console.PrintLine("Too hot: running at " + Thermal.ClockPercent + "%");
}
```

> [!DEFINE] Orçamento de calor
> Quanto calor a refrigeração de uma máquina consegue tirar dela, em watts.

> [!DEFINE] Throttling
> Baixar o clock para gerar menos calor, e assim ficar em uma temperatura segura.

## Se algo der errado

> [!PROBLEM] Thermal.Known devolve false.
> A máquina não tem uma temperatura só dela: quem resfria ela é alguma coisa de fora.

> [!PROBLEM] Thermal.Throttled não sai do true.
> As peças geram mais calor do que a refrigeração tira. Coloque um cooler melhor, ou mais ventoinhas ([](jsc:cooling)).

> [!SEE] jsc:cooling, jsc:rack_cooling_and_heat, jsc:computer_info
