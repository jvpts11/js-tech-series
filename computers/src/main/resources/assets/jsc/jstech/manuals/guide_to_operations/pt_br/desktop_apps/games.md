---
section: desktop_apps
order: 85
icon: jsc:monitor
---
# Campo Minado, Paciência, Snake e Kubiki

Quatro jogos rodam nos sistemas com área de trabalho. O Campo Minado, o Snake e o Kubiki existem desde a Vintage; a Paciência chega com a Legacy. Cada um é instalado como qualquer outro programa ([](jsc:programs)), e precisa de 1 megabyte (MB) de memória.

## Campo Minado

Revele uma célula para ver quantas minas a tocam. Um número mostra essa contagem, na sua própria cor. Uma célula vazia abre as células ao redor dela. Você marca com uma bandeira uma célula que acha que tem uma mina.

> [!DEFINE] Bandeira
> Uma bandeira que você coloca em uma célula que acha que tem uma mina.

```drawing jsc:desktop 97 O Campo Minado no GNOME.
{"system":"jsc:debian","desktop":"jsc:gnome","windows":[{"program":"jsc:minesweeper","x":60,"y":30,"w":190,"h":232}]}
```

Table: Níveis do Campo Minado

| Nível | Botão | Grade | Minas |
| --- | --- | --- | --- |
| Iniciante | `Beg` | 9 por 9 | 10 |
| Intermediário | `Int` | 16 por 16 | 40 |
| Especialista | `Exp` | 16 por 30 | 99 |

O jogo começa no nível Iniciante.

## Paciência

Paciência é Klondike. Você tira uma carta por vez do Estoque, a pilha virada para baixo, para o descarte, que guarda as cartas que você tirou. As sete colunas de cartas são as Colunas, e as quatro pilhas, uma para cada naipe, são as fundações, construídas do ás até o rei.

> [!DEFINE] Coluna
> As sete colunas de cartas da Paciência, onde as cartas ficam dispostas em fila.

> [!DEFINE] Fundação
> Uma das quatro fundações da Paciência, pilhas onde um naipe é montado do ás ao rei.

```drawing jsc:desktop 97 A Paciência no Frames XP.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:solitaire","x":60,"y":20,"w":240,"h":170}]}
```

Table: Pontos na Paciência

| Movimento | Pontos |
| --- | --- |
| Descarte para Coluna | 5 pontos |
| Virar uma carta | 5 pontos |
| Para uma Fundação | 10 pontos |
| De uma Fundação de volta para a Coluna | menos 15 pontos |
| Descarte de volta para o estoque | menos 100 pontos |

A janela mostra a pontuação e os movimentos, e diz "Você venceu" quando o jogo termina. O botão Novo inicia outro jogo.

## Snake

O Snake roda em uma grade de 20 por 12 células. Você come a comida para crescer, e cada comida vale 10 pontos. A cobra começa com tamanho 4. Pressione uma tecla de seta para começar.

A velocidade define quantos ticks passam entre dois passos. Um tick é a pulsação do jogo, e 20 ticks formam um segundo ([](jsc:units_and_ticks)).

```drawing jsc:desktop 97 O Snake no Frames 95.
{"system":"jsc:frames_95","windows":[{"program":"jsc:snake","x":60,"y":20,"w":220,"h":170}]}
```

A {{table}} mostra as velocidades do Snake.

Table: Velocidades do Snake

| Velocidade | Um passo a cada |
| --- | --- |
| Lenta | 6 ticks |
| Normal | 4 ticks |
| Rápida | 2 ticks |

Com as paredes ligadas, bater em uma parede encerra o jogo. Com as paredes desligadas, a grade dá a volta, e só bater em si mesma encerra o jogo. A janela mostra a pontuação, a melhor pontuação e o tamanho, e diz "Fim de jogo" quando você perde.

## Kubiki

O Kubiki é o jogo dos blocos que caem. Peças de quatro quadrados, em sete formas, caem num poço de 10 casas de largura e 20 de fundo. Você desliza e gira cada peça enquanto ela cai, para que as peças encham linhas. Uma linha cheia de parede a parede some, e as linhas de cima descem. O jogo acaba quando uma peça nova não tem lugar no alto. Aperte uma seta para começar.

```drawing jsc:desktop 97 O Kubiki no Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:kubiki","x":80,"y":10,"w":200,"h":220}]}
```

A {{table}} mostra as teclas do Kubiki:

Table: As teclas do Kubiki

| Tecla | O que faz |
| --- | --- |
| Setas para a esquerda e para a direita | Deslizam a peça uma casa |
| Seta para cima | Gira a peça; Z gira-a para o outro lado |
| Seta para baixo | Faz a peça descer uma linha |
| Espaço | Larga a peça onde ela pousa |
| P, M, N | Pausa, música desligada ou ligada, partida nova |

Linhas limpas de uma vez valem mais:

Table: Pontos no Kubiki

| Linhas limpas de uma vez | Pontos |
| --- | --- |
| 1 | 100 vezes o nível mais 1 |
| 2 | 300 vezes o nível mais 1 |
| 3 | 500 vezes o nível mais 1 |
| 4 | 800 vezes o nível mais 1 |
| Uma linha descida | 1 |
| Uma linha largada | 2 |

Cada 10 linhas limpas fazem um nível, e a cada nível as peças caem mais depressa. O botão Sombra mostra onde a peça pousaria. Enquanto uma partida corre, o computador toca a música do jogo, o Korobeiniki: pela placa de som em quatro vozes, ou bipada pelo alto-falante da caixa numa máquina sem placa. O botão Música, ou M, desliga-a.

A música vem do próprio computador, então ela toca também quando o jogo está aberto num monitor, e continua tocando quando você se afasta da tela. Ela fica em silêncio quando nenhum jogador está perto o bastante para ver o jogo, e volta quando um está: do ponto em que o jogo está, não do começo.

> [!SEE] jsc:programs, jsc:units_and_ticks
