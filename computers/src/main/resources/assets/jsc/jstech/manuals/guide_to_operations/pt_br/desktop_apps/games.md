---
section: desktop_apps
order: 85
icon: jsc:monitor
---
# Campo Minado, Paciência, Snake e Kubiki

Os computadores também servem para passar o tempo: a Midsoft fez quatro jogos para os sistemas com área de trabalho. São os programas mais leves que existem, já que cada um ocupa 1 megabyte (MB) de memória em uma máquina Legacy, então rodam até em computador lento.

Nenhum sistema vem com eles. Os discos estão nas construções abandonadas da era de cada um ([](jsc:abandoned_buildings)) e à venda com o Programador ([](jsc:computer_villagers)), e se o Mirror da sua rede já tem um deles, dá para instalar pelo nome ([](jsc:programs)). Qualquer computador com área de trabalho roda os quatro.

Table: Os quatro jogos

| Jogo | Vem em | Nome dele | Espaço em disco |
| --- | --- | --- | --- |
| Campo Minado | Um disquete da era Vintage | `mines` | 16 MB |
| Snake | Um disquete da era Vintage | `snake` | 8 MB |
| Kubiki | Um disquete da era Vintage | `kubiki` | 8 MB |
| Paciência | Um CD da era Legacy | `solitaire` | 16 MB |

O UNIX System V roda dois deles sem área de trabalho e sem instalar nada: digite snake ou kubiki no prompt, e o jogo toma o terminal inteiro. Para sair, aperte Q.

## Campo Minado

Ao abrir uma célula, você vê quantas minas encostam nela: é o número que aparece, cada um na sua cor. Se ela estiver vazia, as células em volta abrem junto. Onde você acha que tem uma mina, coloque uma bandeira. Você vence quando todas as células sem mina estão abertas.

Clique para abrir uma célula, e clique com o botão direito para colocar ou tirar a bandeira. A primeira célula que você abre nunca tem mina. A carinha no alto começa outra partida.

> [!DEFINE] Bandeira
> A marca que você coloca em uma célula onde acha que tem uma mina.

```drawing jsc:desktop 97 O Campo Minado no GNOME.
{"system":"jsc:debian","desktop":"jsc:gnome","windows":[{"program":"jsc:minesweeper","x":60,"y":30,"w":190,"h":232}]}
```

Table: Níveis do Campo Minado

| Nível | Botão | Grade | Minas |
| --- | --- | --- | --- |
| Iniciante | `Inic` | 9 por 9 | 10 |
| Intermediário | `Inter` | 16 por 16 | 40 |
| Especialista | `Esp` | 16 por 30 | 99 |

O jogo começa no Iniciante.

## Paciência

É a Klondike, a paciência mais conhecida. Você vira uma carta por vez do estoque, a pilha fechada, e ela vai para o descarte. As sete colunas de cartas formam a mesa, e as quatro pilhas, uma para cada naipe, são as fundações, montadas do ás até o rei.

Na mesa as cartas descem a partir do rei, alternando vermelha e preta. Clique no estoque para virar uma carta, arraste uma carta ou uma sequência para mover, e clique duas vezes em uma carta para mandar ela para a fundação. Quando só restam cartas viradas para cima, o botão Concluir termina a partida por você.

> [!DEFINE] Mesa
> As sete colunas de cartas da Paciência, onde as cartas ficam dispostas lado a lado.

> [!DEFINE] Fundação
> Uma das quatro pilhas da Paciência em que um naipe é montado do ás até o rei.

```drawing jsc:desktop 97 A Paciência no Frames XP.
{"system":"jsc:frames_xp","windows":[{"program":"jsc:solitaire","x":60,"y":20,"w":240,"h":170}]}
```

Table: Pontos na Paciência

| Jogada | Pontos |
| --- | --- |
| Do descarte para a mesa | 5 pontos |
| Virar uma carta | 5 pontos |
| Para uma fundação | 10 pontos |
| De uma fundação de volta para a mesa | menos 15 pontos |
| O descarte de volta para o estoque | menos 100 pontos |

