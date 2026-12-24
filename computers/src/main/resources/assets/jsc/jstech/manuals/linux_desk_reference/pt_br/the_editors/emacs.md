---
section: the_editors
order: 276
---
# Emacs

O Emacs é um editor de texto para o prompt em que você digita como em qualquer outro: cada tecla escreve uma letra, e não há modos para aprender. Ele também é o melhor para escrever um programa, porque compila o texto e mostra os erros embaixo dele, sem sair do arquivo. Depois de instalado ([](jsc:editors_overview)), ele roda no MC-DOS, no Frames e em todos os sistemas Unix.

Um comando é uma tecla apertada junto com Ctrl ou Alt, às vezes seguida de outra. As teclas com Ctrl se escrevem C-, e as com Alt, M-. Então C-x C-s quer dizer [[Ctrl]]+[[X]] e depois [[Ctrl]]+[[S]].

> [!DEFINE] Combinação de teclas
> Uma tecla apertada junto com Ctrl ou Alt, às vezes seguida de outra, como C-x C-s.

> [!DEFINE] Buffer
> O texto que o editor guarda na memória até você salvar.

Letras, números e sinais entram no arquivo. O [[Enter]] começa uma linha nova com o mesmo recuo da de cima, e o [[Tab]] digita quatro espaços. As setas, Home e End movem o cursor, e PageUp e PageDown andam dez linhas.

A linha de baixo mostra o nome do arquivo. Se não há nada para salvar, ela mostra -UUU:----F1 e o nome. Se há, os dois traços depois de -UUU: viram dois asteriscos. E enquanto um comando espera a próxima tecla, ela mostra as que você já apertou, como C-x-.

## Salvando e saindo

1. Aperte [[Ctrl]]+[[X]] e depois [[Ctrl]]+[[S]] para salvar o texto. A linha de baixo diz "hello.txt" gravado.
2. Aperte [[Ctrl]]+[[X]] e depois [[Ctrl]]+[[C]] para sair do editor.
3. Se a linha de baixo fizer uma pergunta, responda com y ou n.

A {{table}} mostra as combinações e os comandos.

Table: As combinações e os comandos

| Teclas | O que faz | Mensagem na linha de baixo |
| --- | --- | --- |
| `C-x C-s` | Salva o arquivo. | "hello.txt" gravado |
| `C-x C-c` | Sai do editor. Se há alterações que você não salvou, pergunta antes. | Existem buffers modificados; sair mesmo assim? (y ou n) |
| `C-x u` | Desfaz a última alteração. | Desfazer, ou Não há mais informações de desfazer, quando chega ao começo |
| `C-g` | Cancela o que você está fazendo. | Sair |
| `C-b` | Move um caractere para a esquerda. | nenhuma |
| `C-f` | Move um caractere para a direita. | nenhuma |
| `C-p` | Move uma linha para cima. | nenhuma |
| `C-n` | Move uma linha para baixo. | nenhuma |
| `C-a` | Vai para o começo da linha. | nenhuma |
| `C-e` | Vai para o fim da linha. | nenhuma |
| `C-d` | Apaga o caractere depois do cursor. | nenhuma |
| `C-k` | Recorta do cursor até o fim da linha; se já está no fim, recorta a quebra de linha. | nenhuma |
| `C-y` | Cola de volta o que o C-k recortou por último. | nenhuma |
| `M-<` | Vai para o começo do arquivo. | nenhuma |
| `M->` | Vai para o fim do arquivo. | nenhuma |
| `M-x compile` | Compila o arquivo, como está explicado abaixo. | Compilação concluída |

Outras combinações que você talvez conheça do Emacs de verdade não existem aqui, como C-s para procurar. Ele avisa: C-s não está definido, e joga fora as teclas que você apertou.

## Saindo sem ter salvado

Se há alterações que você não salvou, o C-x C-c pergunta: Existem buffers modificados; sair mesmo assim? (y ou n). Aperte y para sair sem salvar. Aperte n para continuar no arquivo, e aí salve com C-x C-s.

A pergunta fica ali até você responder, e nenhuma outra tecla faz nada. O Ctrl+G ou o Esc tira ela da tela, e a linha de baixo diz Sair.

> [!DEFINE] Recortar
> Tirar um texto e guardar ele, para poder colar de volta.

> [!DEFINE] Colar
> Colocar de volta o último texto que você recortou.

## Compilando com M-x compile

O M-x compile compila o texto como ele está no buffer, do jeito que o compilador da linguagem leria o arquivo. O resultado abre numa segunda área, embaixo do texto, então dá para ler os erros com o texto ainda na tela. Mas é só uma conferência: ele não salva o arquivo, nem gera programa nenhum. Quando não achar mais erros, salve, saia e compile no prompt ([](jsc:sigma_at_the_prompt)).

Quem diz a linguagem é o final do nome do arquivo: .sg é Sigma, e .sgs é Sigma#.

1. Aperte [[Alt]]+[[X]].
2. Digite compile e aperte [[Enter]].
3. Leia a segunda área, embaixo do texto. A {{table}} explica as linhas dela.

Table: A segunda área

| Linha | O que significa |
| --- | --- |
| A linguagem, e depois o nome do arquivo | Qual linguagem compilou qual arquivo. |
| <arquivo> -> <N> linhas de assembly | Deu certo, e N é quantas linhas de assembly saíram. |
| Compilação concluída | A compilação acabou. |
| Cada reclamação, uma por linha | Um erro que o compilador achou. |
| A compilação terminou anormalmente com <N> erro(s) | Não deu certo, e N é quantos erros há. |
| nenhum compilador conhece <arquivo> | Nenhuma linguagem usa esse final de nome. |

```command
id: jsc:command/linux/emacs
```

## Se algo der errado

> [!PROBLEM] A segunda área diz nenhum compilador conhece, seguido do nome do arquivo.
> O final do nome não é o de nenhuma linguagem. Saia, abra o arquivo com um nome que termine como a linguagem pede, como hello.sgs, e compile de novo.

> [!PROBLEM] Você aperta C-x C-c, depois uma tecla que não é y nem n, e nada acontece.
> A pergunta ainda está esperando. Aperte y para sair sem salvar, ou n para ficar.

> [!PROBLEM] A linha de baixo faz a pergunta, e você quer continuar trabalhando.
> Aperte n para voltar ao texto, e salve com C-x C-s.

> [!PROBLEM] A linha de baixo diz que C-s não está definido.
> Este editor não tem comando nessa combinação. Use as que estão na tabela das combinações.

> [!PROBLEM] O que você digita aparece na linha de baixo, e não no texto.
> Um comando está esperando a próxima tecla. Aperte Ctrl+G para cancelar, e continue digitando.

> [!SEE] jsc:vim, jsc:vi, jsc:ee
