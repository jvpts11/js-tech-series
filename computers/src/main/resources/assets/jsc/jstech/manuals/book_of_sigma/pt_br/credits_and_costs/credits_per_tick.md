---
section: credits_and_costs
order: 480
---
# Quanto uma máquina roda a cada tick

Quem faz os seus programas andarem são os processadores (CPU) do computador. A cada tick, o computador transforma eles em créditos, que são a quantidade de instruções que os programas podem gastar naquele tick. Quanto mais núcleos e mais clock, mais créditos, então o mesmo programa termina antes em um computador melhor.

A conta é assim: para cada processador do computador, ele multiplica o número de núcleos pelo clock em megahertz (MHz), e soma tudo. Núcleos são as partes de um processador que trabalham ao mesmo tempo ([Processadores](jsc:processors)). Se os seus programas estão lentos, é o primeiro lugar para olhar.

Depois ele divide essa soma por oito e joga fora o que sobrar. Um computador com processador sempre recebe pelo menos 32 créditos. Já um computador sem nenhum não recebe nada, então os programas dele nem andam. E não tem limite para cima: quanto mais rápido o processador, mais créditos.

Table: Créditos de alguns processadores

| Processador | Núcleos vezes MHz | Créditos por tick |
| --- | --- | --- |
| Nenhum instalado | 0 | 0 |
| Integra 486DX2 | 66 (1 núcleo a 66 MHz) | 32, o mínimo que um computador recebe |
| Integra Pentix III-S 1400 | 1.400 (1 núcleo a 1.400 MHz) | 175 |
| Integra Centro c5 750 | 10.640 (4 núcleos a 2.660 MHz) | 1.330 |
| Integra Centro c5 4690K | 14.000 (4 núcleos a 3.500 MHz) | 1.750 |
| Velocion Awayken 9 5900X | 44.400 (12 núcleos a 3.700 MHz) | 5.550 |

Como um segundo tem 20 ticks, o último da tabela roda 111.000 instruções por segundo. Um programa também consegue medir o que ele mesmo gasta: o Stopwatch.Credits conta os créditos desde que você iniciou o cronômetro ([](jsc:calendar_library)).

A descrição de um processador também mostra uma capacidade em itens por tick (it/t). Não confunda: aquele número é do trabalho da rede, e não da velocidade de um programa. Para um programa, o que vale são os créditos.

E tem quatro coisas que deixam um programa mais lento do que o computador permite:

- Calor. Um processador quente demais diminui o próprio clock, até um quarto dele, e os créditos caem junto ([](jsc:cooling)).
- Swap. Um programa que teve a memória passada para o disco roda só a uma parte da velocidade dele ([](jsc:swap)).
- Tradutor. Um programa compilado para outra linha de processadores roda mais devagar por meio de um ([](jsc:processors)).
- Máquina virtual. Ela só tem a parte dela dos processadores da máquina em que está ([](jsc:virtual_machines)).

> [!DEFINE] Crédito
> A quantidade de instruções que os processadores de um computador dão para os programas dele em um tick.

## A cada tick

A cada tick, o computador confere se está funcionando. Se ele está ligado e todas as peças que precisa estão lá, os programas rodam. Se ele foi desligado, ou se tiraram uma peça de que ele precisa, todos os programas são parados, e cada um tem a chance de se despedir, dentro de um limite.

## A vez de cada um dentro do tick

Os créditos do tick são divididos entre os programas em rodadas. Em cada rodada, um programa usa até 64 créditos ou, quando sobrou pouco, uma parte igual do que resta. O programa que termina, ou que fica esperando alguma coisa, abre mão da vez pelo resto do tick, e os outros ficam com o que ele deixou. Por isso, um programa preso em um loop infinito nunca trava os outros: ele só gasta a parte dele.

Todo programa tem uma prioridade. Um programa low fica de fora em uma rodada sim, outra não, e um idle só roda quando nenhum dos outros tem o que fazer. A prioridade é o terceiro argumento do Program.Start, depois do arquivo e dos argumentos.

Table: Prioridades

| Prioridade | O que faz |
| --- | --- |
| `low` | Fica de fora em uma rodada sim, outra não. |
| `medium` | É a padrão, e roda em todas as rodadas. |
| `high` | Roda em todas as rodadas, igual à medium. Em um sistema seu, com um kernel próprio, tem duas vezes por rodada. |
| `idle` | Só roda enquanto todos os outros programas estão esperando ou já terminaram. |

## Trabalho para outros computadores

Quando um computador trabalha para um computador do [ComputerCraft](jsc:computercraft_side), por meio de um [Gateway de Rede](jsc:network_gateway), quem paga são os créditos dele. Então, nos ticks seguintes, os programas dele recebem menos créditos, até a conta ser paga.

Se a conta for maior que os créditos de um tick, o resto passa para o próximo. E um computador sem nenhum programa rodando também paga, um tick de cada vez.

## O limite da despedida

Quando você para um script, ele ainda pode arrumar as coisas no OnDestroy, e um programa que usa exceções roda os blocos finally em que estava. Essa despedida tem um limite de 4.096 instruções por tick, dividido entre todos os programas parados naquele tick. Se o limite acaba com um programa ainda se despedindo, ele é parado onde estiver, e o que for parado depois nem chega a se despedir.

Quando o computador é desligado, ou perde uma peça de que precisa, o limite é dividido em partes iguais entre os programas parados. Já um programa encerrado com kill -9 não se despede.

## Se algo der errado

> [!PROBLEM] Os programas não andam nem um pouco.
> O computador está sem processador, ou falta alguma outra peça de que ele precisa. Coloque o que falta nele.

> [!PROBLEM] Um programa está lento em um computador antigo.
> Os processadores dele têm poucos núcleos ou pouco clock, então ele recebe menos créditos. Coloque processadores melhores ([Processadores](jsc:processors)), ou faça o programa trabalhar menos a cada tick ([](jsc:call_costs)).

> [!PROBLEM] Um programa ficou lento em um computador em que ele rodava bem.
> Olhe a temperatura e a memória livre do computador. Quente demais, ele diminui o clock; com pouca memória, ele passa programas para o disco.

> [!PROBLEM] Alguns programas param sem se despedir.
> Vários programas foram parados no mesmo tick, e todos dividem o mesmo limite. Pare menos programas de uma vez.

> [!SEE] jsc:call_costs, jsc:saved_with_world
