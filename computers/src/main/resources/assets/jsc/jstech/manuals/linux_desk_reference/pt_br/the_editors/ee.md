---
section: the_editors
order: 278
---
# ee

O ee, o "editor fácil", foi feito para quem nunca usou um editor de prompt: ele escreve as teclas dele na própria tela, então você não precisa decorar nenhuma. Ele vem com o FreeBSD e com nenhum outro sistema, e não é preciso instalar nada. Também não tem modos: cada tecla escreve uma letra, menos as combinações com Ctrl e a tecla Esc.

1. Digite ee e o nome de um arquivo, como em ee notes.txt.
2. Escreva o seu texto. As setas, Home, End, Page Up e Page Down movem o cursor.
3. Aperte [[Esc]] para abrir o menu, e depois [[Enter]] duas vezes: você sai do editor, e as alterações ficam salvas.

Enquanto a janela de informações está ligada, cinco linhas de atalhos ficam na tela, cada um com a tecla e o nome do que ela faz. O ^ antes de uma letra quer dizer Ctrl: ^k é Ctrl com K.

> [!DEFINE] Janela de informações
> As cinco linhas de atalhos na tela, que você pode esconder nas configurações.

A {{table}} mostra todos os atalhos, pelo nome que aparece na tela.

Table: As linhas de atalhos

| Tecla | Nome na tela | O que faz |
| --- | --- | --- |
| `^[` | (escape) menu | Abre o menu principal. |
| `^y` | prompt de busca | Pede o texto que você quer procurar. |
| `^k` | apagar linha | Apaga a linha em que o cursor está, e guarda ela para o restaurar linha. |
| `^p` | lin. ant. | Sobe uma linha. |
| `^g` | pág. ant. | Sobe uma tela. |
| `^o` | código ascii | Pede um número de 0 a 255 e digita esse caractere. |
| `^x` | buscar | Procura de novo o último texto que você procurou. |
| `^l` | restaurar linha | Coloca a última linha apagada de volta, embaixo da linha do cursor. |
| `^n` | próx. lin. | Desce uma linha. |
| `^v` | próx. pág. | Desce uma tela. |
| `^u` | fim do arquivo | Vai para a última linha do arquivo. |
| `^a` | início da linha | Vai para o começo da linha. |
| `^w` | apagar palavra | Apaga a palavra depois do cursor, e guarda ela para o restaurar palavra. |
| `^b` | 1 char. atrás | Volta um caractere. |
| `^z` | próxima palavra | Vai para o começo da próxima palavra. |
| `^t` | início do texto | Vai para o começo do texto. |
| `^e` | fim da linha | Vai para o fim da linha. |
| `^r` | restaurar palavra | Coloca de volta a última palavra que o apagar palavra tirou. |
| `^f` | char. à frente | Avança um caractere. |
| `^c` | comando | Pede um comando: write, quit ou exit. |
| `^d` | apagar caractere | Apaga o caractere em que o cursor está, e guarda ele para o restaurar caractere. |
| `^j` | restaurar caractere | Coloca de volta o último caractere que o apagar caractere tirou. |

A quinta linha termina com a dica ESC-Enter: sair. Nomes como lin. ant. e próx. lin. são abreviados porque a tela é estreita.

## O menu principal

Aperte [[Esc]] para abrir o menu, com o título menu principal do ee. Ande com as setas para cima e para baixo e escolha com [[Enter]], ou aperte a letra do item. O [[Esc]] fecha o menu.

Table: O menu principal

| Item | O que faz |
| --- | --- |
| sair do editor | Pergunta o que fazer com as alterações: salvar alterações, que já vem escolhido, ou não salvar. |
| ajuda | Mostra a página referência de comandos do ee; aperte qualquer tecla para fechar. |
| operações de arquivo | ler um arquivo pede um arquivo e coloca o texto dele onde o cursor está; salvar arquivo grava o que está aberto. |
| redesenhar tela | Desenha a tela de novo. |
| configurações | janela de informações: ligada e janela de informações: desligada mostram ou escondem as cinco linhas. |
| buscar | Pede o texto que você quer procurar. |

## Saindo rápido

1. Aperte [[Esc]] para abrir o menu principal.
2. Aperte [[Enter]] para escolher sair do editor.
3. Aperte [[Enter]] de novo para escolher salvar alterações, que já vem escolhido.

Para sair sem gravar o arquivo, escolha não salvar. O ee não pergunta outra vez antes de sair.

## Abrindo, salvando e a linha de posição

Quando você abre um arquivo novo, a linha de baixo diz "hello.txt" [Novo arquivo]. Se o arquivo já existe, ela diz o nome, as linhas e os caracteres, como em "hello.txt" 3 linhas, 42 caracteres. Ao salvar, aparece a mesma coisa.

Embaixo dos atalhos, uma linha mostra onde o cursor está: a linha, a coluna e a quantas linhas do topo da tela.

## A linha de comando

Dá para fazer o mesmo sem o menu. Aperte ^c, e a linha de baixo mostra "Comando" e espera uma palavra. Digite ela e aperte [[Enter]].

Table: As palavras de comando

| Palavra | O que faz |
| --- | --- |
| `write` | Salva o arquivo. |
| `quit` | Sai do editor na hora, sem salvar. |
| `exit` | Salva o arquivo e sai do editor. |

## Procurando, e as perguntas do ee

Aperte ^y, ou escolha buscar no menu principal, e digite o texto. Aperte [[Enter]], e o cursor vai até ele. O ^x procura de novo o último texto que você digitou.

Qualquer pergunta na linha de baixo espera por você. Aperte [[Enter]] para responder, [[Esc]] para desistir e Backspace para corrigir.

```command
id: jsc:command/freebsd/ee
```

## Se algo der errado

> [!PROBLEM] A linha de baixo diz Comando desconhecido, seguido do que você digitou.
> A linha de comando só conhece write, quit e exit. Digite uma dessas palavras.

> [!PROBLEM] A linha de baixo diz Não encontrado, seguido do seu texto.
> O texto não está no arquivo, ou está escrito de outro jeito. Confira e procure de novo.

> [!PROBLEM] Você aperta ^x, e nada acontece.
> Você ainda não procurou nada. Procure com ^y primeiro, e depois o ^x repete.

> [!PROBLEM] Você escolhe ler um arquivo, e a linha de baixo diz "nome": Arquivo ou diretório inexistente.
> O arquivo não existe, ou o nome está errado. Digite de novo, exatamente como o arquivo se chama.

> [!PROBLEM] Você sai com não salvar, ou com quit, e as suas alterações somem.
> Nesses dois casos o ee não pergunta nada. Antes de sair, escolha salvar alterações no menu principal, ou digite write na linha de comando (^c).

> [!PROBLEM] As linhas de atalhos sumiram.
> A janela de informações está desligada. Abra o menu principal, escolha configurações e depois janela de informações: ligada.

> [!SEE] jsc:vi, jsc:vim, jsc:the_systems
