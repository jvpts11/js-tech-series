---
section: help_at_the_prompt
order: 281
icon: jsc:guide_to_operations
---
# O comando man

O man mostra a página de manual de um comando: o que ele faz, como se digita e as opções. Ele existe em todos os sistemas Unix e já vem com eles. No MC-DOS, no MC-NET e no Frames, use o help ([](jsc:help_command)).

Quando os manuais da série têm uma página para o comando, como as deste livro, o man abre essa página no paginador, que mostra uma tela de cada vez. Quando não têm, ele escreve no terminal a página do próprio comando, com o nome em maiúsculas, como LS(1).

Em todo Unix que não é Linux, do UNIX System V e dos BSDs ao Solarix, ao PK-UX e ao Quince OS X, o man também lê as outras entradas dos manuais, pelo nome. Uma entrada chamada pela última parte do nome, como graphics-cards, abre no paginador como uma página da seção 7. A das placas de vídeo é uma delas ([](jsc:graphics_cards)). No Linux, quem lê essas entradas é o info ([](jsc:info_keys)).

## Usando o man

1. Digite man e o nome de um comando, como man ls.
2. Leia a página, e aperte q para voltar ao prompt.
3. Num Unix que não é Linux, digite man graphics-cards para ler a entrada das placas de vídeo.

A {{table}} mostra as teclas para andar por uma página.

Table: As teclas do paginador

| Tecla | O que faz |
| --- | --- |
| `Espaço` | Desce uma página. |
| `b` | Sobe uma página. |
| `j ou Baixo` | Desce uma linha. |
| `k ou Cima` | Sobe uma linha. |
| `Page Down, Page Up` | Descem e sobem uma página. |
| `g ou Home` | Vai para o começo da página. |
| `G ou End` | Vai para o fim da página. |
| `/` | Começa uma busca pelo texto que você digitar. Aperte Enter para procurar. |
| `n` | Vai para o próximo lugar em que o texto aparece. |
| `q ou Esc` | Devolve o terminal. |

A linha do rodapé mostra o nome da página com (7), a linha em que você está, e "(tecle q para sair)".

Quando você digita uma palavra depois do man, ele procura na ordem da {{table}}, e para no primeiro que achar.

Table: A ordem que o man segue

| Passo | O que o man mostra |
| --- | --- |
| Um comando deste sistema, com página nos manuais | Essa página, no paginador. |
| Um comando deste sistema, sem página nos manuais | A página do próprio comando, escrita no terminal com o nome em maiúsculas, como LS(1). |
| Um tópico, como intro | A página do tópico, escrita no terminal como INTRO(1). |
| Uma entrada dos manuais, no UNIX System V e nos BSDs | A entrada, no paginador. |
| Nada disso | "Não há entrada no manual para" e a palavra que você digitou. |

O FreeBSD, o OpenBSD, o NetBSD, o Solarix e o PK-UX têm o tópico intro, que é a introdução aos comandos. O OpenBSD tem também o afterboot, com o que fazer numa máquina nova.

```command
id: jsc:command/linux/man
```

> [!DEFINE] seção
> O número entre parênteses depois do nome de uma página: (1) para um comando, e (7) para uma entrada dos manuais.

> [!DEFINE] paginador
> Uma tela que mostra um texto comprido um pedaço de cada vez, com teclas para andar por ele.

## Se algo der errado

> [!PROBLEM] A resposta é "Não há entrada no manual para graphics-cards", no Linux.
> No Linux, o man só lê comandos. Leia a entrada com o info ([](jsc:info_keys)).

> [!PROBLEM] A resposta é "Não há entrada no manual para graphics".
> Digite o nome inteiro, graphics-cards. Um pedaço do nome não acha nada.

> [!PROBLEM] A resposta é "Qual página do manual você quer?".
> Você digitou man sem nenhum nome. Digite man e o nome de um comando, como man ls.

> [!PROBLEM] A dica embaixo dela sugere "man intro", e isso dá "Não há entrada no manual para intro".
> O Linux, o UNIX System V e os sistemas da Quince não têm esse tópico. Neles, use o help ou o apropos.

> [!PROBLEM] No OpenBSD, o shell não encontra o man.
> O conjunto man ficou de fora quando o sistema foi instalado ([](jsc:openbsd_installer)).

> [!SEE] jsc:whatis_and_apropos, jsc:info_keys, jsc:graphics_cards
