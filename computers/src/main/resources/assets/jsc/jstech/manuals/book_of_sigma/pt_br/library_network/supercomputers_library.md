---
section: library_network
order: 452
---
# Supercomputers: a lista TOP500 e o tempo

O seu programa lê a lista TOP500 do servidor, os supercomputadores que correram o LINPACK ordenados pela velocidade ([](jsc:top500)), e o tempo de hoje como a previsão da sua rede o vê ([](jsc:weather_forecasts)).

Table: Membros de Supercomputers

| Membro | O que faz |
| --- | --- |
| `Supercomputers.Top500` | A lista, o primeiro lugar primeiro, como uma lista de Top500Entry. Lê-la custa por cada linha. |
| `Supercomputers.WeatherToday` | O tempo de hoje em palavras, como a previsão mais recente da rede o diz; limpo quando não há nenhuma. |

## O que um Top500Entry guarda

Table: Campos de Top500Entry

| Campo | O que guarda |
| --- | --- |
| `Top500Entry.Rank` | O lugar na lista, a partir de 1. |
| `Top500Entry.System` | O nome do supercomputador. |
| `Top500Entry.Owner` | O jogador dono da máquina. |
| `Top500Entry.Network` | A rede em que está. |
| `Top500Entry.Nodes` | Quantos nós correram o LINPACK. |
| `Top500Entry.Era` | A era dos seus nós. |
| `Top500Entry.Rmax` | A velocidade que o LINPACK mediu, em petaflops, como 1.25 PF. |
| `Top500Entry.Power` | O que consumiu enquanto corria, em quilowatts, como 48 kW. |

## Se algo der errado

> [!PROBLEM] Supercomputers.Top500 está vazia.
> Nenhum supercomputador do servidor correu o LINPACK ainda. Envie um com sbatch hpl.

> [!SEE] jsc:top500, jsc:weather_forecasts
