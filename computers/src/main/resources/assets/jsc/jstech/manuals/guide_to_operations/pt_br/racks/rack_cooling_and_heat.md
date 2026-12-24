---
section: racks
order: 59
---
# Resfriamento e calor

Um rack tem uma temperatura só para o gabinete inteiro, e todas as máquinas dele dividem ela. Quanto mais você enche o rack, mais ele esquenta, e passando de certo ponto as máquinas ficam lentas e, no fim, desligam. Para isso não acontecer, você usa Unidades de Refrigeração e Painéis de Ventilação, e nos racks que aceitam, água.

> [!DEFINE] Orçamento de calor
> Os watts de calor que um rack consegue tirar. Com uma carga igual a ele, nas planícies, o rack fica em 80 °C.

O orçamento de calor de um rack é de 1.000 W, sem nada. Cada Unidade de Refrigeração soma o que a era dela dá, cada Painel de Ventilação soma 500 W, e todos contam, em qualquer lugar do rack. O Rack de IA já começa com 5.000 W ([](jsc:ai_racks)).

```table
source: jsc:cooling_units
caption: Unidades de Refrigeração
heads: Unidade | Era | Soma ao orçamento de calor
```

A carga é o que as máquinas com a baia ligada estão consumindo naquele momento: os processadores, as placas, a memória e os discos, tudo somado. Uma máquina parada consome 30% dos watts das peças dela, e trabalhando no máximo, todos. Então, para não ter surpresa, conte todos.

## O que a temperatura faz

A temperatura do rack segue as mesmas regras da de um computador ([](jsc:cooling)): a do ambiente, mais 60 °C vezes a carga dividida pelo orçamento de calor. O ambiente fica em uns 20 °C nas planícies, 38 °C no deserto e 8 °C na neve, então o mesmo rack esquenta mais no deserto.

- Até 80 °C, todas as máquinas rodam na velocidade máxima.
- De 80 °C a 90 °C, a velocidade cai aos poucos, até 85%.
- Em 90 °C, todas as máquinas ficam mais lentas na mesma proporção, só o bastante para o rack não passar dali, e nunca abaixo de 25%.
- Em 100 °C, quando nem 25% segura o calor, todas as máquinas do rack desligam na hora. Os discos em uso podem perder uma parte do que guardam, e nenhuma baia liga até o rack esfriar abaixo de 60 °C.

A {{table}} mostra algumas cargas, nas planícies.

Table: Algumas cargas, nas planícies

| Carga | Orçamento de calor | Temperatura | Quanto da velocidade sobra |
| --- | --- | --- | --- |
| 1.000 W | 1.000 W | 80 °C | 100% |
| 1.500 W | 1.000 W | 90 °C | 66% |
| 2.000 W | 1.000 W | 90 °C | 50% |
| 4.000 W | 1.000 W | 91 °C | 25%, o mínimo |
| 5.000 W | 1.000 W | 108 °C | Desligamento térmico: todas as máquinas desligam |
| 5.000 W | 2.500 W, com uma Unidade de Refrigeração da Standard | 90 °C | 50% |

Essa lentidão corta a capacidade de cada servidor, inclusive o bônus das placas de vídeo dele, e gasta as fontes duas vezes mais rápido.

## Como manter um rack frio

1. Some os watts de tudo o que você pretende rodar no rack.
2. Monte Unidades de Refrigeração e Painéis de Ventilação até o orçamento de calor passar dessa soma ([](jsc:rack_equipment)). Eles ocupam unidades de rack, então reserve lugar para eles.
3. Na tela do rack, clique numa Unidade de Refrigeração ou num Painel de Ventilação para ler o cartão. Ele mostra quanto aquela unidade soma (SOMA), o orçamento do rack (ORÇAMENTO), a carga naquele momento (CARGA LIGADA), a temperatura (TEMP) e a velocidade das máquinas (MÁQUINAS).

O cabeçalho da tela do rack mostra LIMITADO, com a temperatura e a proporção, enquanto as máquinas estão mais lentas.

Já o Rack de Supercomputador e o Rack de IA conseguem tirar 8.000 W a mais com água. É assim que se resfria um rack cheio de nós, porque com ele cheio não sobra lugar para uma Unidade de Refrigeração ([](jsc:liquid_cooling)).

## Se algo der errado

> [!PROBLEM] O rack mostra LIMITADO.
> Desligue as baias das máquinas de que você não precisa, ou coloque mais uma Unidade de Refrigeração ou um Painel de Ventilação ([](jsc:rack_equipment)).

> [!PROBLEM] O rack mostra SEM ÁGUA.
> É um rack que aceita água, está mais quente do que o ar dá conta, e não chega água nele. Use um balde de água nele e confira os canos ([](jsc:liquid_cooling)).

> [!PROBLEM] Todos os servidores do rack apagaram de uma vez.
> O rack chegou a 100 °C e se desligou. Espere ele esfriar abaixo de 60 °C, e coloque mais resfriamento ou tire carga antes de ligar as baias de novo.

> [!SEE] jsc:rack_equipment, jsc:liquid_cooling, jsc:cooling
