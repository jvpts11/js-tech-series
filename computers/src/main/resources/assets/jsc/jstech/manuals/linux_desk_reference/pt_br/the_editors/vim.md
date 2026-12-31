---
section: the_editors
order: 275
---
# Vim

O Vim é um editor de texto para o prompt, em que você trabalha sem tirar as mãos das letras. Depois de instalado ([](jsc:editors_overview)), ele roda no MC-DOS, no Frames e em todos os sistemas Unix, então vale a pena aprender as teclas dele uma vez.

O Vim funciona em modos, e o modo decide o que uma tecla faz: num deles, a letra entra no arquivo; em outro, a mesma letra é um comando que move o cursor ou apaga texto. Quase todo susto de quem começa no Vim é uma letra apertada no modo errado, e o [[Esc]] sempre traz você de volta.

1. Digite vim hello.txt e aperte [[Enter]] para abrir o arquivo.
2. Aperte i. A linha de baixo mostra -- INSERÇÃO --, e a partir daí o que você digita entra no arquivo.
3. Aperte [[Esc]] para parar de escrever.
4. Digite :w e aperte [[Enter]] para salvar. A linha de baixo diz "hello.txt" gravado.
5. Digite :q e aperte [[Enter]] para sair.

O Vim daqui é uma cópia moderna do editor, e não é o Vim inteiro. Ele tem o que você precisa para escrever e mudar um programa: andar, digitar, apagar, copiar uma linha, desfazer e alguns comandos de dois-pontos. Não tem busca nem divide a janela.

A linha de baixo mostra o nome do arquivo entre aspas, com [+] depois dele quando há alterações que você não salvou. No modo de inserção, ela mostra também -- INSERÇÃO --.

> [!DEFINE] Modo
> O estado que decide o que uma tecla faz: normal, inserção ou comando.

## Os três modos

Você começa no modo normal. Do modo de inserção ou do de comando, o [[Esc]] leva você de volta para ele. A {{table}} mostra o que as teclas fazem em cada um.

Table: Os modos

| Modo | O que as teclas fazem |
| --- | --- |
| Normal | Uma letra é um comando: move o cursor, apaga, copia ou entra no modo de inserção. |
| Inserção | Letras, números e sinais entram no arquivo. |
| Comando | O que você digita depois dos dois-pontos roda quando você aperta [[Enter]]. |

## As teclas do modo normal

Neste modo você anda pelo texto e muda o que já está lá. A {{table}} mostra todas as teclas; para começar, bastam as quatro primeiras linhas e o dd.

Table: As teclas do modo normal

| Tecla | O que faz |
| --- | --- |
| `i` | Entra no modo de inserção antes do cursor. |
| `a` | Entra no modo de inserção depois do cursor. |
| `A` | Entra no modo de inserção no fim da linha. |
| `I` | Entra no modo de inserção no começo da linha. |
| `o` | Abre uma linha nova embaixo e entra no modo de inserção nela. |
| `O` | Abre uma linha nova em cima e entra no modo de inserção nela. |
| `h j k l` | Movem para a esquerda, para baixo, para cima e para a direita. |
| `w` | Vai para o começo da próxima palavra, na linha seguinte se esta já acabou. |
| `b` | Vai para o começo da palavra anterior. |
| `e` | Vai para o fim da palavra em que o cursor está, ou da próxima na linha. |
| `0` | Vai para o começo da linha. |
| `^` | Vai para o primeiro caractere que não é espaço. |
| `$` | Vai para o fim da linha. |
| `G` | Vai para a última linha do arquivo. |
| `gg` | Vai para a primeira linha do arquivo. |
| `x` | Apaga o caractere em que o cursor está, a não ser no fim da linha. |
| `D` | Apaga do cursor até o fim da linha. |
| `dd` | Apaga a linha inteira e guarda ela no registrador. |
| `dw` | Apaga até a próxima palavra. Se ela está em outra linha, apaga até o fim desta. |
| `yy` | Copia a linha inteira para o registrador. |
| `p` | Coloca o que está no registrador na linha de baixo. |
| `P` | Coloca o que está no registrador na linha de cima. |
| `u` | Desfaz a última alteração. |
| `Ctrl+R` | Refaz o que você acabou de desfazer, no modo normal. |
| `:` | Começa um comando de dois-pontos. A linha de baixo mostra os dois-pontos e o que você digita. |
| `Setas, Home, End` | Movem o cursor. |
| `PageUp, PageDown` | Movem o cursor dez linhas para cima ou para baixo. |
| `Enter` | Desce uma linha. |
| `Backspace` | Volta uma coluna para a esquerda. |
| `Esc` | Continua no modo normal, e cancela um dd, dw, yy ou gg que ficou pela metade. |

