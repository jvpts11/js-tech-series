---
section: help_at_the_prompt
order: 282
icon: jsc:guide_to_operations
---
# whatis e apropos

O whatis dá uma linha só, que diz para que serve um comando. É a resposta mais rápida, e já mostra se vale a pena ler a página inteira.

O apropos é para quando você sabe o que quer fazer, mas não o nome do comando. Ele procura no nome e no resumo de cada comando deste computador, e mostra os que combinam. No FreeBSD, no OpenBSD e no NetBSD, que não têm o help, é com ele que se acha um comando.

Os dois já vêm com todo sistema Unix. A busca é feita em inglês, mesmo que o resumo apareça em português na tela, então use palavras em inglês, como network ou disk.

## Usando os dois

1. Digite whatis e o nome de um comando, como whatis ls.
2. Digite apropos e uma palavra, como apropos network, para achar comandos pelo que eles fazem.
3. Digite man e o nome do comando que você quer ler por inteiro ([](jsc:man_pages)).

A {{table}} mostra como ler uma linha da resposta.

Table: O que o whatis mostra

| Parte da linha | O que ela diz |
| --- | --- |
| O nome, como ls | De qual comando é a linha. |
| `(1)` | A seção. A página de todo comando fica na seção 1. |
| Um hífen e o resumo | Para que serve o comando, em poucas palavras. |

Tudo o que você digita depois do apropos é a busca: apropos network card procura a frase inteira, network card, e não duas palavras. E ele só procura nos comandos deste computador, então o de um programa que você não instalou não aparece.

```command
id: jsc:command/linux/whatis
```

```command
id: jsc:command/linux/apropos
```

> [!DEFINE] resumo
> A descrição curta que um comando dá de si mesmo em uma linha, e que o whatis e o apropos leem.

## Se algo der errado

> [!PROBLEM] A resposta termina em "nada apropriado.", depois da palavra que você digitou.
> Nenhum nome ou resumo tem essa palavra. Tente uma mais curta, ou outra para a mesma coisa, como disk ou files.

> [!PROBLEM] A resposta é "whatis o quê?".
> Você digitou whatis sem nenhum nome. Digite whatis e o nome de um comando, como whatis ls.

> [!PROBLEM] A resposta é "apropos o quê?".
> Você digitou apropos sem nenhuma palavra. Digite apropos e a palavra que quer procurar, como apropos network.

> [!PROBLEM] O apropos não acha nada com uma palavra em português.
> Ele só lê os resumos em inglês. Digite a palavra em inglês.

> [!SEE] jsc:man_pages, jsc:help_command
