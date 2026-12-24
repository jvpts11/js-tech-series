---
section: system_v_software
order: 352
---
# Jogando Snake no terminal

O UNIX System V já vem com o Snake, então não precisa instalar nada: digite snake no prompt. Num computador Vintage o UNIX não tem área de trabalho, e por isso o jogo toma o terminal inteiro em vez de abrir uma janela.

A arena é desenhada com caracteres, com uma moldura em volta. A sua cobra é verde, com a cabeça mais clara, e a comida é vermelha. Coma para crescer e marcar pontos: cada comida vale 10, e um pouco mais conforme a cobra cresce. O jogo acaba quando ela bate numa parede ou nela mesma.

1. Digite snake e aperte [[Enter]].
2. Aperte uma seta para começar. Dali em diante a cobra anda sozinha, e você só vira ela.
3. Quando aparecer "Fim de jogo", aperte [[N]] para jogar outra, ou [[Q]] para sair.

Table: As teclas

| Tecla | O que faz |
| --- | --- |
| As setas, ou W, A, S e D | Viram a cobra. A primeira começa o jogo. |
| N | Começa uma partida nova. |
| Q, F3 ou Esc | Sai do jogo e devolve o terminal ao prompt. |

A linha em cima da arena mostra a sua pontuação e o seu recorde desde que abriu o jogo. Quando você sai, o recorde não fica guardado.

```command
id: jsc:command/unix/snake
```

> [!SEE] jsc:kubiki, jsc:games, jsc:system_v_overview
