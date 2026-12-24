---
section: getting_help
order: 93
icon: jsc:guide_to_operations
---
# A ajuda no computador

Este manual não está só na sua mão: qualquer computador também lê ele. Na área de trabalho você usa o programa de Ajuda, e no prompt, um comando. Nenhum dos dois precisa ser instalado.

## Na área de trabalho

Toda área de trabalho tem um programa de Ajuda junto com os outros programas, só que cada uma dá um nome diferente para ele. Ele mostra os manuais da série e também as páginas dos comandos daquela máquina. Abre direto no livro do sistema do computador, e os outros livros vêm depois ([](jsc:library)).

A {{table}} mostra o nome da ajuda em cada área de trabalho.

Table: A ajuda em cada área de trabalho

| Área de trabalho | O nome da ajuda |
| --- | --- |
| Frames 95 | Ajuda |
| Frames XP e 7 | Ajuda e Suporte |
| Frames 10, 11 e 12 | Obter Ajuda |
| KDE | Central de Ajuda |
| GNOME e Cinnamon | Ajuda |
| CDE e OpenWindows | Visualizador de Ajuda |
| CTWM | xman |
| ChromoOS | Explorar |
| Quince System e Quince OS 9 | Central de Ajuda |
| Quince OS X e quinceOS | Visualizador de Ajuda |

## No prompt

No prompt há mais de um comando de ajuda, e quais você tem depende do sistema. A {{table}} mostra por onde começar.

Table: Qual comando de ajuda usar

| Neste sistema | Digite | O que aparece |
| --- | --- | --- |
| MC-DOS e MC-NET | `help` | A lista de comandos, na tela inteira |
| Frames e Linux | `help` | A lista de comandos, em texto |
| Linux, UNIX System V e os BSDs | `man ls` | A página de manual do comando ls |
| Linux | `info` | Todos os manuais, como uma árvore de páginas |

Digite help sozinho para ver a lista de comandos, ou help e o nome de um comando para ver como ele é usado. Ele funciona em todos os sistemas, menos nos BSDs ([](jsc:help_command)).

O comando man abre a página de manual de um comando, no Linux e em todo Unix: UNIX System V, os BSDs, Solarix, PK-UX e os sistemas da Quince a partir do Quince OS X. As páginas deste manual também abrem nele, pelo nome em inglês: man graphics-cards mostra a página das placas de vídeo, como uma página da seção 7 ([](jsc:man_pages)). E se você não sabe o nome do comando, apropos seguido de uma palavra procura para você, e whatis diz numa linha só o que um comando faz ([](jsc:whatis_and_apropos)).

No Linux, o comando info mostra os manuais como uma árvore de nós. Sem nenhum nome depois dele, ele abre a lista de todos os manuais. As teclas são estas:

Table: Teclas do info

| Tecla | O que faz |
| --- | --- |
| `n` | Vai para o próximo nó. |
| `p` | Vai para o nó anterior. |
| `u` | Sobe para o nó de cima. |
| `l` | Volta para o nó em que você estava. |
| `Tab` | Escolhe um link. |
| `Enter` | Segue o link escolhido. |
| `m` | Vai para um item do menu, pelo nome. |
| `s` | Procura nos manuais. |
| `h` | Mostra as teclas. |
| `q` | Sai do info. |

## Tab no prompt

Em qualquer prompt, o [[Tab]] termina a palavra que você começou a digitar, então ele também serve para descobrir o que pode vir depois. Numa linha vazia ele vai passando pelos comandos que o computador tem. Depois de um comando, ele oferece o que aquele comando aceita: pastas depois de cd, arquivos, pacotes, serviços, os outros computadores da rede, os itens que a rede guarda.

Quando mais de um nome serve, aperte [[Tab]] de novo para ver o próximo e [[Shift]]+[[Tab]] para voltar ao anterior. O [[Esc]] devolve o que você tinha digitado. No Linux, nos BSDs, no UNIX, nos sistemas da Quince e no MC-NET os nomes aparecem embaixo da linha; no Frames e no MC-DOS aparece um de cada vez ([](jsc:prompt_window), [](jsc:dos_prompt), [](jsc:shell_prompt)). Ele nunca oferece algo que o comando recusaria, e quando nada serve a linha fica como está.

## Se algo der errado

> [!PROBLEM] O man diz "Não há entrada no manual para" e um nome.
> Confira o nome. Para ler sobre placas de vídeo, por exemplo, é man graphics-cards, e não man graphics.

> [!PROBLEM] O help não funciona no FreeBSD, no OpenBSD ou no NetBSD.
> Os BSDs não têm o comando help. Use o man ([](jsc:man_pages)).

> [!PROBLEM] O info não funciona no seu sistema.
> O info só existe no Linux. Use o man ([](jsc:man_pages)).

> [!SEE] jsc:library, jsc:finding_help_overview, jsc:help_command, jsc:info_keys
