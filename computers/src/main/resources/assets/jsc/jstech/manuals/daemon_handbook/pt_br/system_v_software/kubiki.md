---
section: system_v_software
order: 353
---
# Jogando Kubiki no terminal

O UNIX System V já vem com o Kubiki, os blocos que caem, então não precisa instalar nada: digite kubiki no prompt. Num computador Vintage o UNIX não tem área de trabalho, e por isso o jogo toma o terminal inteiro em vez de abrir uma janela.

As peças têm quatro quadrados e caem num poço de dez casas de largura por vinte de altura. Mova e gire cada uma enquanto ela cai, para encher as linhas. Quando uma linha enche de parede a parede, ela some, e tudo que está em cima desce. Limpar várias linhas com uma peça só rende muito mais: uma linha vale 100 pontos, quatro de uma vez valem 800, e quanto maior o seu nível, mais elas valem. A cada dez linhas você sobe um nível, e as peças caem mais rápido.

O jogo acaba quando uma peça nova não cabe mais lá em cima. Os quadrados apagados embaixo da peça mostram onde ela vai parar se você largar.

A {{table}} mostra as teclas.

Table: As teclas

| Tecla | O que faz |
| --- | --- |
| Setas para a esquerda e para a direita, ou A e D | Movem a peça uma casa. A primeira tecla começa o jogo. |
| Seta para cima, ou W | Gira a peça. O Z gira para o outro lado. |
| Seta para baixo, ou S | Faz a peça descer uma linha. |
| Espaço | Larga a peça lá embaixo de uma vez. |
| P | Pausa o jogo e continua. |
| M | Desliga a música e liga de novo. |
| N | Começa uma partida nova. |
| Q, F3 ou Esc | Sai do jogo e devolve o terminal ao prompt. |

Do lado do poço aparecem a próxima peça, os seus pontos, as linhas que você limpou, o nível e o seu recorde desde que abriu o jogo. Quando você sai, o recorde não fica guardado.

Enquanto você joga, o computador toca a música do jogo, a Korobeiniki. Com uma placa de som ela sai completa, com as quatro vozes. Sem placa de som, o alto-falante do gabinete apita só a melodia.

```command
id: jsc:command/unix/kubiki
```

> [!SEE] jsc:snake, jsc:games, jsc:system_v_overview