A janela mostra os pontos e as jogadas, e diz "Você venceu" quando a partida acaba. O botão Novo começa outra.

## Snake

É o jogo da cobrinha, em uma grade de 20 por 12 células. Ela come a comida para crescer, e cada comida vale 10 pontos. A cobra começa com tamanho 4. Aperte uma seta para começar, e vire com as setas ou com W, A, S e D.

A velocidade define quantos ticks passam entre um passo e outro. O tick é a batida do jogo, e 20 ticks dão um segundo ([](jsc:units_and_ticks)).

```drawing jsc:desktop 97 O Snake no Frames 95.
{"system":"jsc:frames_95","windows":[{"program":"jsc:snake","x":60,"y":20,"w":220,"h":170}]}
```

A {{table}} mostra as velocidades do Snake.

Table: Velocidades do Snake

| Velocidade | Um passo a cada |
| --- | --- |
| Lento | 6 ticks |
| Normal | 4 ticks |
| Rápido | 2 ticks |

O botão Paredes liga e desliga as paredes. Com elas ligadas, bater em uma acaba com o jogo. Com elas desligadas, a cobra sai por um lado e entra pelo outro, e só bater nela mesma acaba com o jogo. A janela mostra a pontuação, o recorde e o tamanho, e diz "Fim de jogo" quando você perde.

## Kubiki

É o jogo dos blocos que caem. Peças de quatro quadrados, em sete formatos, caem em um poço de 10 células de largura e 20 de altura. Você desliza e gira cada peça enquanto ela cai, para encaixar todas e encher as linhas. Uma linha cheia de parede a parede some, e as de cima descem. O jogo acaba quando uma peça nova não cabe mais no topo. Aperte uma seta para começar.

```drawing jsc:desktop 97 O Kubiki no Frames 10.
{"system":"jsc:frames_10","windows":[{"program":"jsc:kubiki","x":80,"y":10,"w":200,"h":220}]}
```

A {{table}} mostra as teclas do Kubiki:

Table: As teclas do Kubiki

| Tecla | O que faz |
| --- | --- |
| Setas para a esquerda e para a direita | Deslizam a peça uma célula |
| Seta para cima | Gira a peça; Z gira para o outro lado |
| Seta para baixo | Desce a peça uma linha |
| Espaço | Solta a peça onde ela vai pousar |
| P, M, N | Pausa, liga ou desliga a música, partida nova |

Limpar várias linhas de uma vez vale mais, e vale ainda mais em um nível mais alto. O nível da janela começa em 0, e cada linha da {{table}} é multiplicada pelo nível mais 1:

Table: Pontos no Kubiki

| O que você faz | Pontos |
| --- | --- |
| Limpar 1 linha | 100 |
| Limpar 2 linhas de uma vez | 300 |
| Limpar 3 linhas de uma vez | 500 |
| Limpar 4 linhas de uma vez | 800 |

Descer a peça com a seta dá 1 ponto por linha, e soltar ela dá 2 pontos por linha, em qualquer nível.

A cada 10 linhas limpas você sobe um nível, e as peças passam a cair mais rápido. O botão Sombra mostra onde a peça vai pousar. Durante a partida o computador toca a música do jogo, a Korobeiniki: em quatro vozes pela placa de som, ou em bipes pelo alto-falante do gabinete, se a máquina não tem uma ([](jsc:sound_cards)). O botão Música, ou a tecla M, desliga a música.

Quem toca é o próprio computador, então a música também sai quando o jogo está aberto em um monitor, e continua tocando quando você se afasta da tela. Ela para quando não tem nenhum jogador perto o bastante para ver o jogo, e volta quando alguém chega: do ponto em que o jogo está, e não do começo.

## Se algo der errado

> [!PROBLEM] O jogo não responde às teclas.
> O teclado está com outra janela. Clique na janela do jogo antes.

> [!PROBLEM] O computador não instala o jogo.
> O sistema dele não tem área de trabalho, ou o disco está sem espaço. Veja o que a instalação diz ([](jsc:programs)).

> [!SEE] jsc:programs, jsc:units_and_ticks
