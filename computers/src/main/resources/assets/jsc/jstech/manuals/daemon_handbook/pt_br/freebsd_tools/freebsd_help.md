---
section: freebsd_tools
order: 341
---
# Como se achar num sistema sem help

O FreeBSD não tem o comando help. Se você digitar, ele responde com uma linha que aponta dois outros caminhos. É com eles, e com a tecla Tab, que você acha qualquer comando.

> [!DEFINE] Candidato
> Um nome com que o Tab poderia terminar a palavra.

Digite help no prompt e aperte [[Enter]]. O FreeBSD responde assim:

```session
{"lines": [{"text": "help: not found. Try: apropos <word>, or man intro"}], "look": "jsc:guide/terminal/sh", "title": "FreeBSD"}
```

## apropos, man e whatis

Table: Os ajudantes do FreeBSD

| Comando | O que faz |
| --- | --- |
| `apropos <palavra>` | Procura a palavra no nome e no resumo de cada comando daqui, e em cada assunto. |
| `man <comando>` | Abre a página de manual de um comando. Uma página do manual, como graphics-cards, abre do mesmo jeito. |
| `man intro` | Abre o único assunto que o FreeBSD tem: a introdução aos comandos. |
| `whatis <comando>` | Mostra só a primeira linha da página de manual. |

1. Digite apropos e uma palavra sobre o que você quer fazer, como apropos network.
2. Leia as linhas. Cada uma tem o nome de um comando e o que ele faz.
3. Digite man e o nome do comando para ler a página dele.

A introdução é curta, então comece por ela. Ela explica que um comando é um programinha que faz uma coisa só, e que quem roda ele é o shell, quando você digita no prompt.

## Tab

O [[Tab]] termina a palavra que você está digitando: um comando no começo da linha, uma pasta depois de cd, um arquivo depois de cat, um pacote depois de pkg install, um serviço depois de service. Se só um nome serve, ele é escrito inteiro. Se vários servem, o primeiro Tab escreve as letras que eles têm em comum, e os seguintes passam por um candidato de cada vez, com [[Shift]] para voltar. O [[Esc]] devolve o que você tinha digitado.

Os candidatos aparecem embaixo da linha, em colunas, com o escolhido marcado. São no máximo quatro linhas, e a última diz quantos ainda faltam. Numa linha vazia aparecem todos os comandos do computador, e é isso que a saudação quer dizer com Tab, duas vezes. O resto está em [O shell](jsc:shell_prompt).

Table: Mensagens dos ajudantes

| Mensagem | O que significa |
| --- | --- |
| `help: não encontrado. Tente: apropos <palavra>, ou man intro` | O FreeBSD não tem o comando help. Use um dos dois que ele sugere. |
| `<texto>: nada apropriado.` | Nenhum comando ou assunto tem a palavra que você procurou. |
| `Não há entrada no manual para <palavra>` | Não existe página de manual com esse nome. Confira como você escreveu. |

## Se algo der errado

> [!PROBLEM] O computador diz help: não encontrado.
> Digite apropos e uma palavra sobre o que você quer fazer, ou digite man intro.

> [!PROBLEM] O apropos diz nada apropriado.
> Tente uma palavra mais curta, ou outra.

> [!PROBLEM] O man diz Não há entrada no manual para graphics.
> Digite o nome inteiro, como em man graphics-cards.

> [!SEE] jsc:help_on_a_computer, jsc:finding_help_overview, jsc:man_pages, jsc:whatis_and_apropos, jsc:pipes_and_variables
