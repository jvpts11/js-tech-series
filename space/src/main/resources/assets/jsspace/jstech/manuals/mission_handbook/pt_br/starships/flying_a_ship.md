---
section: starships
order: 6
icon: jsspace:pilot_seat
---
# Pilotar uma nave

## O que é

Como uma nave pequena voa depois de sair da doca. Ela vai para onde o nariz aponta, sem derrapar, e o que funciona em terra funciona a bordo.

## Para que serve

Decolar na vertical, cruzar a terra, subir ao espaço sem tela de carregamento, acoplar e pousar numa plataforma ou numa pista.

## Como conseguir

Dê partida numa nave construída inteira num [estaleiro](jsspace:shipyard): ela é sua para pilotar.

## Como usar

1. Use o Assento do Piloto para sentar no comando. O HUD acende no vidro da cabine, e na tela inteira na vista de trás ([[F5]]).
2. A tecla de andar para a frente ([[W]]) abre o acelerador, que fica onde você deixar; a de trás ([[S]]) fecha. [[A]] e [[D]] viram a nave. Pular ([[Espaço]]) levanta o nariz, [[C]] abaixa.
3. Abaixo de 10 metros por segundo, os bocais dos motores de ar viram para baixo e a nave paira, de nariz nivelado: pular e [[C]] a levam direto para cima e para baixo. Com rodas, ela desce a no máximo 5 metros por segundo. Com pés, o pouso e a decolagem se fazem sozinhos: pairando a até 30 metros do chão, segure [[C]] e a nave pousa sozinha em uns quatro segundos; parada no chão, segure pular e ela sobe reto 12 metros em três segundos e devolve o comando pairando. Enquanto isso, o comando não responde.
4. Mais rápido, as asas a sustentam. Segure [[Ctrl Esquerdo]] para dar impulso num trecho vazio, bem longe do chão ou no espaço, pelo tempo que quiser; enquanto impulsiona, o nariz vira devagar (`GIRO LENTO`).
5. Continue subindo: setecentos blocos acima do limite de construção do mundo, a nave entra no espaço do seu sistema.
6. No espaço, longe dos mundos, segure [[B]] por um segundo e meio: o motor de pulso carrega e a nave dá o salto a 3.000 metros por segundo, na horizontal, ao longo do nariz, quase sem virar. Segure a tecla de trás ([[S]]) para sair; ela sai sozinha sobre a órbita baixa de um mundo, pronta para descer. Acoplada a outra nave, ela não salta: desacople antes.
7. [[J]] troca o piloto automático: POUSO, ÓRBITA, ACOPLA e desligado. Segurar qualquer tecla do comando devolve o comando a você.
8. Levante do assento com a tecla de agachar ([[Shift Esquerdo]]): o acelerador fecha, e a nave desce devagar e fica estacionada.

A {{table}} mostra o HUD.

Table: O HUD

| Onde | O que mostra |
| --- | --- |
| Topo | O rumo |
| Meio | A escada de arfagem, e o marcador de trajetória no lugar da mira |
| Esquerda | A velocidade, `VEL M/S`, e a barra do impulso, quanto da velocidade do impulso a nave já pegou, âmbar com `GIRO LENTO` embaixo enquanto impulsiona |
| Direita | A altitude, `ALT`, e a subida, `VV` |
| Acima | A energia do reator, `POT`, e o deutério, `D2` |
| Abaixo | O ângulo dos bocais, `BOCAIS`, e `TREM RECOLHIDO` ou `TREM BAIXADO`, âmbar quando baixado |
| Base | O piloto automático, `PA`: `POUSO`, `ÓRBITA`, `ACOPLA`, o ativo aceso |
| Sob o rumo | O salto de pulso: carregando, `PULSO` e os segundos que faltam, com um anel âmbar enchendo em volta do meio; no salto, `PULSO` aceso, `S PARA SAIR`, `X6` depois de `D2`, e o mundo mais próximo num colchete com a distância e o tempo; ao sair, `FIM DO PULSO` emoldurado, e o porquê |

O POUSO assenta a nave na plataforma mais próxima que você pode usar, a até 512 blocos, ou, com rodas, numa pista livre; o losango dele marca o ponto. A ÓRBITA abre o acelerador e sobe a 55 graus, dando impulso onde pode; no espaço, nivela a nave no plano das órbitas baixas e então solta. O ACOPLA, no espaço, leva o colar de acoplagem até o da nave mais próxima a até 200 blocos que deixaria você subir a bordo, ao menos como passageiro, com a cruz dele no outro colar. Quando eles se tocam alinhados, as duas viram uma só; [[J]] solta a nave acoplada.

O deutério do reator dura quatro horas no ar, e arde seis vezes mais depressa no salto de pulso. Sem ele, a nave não dá impulso nem salto; uma doca reabastece.

```card
title: Pouso automático 1/2
[ ] Destino: plataforma livre, ou pista com rodas
[ ] Alcance: até 512 blocos
[ ] Piloto automático: J até acender POUSO
```

```card
title: Pouso automático 2/2
[ ] Mãos livres: nenhuma tecla do comando
[ ] Toque: desce, para e solta
```

```card
title: Pouso manual 1/2
[ ] Velocidade: abaixo de 10 m/s
[ ] Pairar: bocais baixos, TREM BAIXADO
[ ] Descida: tecla C, reto
```

```card
title: Pouso manual 2/2
[ ] Com pés: C abaixo de 30 m, pousa sozinha
[ ] Com rodas: acelerador fechado, rolar até parar
[ ] Estacionada: levantar do comando
```

## O que pode dar errado

> [!PROBLEM] [[J]] pula o POUSO.
> Não há plataforma livre que você possa usar a até 512 blocos, nem pista livre.

> [!PROBLEM] [[Ctrl Esquerdo]] não faz nada.
> A nave está perto demais do chão, ou o reator ficou sem deutério.

> [!CAUTION]
> Os motores de ar respiram o ar. Onde ele é rarefeito demais, eles não sustentam a nave: os propulsores, que não precisam de ar, sustentam o que podem, e além disso ela afunda.

> [!WARNING]
> Desça devagar. Acima de 5 blocos por segundo, os blocos com que a nave toca o chão ficam furados, um a mais a cada 5 blocos por segundo além disso, e acima de 30 a tripulação também se machuca. Os furos se consertam numa doca.
