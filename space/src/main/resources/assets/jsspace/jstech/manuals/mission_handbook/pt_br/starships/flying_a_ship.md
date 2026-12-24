---
section: starships
order: 6
icon: jsspace:pilot_seat
---
# Pilotar uma nave

## O que é

Esta página ensina a voar com uma nave pequena, depois que ela sai da doca. A regra é uma só: ela vai para onde o nariz aponta, sem derrapar. E tudo o que funciona no chão continua funcionando a bordo.

## Para que serve

Para decolar na vertical, atravessar o mapa, subir ao espaço sem tela de carregamento, se acoplar a outra nave e pousar numa plataforma, numa pista ou em chão aberto, tanto no Overworld quanto na Lua e em Marte.

## Como conseguir

Dê a partida numa nave pronta, no [estaleiro](jsspace:shipyard). A partir daí ela é sua.

## Como usar

1. Entre pela Porta da Eclusa ([equipamentos de bordo](jsspace:ship_fittings)) e clique no Assento do Piloto. O HUD acende no vidro da cabine, ou na tela inteira, se você olhar a nave por trás ([[F5]]).
2. Andar para a frente ([[W]]) abre o acelerador, que fica onde você deixar, e andar para trás ([[S]]) fecha. [[A]] e [[D]] viram a nave. Pular ([[Espaço]]) levanta o nariz, e [[C]] abaixa.
3. Abaixo de 10 metros por segundo, os bocais dos motores de ar viram para baixo e a nave fica pairando, com o nariz reto. Aí pular e [[C]] sobem e descem ela na vertical. Com rodas, ela desce no máximo a 5 metros por segundo. Com pés, o pouso e a decolagem são automáticos: pairando a até 30 metros do chão, segure [[C]] e ela pousa em uns quatro segundos; parada no chão, segure pular e ela sobe 12 metros em três segundos e devolve o comando, pairando. Enquanto isso acontece, as teclas não respondem.
4. Mais rápido que isso, quem segura a nave são as asas. Segure [[Ctrl Esquerdo]] para dar impulso, pelo tempo que quiser, desde que esteja a pelo menos 24 blocos do chão ou no espaço. Durante o impulso ela vira bem devagar (`GIRO LENTO`).
5. Para ir ao espaço, é só continuar subindo: setecentos blocos acima do limite de construção do mundo, a nave passa para lá sozinha.
6. No espaço, longe dos mundos, segure [[B]] por um segundo e meio. O motor de pulso carrega, e a nave salta a 3.000 metros por segundo na direção do nariz, quase sem conseguir virar. Segure andar para trás ([[S]]) para sair do salto. Em cima da órbita baixa de um mundo ela sai sozinha, já no ponto de descer. E acoplada a outra nave ela não salta, desacople antes.
7. [[J]] troca o piloto automático: POUSO, ÓRBITA, ACOPLA e desligado. Se você segurar qualquer tecla do comando, ele larga e a nave volta para você.
8. Agache ([[Shift Esquerdo]]) para levantar do assento. O acelerador fecha, e a nave desce devagar e fica estacionada.

### De um mundo para outro

1. Saia do mundo na mão, ou com ÓRBITA, que já deixa a nave reta na órbita baixa.
2. Aponte o nariz para o mundo aonde quer ir, que aparece no céu como um ponto brilhante ou uma esfera, e dê o salto de pulso. A Lua fica a alguns segundos, e Marte, a algumas dezenas.
3. Em cima do mundo, clique no Console de Voo e aperte DEST. Ele mostra os lugares em que você pode descer lá, cada um com a distância: a doca de onde a nave saiu, as plataformas que você pode usar, a sua cama e o lugar da sua última decolagem. Escolha um pela tecla da esquerda, ou LIMPAR para descer embaixo da nave mesmo.
4. Aponte o nariz para baixo e entre no mundo. A nave aparece bem alto, em cima do lugar que você escolheu. A escolha vale para uma descida só.

A {{table}} mostra onde fica cada coisa no HUD.

Table: O HUD

