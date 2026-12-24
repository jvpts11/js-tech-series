---
section: how_things_are_counted
order: 14
---
# Unidades e ticks

Neste manual e nas telas aparecem várias unidades, e esta página explica cada uma, para os números fazerem sentido. Quando algum número deixar você na dúvida, é só voltar aqui.

Table: As unidades deste livro

| Unidade | O que ela mede |
| --- | --- |
| `item` | Uma unidade de qualquer coisa que a rede guarda. O espaço dos discos é contado em itens. |
| `mB` | Um milésimo de um balde de fluido. |
| `KB, MB, GB, TB, PB` | O tamanho de um disco, de um módulo de memória ou de um programa: kilobytes, megabytes, gigabytes, terabytes e petabytes, cada um 1.024 vezes o anterior. |
| `it/t` | Itens por tick: quanto um processador dá conta de fazer, e quanto um cabo leva. |
| `W, kW` | Watts e quilowatts: quanta potência uma fonte dá e quanta uma peça consome. |
| `J, kJ, MJ` | Joules: uma quantidade de energia, como a que uma bateria guarda. |
| `FE, FE/t` | Forge Energy, a energia que a maioria dos mods usa, e quanto dela passa a cada tick. |
| `GHz, MHz` | A velocidade do clock de um processador. |
| `°C` | A temperatura de uma peça ou de um computador. |
| `s` | Segundos. É neles que o gerenciador de inicialização faz a contagem. |

> [!DEFINE] Tick
> Uma batida do jogo. São 20 ticks por segundo, então um tick dura um vigésimo de segundo.

> [!DEFINE] Itens por tick (it/t)
> Quantos itens um processador dá conta de tratar em um tick. Quanto mais rápido o processador, mais itens por tick.

O jogo também conta o tempo em ticks. Os 5 segundos que o gerenciador de inicialização espera, por exemplo, são 100 ticks ([](jsc:boot_menu)).

Watts são o que uma máquina puxa por segundo, já FE/t é o que ela puxa por tick. Então 20 W são 1 FE/t, e um computador que puxa 400 W da linha pede 20 FE/t ao gerador do outro mod ([](jsc:power_supplies)).

A memória também é contada em itens: o buffer de cada módulo guarda um item a cada 4 MB do tamanho dele. Já nos discos a conta depende da era de cada um ([](jsc:items_as_data)).

> [!SEE] jsc:items_as_data, jsc:boot_menu