As teclas d, y e g esperam uma segunda. Só dd, dw, yy e gg fazem alguma coisa; com qualquer outra, nada acontece e a espera acaba.

> [!DEFINE] Registrador
> O lugar em que o dd e o yy guardam a linha, para o p e o P colocarem ela em outro ponto.

## As teclas do modo de inserção

Neste modo o teclado escreve, como em qualquer editor. As setas, Home, End, PageUp e PageDown movem o cursor aqui também.

Table: As teclas do modo de inserção

| Tecla | O que faz |
| --- | --- |
| Letras, números e sinais | Entram no arquivo. |
| `Enter` | Começa uma linha nova com o mesmo recuo da de cima. Depois de uma chave {, com mais quatro espaços. |
| `Tab` | Digita quatro espaços. |
| `Backspace` | Apaga o caractere antes do cursor. |
| `Delete` | Apaga o caractere em que o cursor está. |
| `Esc` | Volta para o modo normal. Um só u desfaz tudo o que você digitou nessa vez. |

## Os comandos de dois-pontos

No modo normal, digite dois-pontos, o comando e aperte [[Enter]]. Antes disso, nada acontece. A {{table}} mostra os comandos que existem.

Table: Os comandos de dois-pontos

| Comando | O que faz |
| --- | --- |
| `:w` | Grava o arquivo no disco. |
| `:q` | Sai. Ele se recusa enquanto há alterações que você não salvou. |
| `:q!` | Sai sem salvar, mesmo com alterações. |
| `:wq` | Grava o arquivo e sai. |
| `:x` | Grava o arquivo e sai. |
| `:wq!` | Grava o arquivo e sai. |
| `:x!` | Grava o arquivo e sai. |
| `:<número>` | Vai para essa linha. 0 vai para a linha 1, e um número maior que o arquivo, para a última. |
| `: Enter` | Sem nada depois dos dois-pontos, não faz nada. |

## As mensagens da linha de baixo

A linha de baixo responde ao que você faz. A {{table}} mostra o que ela pode dizer.

Table: As mensagens

| Mensagem | Quando aparece |
| --- | --- |
| "hello.txt" [Novo] | Você abriu um arquivo que ainda não existe. |
| "hello.txt" gravado | Você gravou o arquivo com :w, :wq ou :x. |
| 1 linha copiada | Você copiou uma linha com yy. |
| 1 alteração; antes | Você desfez uma alteração com u. |
| 1 alteração; depois | Você refez uma alteração com Ctrl+R. |
| Já está na alteração mais antiga | Você apertou u, e não há mais nada para desfazer. |
| Já está na alteração mais recente | Você apertou Ctrl+R, e não há mais nada para refazer. |
| E492: não é um comando do editor: seguido do que você digitou | O comando de dois-pontos não é nenhum dos que existem. |
| E37: nenhuma gravação desde a última alteração (adicione ! para forçar) | Você tentou sair com alterações que não salvou. |
| Muito longo para salvar: seguido de dois números | O texto é grande demais para salvar, e o arquivo continua com o que tinha antes. |

```command
id: jsc:command/linux/vim
```

## Se algo der errado

> [!PROBLEM] As letras que você digita fazem coisas estranhas em vez de aparecer.
> Você está no modo normal, em que cada letra é um comando. Aperte u até o texto voltar ao que era, e depois i para digitar.

> [!PROBLEM] A linha de baixo diz E37: nenhuma gravação desde a última alteração (adicione ! para forçar).
> Há alterações que você não salvou. Digite :w para salvar, e depois :q. Ou digite :q! para sair sem salvar.

> [!PROBLEM] A linha de baixo diz E492: não é um comando do editor, seguido do que você digitou.
> Esse comando não está na tabela dos comandos de dois-pontos. Confira se escreveu certo.

> [!PROBLEM] A linha de baixo diz Muito longo para salvar.
> O texto passou de 1.048.576 caracteres, então o arquivo continua com o que tinha antes. Deixe o texto menor, ou divida em mais de um arquivo.

> [!PROBLEM] Você digita 3 e depois dd, e só uma linha some.
> Aqui não dá para dar um número antes do comando. Digite dd uma vez para cada linha.

> [!PROBLEM] Depois de d, y ou g, nada acontece.
> Só dd, dw, yy e gg são comandos. Aperte [[Esc]] para cancelar a espera e digite um deles.

> [!PROBLEM] A linha de baixo diz Já está na alteração mais antiga.
> Não há mais nada para desfazer. Faça a mudança de novo à mão, ou deixe o arquivo como está.

> [!SEE] jsc:emacs, jsc:vi, jsc:ee
