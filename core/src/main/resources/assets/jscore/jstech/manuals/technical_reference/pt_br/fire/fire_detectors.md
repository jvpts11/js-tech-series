---
section: fire
order: 27
icon: jscore:smoke_detector
covers: [jscore:smoke_detector, jscore:heat_detector]
---
# Detectores de Incêndio

## O que é

São dois detectores que ficam pendurados no teto. O Detector de Fumaça percebe a fumaça que sobe até ele, e o Detector de Calor percebe quando o ar chega a 57 °C. A luzinha acende enquanto eles estão disparados, e nenhum dos dois gasta energia.

## Para que serve

Para avisar que começou um incêndio, ou para acionar com redstone o que você quiser nessa hora: um sino, uma luz, uma porta.

> [!DEFINE] Obscurecimento
> Quanto da luz a fumaça tira, em porcentagem. O Detector de Fumaça dispara com 10%.

## Como conseguir

Eles não têm receita. Pegue na aba criativa J's Tech.

## Como usar

1. Coloque o detector embaixo de um bloco inteiro, em cima do que pode pegar fogo. Ele fica pendurado naquele bloco, e cai se você tirar o bloco.
2. Leve redstone de qualquer lado dele até o que deve responder. Enquanto está disparado, ele dá sinal 15 por todos os lados.
3. Faça um teste: acenda um fogo embaixo e veja se a luzinha acende e se a redstone responde.

Cada um pode dizer só se há fogo, ou quanta fumaça ou calor está lendo. Para escolher, agache e use uma [Sonda de Sinal](jscore:signal_probe) nele.

Na maioria dos lugares, use o Detector de Fumaça. Ele dispara antes: um bloco pegando fogo já basta, até 12 blocos abaixo dele e uns 4 para o lado. O Detector de Calor é para onde fumaça é normal, como em cima de uma sala de fornos: um bloco pegando fogo dispara ele a uns 4 blocos, e um incêndio maior, de mais longe.

## O que pode dar errado

> [!PROBLEM] Ele nunca dispara.
> A fumaça sobe, então o Detector de Fumaça não vê um fogo que está acima dele. Pendure mais alto e em cima do fogo, ou use mais de um numa sala grande. O Detector de Calor precisa ficar ainda mais perto.

> [!PROBLEM] Não dá para colocar ele.
> Ele só fica na parte de baixo de um bloco inteiro: não vai em escada, em vidraça nem no ar.

> [!SEE] jscore:sprinkler, jscore:extinguishers
