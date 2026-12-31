---
section: help_at_the_prompt
order: 279
icon: jsc:guide_to_operations
---
# Onde procurar

Esqueceu o nome de um comando, ou a opção que queria? Pergunte ao próprio computador, no prompt, sem sair do terminal e sem o livro na mão. Cinco ferramentas dizem o que um comando faz, e mais uma lista todos os comandos que o computador tem. Todas já vêm com o sistema.

Cada ferramenta existe em alguns sistemas e não em outros. A {{table}} mostra onde:

Table: Onde cada ferramenta existe

| Ferramenta | Onde existe | O que ela dá |
| --- | --- | --- |
| `help` | Todos os sistemas, menos FreeBSD, OpenBSD e NetBSD | Uma lista de comandos, ou a página de um; em tela cheia no MC-DOS e no MC-NET. |
| `man` | Todos os sistemas Unix | A página de manual de um comando, e mais coisa em alguns sistemas. |
| `whatis` | Todos os sistemas Unix | Uma linha que diz para que serve um comando. |
| `apropos` | Todos os sistemas Unix | Os comandos que têm a palavra que você deu no nome ou no resumo. |
| `info` | Linux | Os manuais como telas ligadas umas às outras, que você lê com o teclado. |
| `listcmd` | Todos os sistemas, quando o servidor deixa | Todos os comandos e programas deste computador. |

Os sistemas Unix são o Linux, o FreeBSD, o OpenBSD, o NetBSD, o UNIX System V, o Solarix, o PK-UX e o Quince OS X em diante. Um OpenBSD instalado sem o conjunto man não tem man, whatis nem apropos.

Se você não sabe qual usar, comece pelo que você quer:

Table: Por qual ferramenta começar

| Você quer | Comece com |
| --- | --- |
| Saber como se usa um comando de que você sabe o nome | help <comando>; man <comando> onde não existe help |
| Saber em uma linha para que serve um comando | `whatis <comando>` |
| Achar um comando pelo que ele faz | `apropos <palavra>` |
| Ler os manuais e os comandos em telas ligadas | `info` |
| Ver todos os comandos e programas deste computador | `listcmd` |

Existe ainda um atalho: quase todo comando seguido de --help mostra a própria página, como em ls --help. No MC-DOS e no Frames, o /? faz o mesmo.

> [!DEFINE] comando
> Uma palavra que você digita no prompt e que faz o sistema realizar uma tarefa, como ls, help ou man.

> [!DEFINE] página de manual
> A página curta que explica um comando: o nome, como se escreve, o que ele faz e as opções.

## Quando o shell não conhece a palavra

A {{table}} mostra o que cada sistema diz de uma palavra que não conhece.

Table: A resposta a uma palavra desconhecida

| Sistema | O que ele diz |
| --- | --- |
| Linux | `bash: lst: comando não encontrado`, e `digite 'help' para listar os comandos` |
| Os sistemas da Quince | `zsh: command not found: lst` |
| Solarix e PK-UX | `comando não encontrado: lst` |
| UNIX System V | `lst: não encontrado` |
| FreeBSD | `lst: não encontrado. Tente: apropos <palavra>, ou man intro` |
| OpenBSD | `ksh: lst: não encontrado` |

## Se algo der errado

> [!PROBLEM] O shell não encontra o info.
> O info só existe no Linux. Nos outros sistemas Unix, use man <comando>; no MC-DOS, no MC-NET e no Frames, use help <comando>.

> [!PROBLEM] O shell não encontra o help.
> Você está num FreeBSD, OpenBSD ou NetBSD. Use o apropos com uma palavra para achar um comando, e o man para ler sobre ele.

> [!PROBLEM] O shell não encontra o listcmd.
> O servidor está com ele desligado. A página do listcmd ([](jsc:listcmd)) explica como ligar.

> [!SEE] jsc:help_on_a_computer, jsc:shell