| Onde | O que mostra |
| --- | --- |
| No topo | O rumo |
| No topo, à direita | O caminho de casa: `DECOLAGEM`, com a distância de onde você decolou por último, e `RUMO`, a direção. Na órbita, `ABAIXO` e o ponto do mapa que está embaixo da nave |
| No meio | A inclinação do nariz, e no lugar da mira, um marcador que mostra para onde a nave está indo |
| À esquerda | A velocidade, `VEL M/S`, e a barra do impulso, que mostra quanto da velocidade dele a nave já pegou. Durante o impulso ela fica âmbar, com `GIRO LENTO` embaixo |
| À direita | A altitude, `ALT`, e a velocidade de subida, `VV` |
| Em cima | A energia do reator, `POT`, e o deutério, `D2` |
| Embaixo | O ângulo dos bocais, `BOCAIS`, e `TREM RECOLHIDO` ou `TREM BAIXADO`, em âmbar quando está baixado |
| Na base | O piloto automático, `PA`: `POUSO`, `ÓRBITA` e `ACOPLA`, com o que está ligado aceso |
| Embaixo do rumo | O salto de pulso. Carregando: `PULSO` e os segundos que faltam, com um anel âmbar se enchendo no meio. No salto: `PULSO` aceso, `S PARA SAIR`, `X6` depois de `D2`, e o mundo mais próximo com a distância e o tempo. Na saída: `FIM DO PULSO` e o motivo |

POUSO leva a nave até a plataforma mais próxima que você pode usar, a até 512 blocos, ou até uma pista livre, se ela tem rodas. Um losango marca o lugar. ÓRBITA abre o acelerador, sobe a 55 graus, dá impulso quando pode e, no espaço, endireita a nave no plano das órbitas baixas e larga o comando. ACOPLA só funciona no espaço: ele leva o colar da sua nave até o da mais próxima, a até 200 blocos, desde que ela deixe você entrar pelo menos como passageiro. Uma cruz marca o outro colar. Quando os dois se tocam alinhados, as naves viram uma só, e [[J]] solta de novo.

O deutério do reator dura quatro horas no ar, e gasta seis vezes mais rápido num salto. Sem ele não tem impulso nem salto, e só uma doca enche de novo.

```card
title: Pouso automático 1/2
[ ] Destino: plataforma livre, ou pista
[ ] Distância: até 512 blocos
[ ] Piloto automático: J até acender POUSO
```

```card
title: Pouso automático 2/2
[ ] Mãos fora: não segure nenhuma tecla
[ ] Toque: desce, para e larga
```

```card
title: Pouso na mão 1/2
[ ] Velocidade: abaixo de 10 m/s
[ ] Pairar: bocais baixos, TREM BAIXADO
[ ] Descer: tecla C, reto para baixo
```

```card
title: Pouso na mão 2/2
[ ] Com pés: C abaixo de 30 m, desce só
[ ] Com rodas: acelerador fechado até parar
[ ] Estacionar: levante do comando
```

## O que pode dar errado

> [!PROBLEM] [[J]] pula o POUSO.
> Não tem plataforma livre que você possa usar a até 512 blocos, nem pista livre.

> [!PROBLEM] [[J]] pula o ACOPLA.
> Ele só funciona no espaço, com um Módulo de Acoplagem na sua nave e outra nave que também tenha um, a até 200 blocos, e que deixe você entrar.

> [!PROBLEM] [[Ctrl Esquerdo]] não faz nada.
> Ou a nave está perto demais do chão, ou o deutério do reator acabou.

> [!PROBLEM] [[B]] mostra FIM DO PULSO.
> O motivo aparece junto: a nave está perto de um mundo e com o nariz virado para ele, perto do Sol ou de outra nave, acoplada ou sem deutério. Dentro do ar de um mundo ela nunca salta. Vire o nariz para longe e segure [[B]] de novo.

> [!CAUTION]
> Os motores de ar precisam de ar. Onde ele é fraco demais, quem segura a nave são os propulsores. O que passar da força deles, ela perde em altura.

> [!WARNING]
> Desça devagar. Se bater no chão a mais de 5 blocos por segundo, os blocos de baixo ficam furados, um a mais para cada 5 blocos por segundo além disso. Acima de 30, a tripulação também se machuca. Para consertar os furos, ponha os blocos certos de volta, a bordo ou numa doca.
