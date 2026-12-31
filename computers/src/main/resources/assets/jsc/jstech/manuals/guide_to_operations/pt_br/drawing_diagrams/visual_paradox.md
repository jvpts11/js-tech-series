---
section: drawing_diagrams
order: 700
---
# Visual Paradox

O Visual Paradox é um programa para desenhar diagramas: uma fábrica, um banco de dados, uma rede, uma sala de servidores, jobs ou as classes de um programa. Ele é mais do que papel, porque compara o desenho com o que a sua rede tem e pode mandá-lo para lá, para trabalhar.

> [!DEFINE] Visual Paradox
> O programa que desenha diagramas, compara cada um com o que existe e manda para a rede.

> [!DEFINE] Diagrama
> Um desenho de como as coisas se ligam: caixas para as coisas, linhas para o que passa de uma para a outra.

```drawing jsc:desktop 97 A primeira página: o que dá para desenhar e os últimos diagramas abertos.
{"system":"jsc:frames_11","windows":[{"program":"jsc:visual_paradox","x":4,"y":3,"w":504,"h":311,"example":"start"}]}
```

## Como conseguir

Ele roda em qualquer computador com janelas, do Legacy em diante. Você consegue como qualquer programa ([](jsc:programs)). Para comparar um desenho com a sua rede, ou mandar para ela, o computador precisa estar nessa rede. Para desenhar, não precisa de nada.

A {{table}} mostra os tipos de diagrama.

Table: Para que serve cada diagrama

| Diagrama | O que você desenha | Onde está explicado |
| --- | --- | --- |
| Produção | O que você quer que seja feito, com que rapidez, e as máquinas que isso pede | [](jsc:production_plans) |
| Automação | Quando algo acontece, o que a rede faz | [](jsc:automation_diagrams) |
| Rede | Máquinas e cabos, ou os racks de uma sala de servidores | [](jsc:network_diagrams) |
| Banco de dados | Tabelas e como elas se ligam | [](jsc:database_and_class_diagrams) |
| Classes | As classes de um programa em Sigma# | [](jsc:database_and_class_diagrams) |

O que já existe lê alguma coisa que já está pronta e desenha para você: a sua rede, a sala de servidores dela, um banco de dados ou o projeto de um programa.

## A janela

O desenho fica no meio, e o painel à direita fala do que você escolheu. Sem nada escolhido, o painel fala do desenho inteiro.

A {{table}} mostra como se mexer nele.

Table: Trabalhando num desenho

| Para | Faça isto |
| --- | --- |
| Escolher uma forma | Clique nela. |
| Mover | Arraste. |
| Ligar duas formas | Aperte Ligar, depois a primeira forma, depois a segunda. |
| Correr pela tela | Arraste onde não há nada desenhado. |
| Ver maior ou menor | Segure [[Ctrl]] e gire a roda do mouse. |
| Tirar uma forma | Escolha e aperte [[Delete]]. |
| Voltar atrás | Aperte Desfazer, ou [[Ctrl]] e [[Z]]. |
| Deixar arrumado | Diagrama, depois Arrumar. |

Um plano se arruma sozinho: um passo novo já entra no lugar dele. Isso para quando você arrasta alguma coisa, porque daí em diante ele fica do jeito que você deixou, e volta quando você usa Arrumar.

Cada desenho abre numa aba. Um asterisco antes do nome quer dizer que há mudanças ainda não salvas. Um desenho que você deixa aberto continua lá quando você, ou outra pessoa, senta de novo no computador.

## Guardar e compartilhar

Um desenho é salvo como um arquivo .vpx. Arquivo, depois Exportar, entrega o desenho de outros jeitos, que a {{table}} mostra.

Table: O que o Exportar faz

| Escolha | O que você recebe |
| --- | --- |
| Uma imagem | Um PNG do desenho inteiro, na pasta de capturas de tela do seu jogo. |
| Um código para compartilhar | O desenho inteiro em letras e números, já copiado. Outro jogador cola em De um código, na primeira página. |
| Uma lista, no papel | No que o desenho dá, na impressora ([](jsc:printers)). |
| Um desenho | De um plano e de uma sala de servidores, as máquinas lado a lado para o AutodeckCAD e o Projetor de Estruturas ([](jsc:autodeckcad)). |
| Uma tabela | De um plano, os números dele no banco de dados chamado plans. |

## Se algo der errado

> [!PROBLEM] Ele diz que este computador não está em nenhuma rede.
> Ponha o computador na rede ([](jsc:first_network)) e confira se o Mainframe está ligado.

> [!PROBLEM] Ele diz que estas palavras não são o código de um desenho.
> O código veio cortado. Ele começa com VPX1- e não tem espaços. Peça de novo, inteiro.

> [!SEE] jsc:production_plans, jsc:automation_diagrams, jsc:network_diagrams, jsc:database_and_class_diagrams
