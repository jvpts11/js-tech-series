---
section: social_and_media
order: 91
icon: jsc:cd_rom
---
# Knot e KnotHub

O Knot guarda o histórico dos arquivos em que os jogadores de uma rede estão trabalhando, como o git faz fora do jogo. Você salva um conjunto de mudanças com uma frase sobre elas, e a rede inteira consegue ler, ver quem mudou o quê, e voltar atrás. Ele foi feito para programas em Sigma, mas funciona com qualquer arquivo de texto.

São dois programas, os dois da Daylight Foundation e da era Standard. O Knot é a janela no seu computador, e o KnotHub é o serviço que guarda tudo, em um servidor de um rack da rede ([](jsc:server_racks)).

> [!DEFINE] Revisão
> Um estado salvo de um arquivo no Knot. As revisões são numeradas: r1, r2 e assim por diante.

> [!DEFINE] Push
> Enviar o arquivo como ele está agora para o repositório, em uma revisão nova.

> [!DEFINE] Pull
> Trazer para cá a cópia de um arquivo que está na rede.

Um repositório é uma pasta de um computador. Na janela, a aba Alterações mostra todos os arquivos que mudaram nela, cada um com o seu caminho e já marcado para entrar no mesmo commit. O commit vai na hora para o KnotHub da rede. A aba Histórico mostra os commits, com os arquivos que cada um salvou.

O lugar do Knot é o código que ainda está sendo escrito, antes de virar um pacote pronto ([](jsc:programs)). O commit lê os arquivos direto do disco deste computador, e não do que está digitado em alguma janela, então a rede guarda o que a máquina tem de verdade.

## Onde conseguir

O Knot vem em um DVD, e o KnotHub em um pen drive. Um escritório de software da era Standard só tem os programas da Daylight Foundation, então é o melhor lugar para procurar ([](jsc:abandoned_buildings)); o Programador também vende os dois ([](jsc:computer_villagers)). Se o Mirror da sua rede já tem eles, instale `knot` e `knothub`.

1. Instale o KnotHub em um servidor de rack, e deixe o servidor ligado. Ele ocupa 64 megabytes (MB) de disco, e mais conforme guarda revisões.
2. Instale o Knot em cada computador que vai mexer nos arquivos. Ele ocupa 48 MB e, no Frames, pede o XP ou mais novo.
3. Abra o Knot. Se ele achou o KnotHub, a janela mostra KnotHub em, e o nome do servidor.
4. Aperte Fazer um repositório de uma pasta para começar um, ou Clonar um repositório para trazer um que já está no KnotHub.
5. Mude um arquivo, marque ele em Alterações, escreva um Resumo e aperte o botão do commit.

O botão Pull grava na pasta os arquivos mais novos do repositório. O Livro do Sigma explica a janela inteira, e o que o KnotHub guarda ([](jsc:knot), [](jsc:knothub_service)).

## O que ele guarda

Cada arquivo guarda no máximo 64 revisões, e as mais antigas saem primeiro. Um KnotHub guarda no máximo 256 arquivos, e cabem até 64 deles em um commit. Cada revisão fica guardada inteira, e não só a diferença para a anterior, então o servidor do repositório precisa de disco para todas elas.

Se a sua rede não tem um KnotHub, ela usa o de uma rede federada com ela. Quem decide é a porta da rede do KnotHub, do mesmo jeito que faz com os itens: para ler o repositório, a porta precisa deixar a sua rede ver; para mandar arquivos, precisa deixar a sua rede enviar.

## No prompt

O Knot também funciona no prompt de comando, como o git. Ali o arquivo é guardado só pelo nome, sem as pastas, e outra máquina traz ele por esse mesmo nome.

Table: O Knot no prompt

| Comando | O que faz |
| --- | --- |
| knot push oplog.sgs -m "primeira versão" | Envia o arquivo como uma revisão nova, com uma mensagem. |
| knot pull oplog.sgs | Grava neste computador a revisão mais nova do arquivo. Para uma mais antiga, escreva o número dela depois. Se você mudou o arquivo e não enviou, ele fica como está: envie ou apague antes. |
| knot log oplog.sgs | Lista as revisões do arquivo, da mais nova para a mais antiga. Sem um arquivo, lista as mais novas de todos. |
| knot status | Diz qual KnotHub você alcançou, e lista cada arquivo com quantas revisões ele tem. |

```command
id: jsc:command/mc_net/knot
```

## Se algo der errado

> [!PROBLEM] A janela diz Nenhum KnotHub alcança esta rede.
> Instale o KnotHub em um servidor de um rack desta rede, e deixe ele rodando.

> [!PROBLEM] O commit responde Nada mudou desde o último commit.
> Os arquivos marcados têm o mesmo texto que o KnotHub já guarda. Salve a sua mudança no disco e faça o commit de novo.

> [!PROBLEM] O knot push diz que o arquivo está como na última revisão.
> Ele não mudou desde o último envio. Mude o arquivo no disco e envie de novo. Se você mudou mesmo, o repositório está cheio: cabem 256 arquivos.

> [!PROBLEM] O Pull é recusado porque as suas mudanças em um arquivo não têm commit.
> Ele iria gravar por cima delas. Faça o commit do arquivo, ou apague ele, e puxe de novo.

> [!SEE] jsc:knot, jsc:server_racks, jsc:programs
