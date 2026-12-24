---
section: network_operation
order: 105
icon: jsc:server
---
# O Mirror

O Mirror é de onde os computadores da sua rede baixam pacotes pelo nome, sem precisar de disco nenhum: programas, áreas de trabalho, atualizações, os apps dos seus portáteis e tudo o que os jogadores publicam. Para a rede ter um, basta que um dos computadores dela rode o programa Mirror Server. Só que ele começa vazio, e só serve o que você levar para ele. Encher o Mirror é o jeito de a sua rede ter software.

> [!DEFINE] O Mirror
> O serviço de pacotes de uma rede: um ou mais Mirror Servers, cada um servindo os pacotes que guarda.

## O seu primeiro Mirror

O Mirror pode ser qualquer computador da Legacy em diante, inclusive o Mainframe, desde que rode Linux, Frames, um BSD ou Solarix. O programa ocupa 128 megabytes (MB) de disco e 64 MB de memória RAM. Para montar o seu, você deve:

1. Encontrar o disco do Mirror Server, em uma construção abandonada ([](jsc:abandoned_buildings)) ou com um Programador ([](jsc:computer_villagers)), e colocar ele em uma unidade ligada ao computador ([](jsc:drives)).
2. Digitar install mirror-server no prompt desse computador.
3. Trocar o disco da unidade pelo disco do sistema que os seus computadores usam. Ele traz as áreas de trabalho do sistema, uma parte dos programas e a imagem de boot.
4. Digitar mirror upload para ver o que o disco tem, e depois o mesmo comando com o nome do repositório, como em mirror upload arch. Um repositório é o conjunto dos pacotes de um sistema, e cada um tem um nome curto ({{table}}).
5. Digitar só mirror para ver quanto de cada repositório ele já guarda e o que ainda está enchendo. Quando terminar, é só instalar pelo nome em qualquer computador da rede, com o gerenciador de pacotes dele ([](jsc:programs)).

Os outros programas de um sistema vêm cada um no seu disco, e o caminho é o mesmo: coloque na unidade e envie. O Mirror só responde enquanto o computador dele está ligado. Uma rede pode ter vários, e aí cada computador encontra o que estiver em qualquer um deles.

Se o computador tem área de trabalho, dá para fazer tudo isso pela janela do Mirror Server, que está explicada na página dela ([](jsc:mirror_servers)).

Table: Os repositórios, pelo nome que o comando usa

| Nome | De quem são os pacotes |
| --- | --- |
| `debian` | Debian, Ubuntu e ChromoOS |
| `mint` | Linux Mint |
| `fedora` | Fedora |
| `arch` | Arch Linux e os outros que usam o pacman |
| `gentoo` | Gentoo |
| `nixos` | NixOS |
| `freebsd`, `openbsd`, `netbsd` | Cada um dos BSDs |
| `solarix` | Solarix |
| `pkux` | PK-UX |
| `midsoft` | Todos os Frames |
| `quince` | O Quince OS X e os sistemas depois dele |
| `boot` | As imagens de boot, para iniciar e instalar um computador pela rede ([](jsc:network_boot)) |

No prompt desse computador, o comando `mirror` faz tudo o que a janela faz.

Table: O comando mirror, no computador que roda o Mirror Server

| Comando | O que faz |
| --- | --- |
| `mirror` | Mostra cada repositório, quanto dele o mirror guarda e o que está enchendo agora. |
| `mirror upload` | Lista o que dá para trazer do disco na unidade e dos computadores da rede. |
| `mirror upload arch` | Traz o que o disco tem desse repositório. |
| `mirror upload arch desk` | Traz o que o computador chamado desk instalou dele. |
| `mirror sync mirror.lighthouse.fed` | Copia de outro mirror o que falta neste. Sem endereço, procura de novo no último usado. |
| `mirror restore` | Restaura um repositório inteiro a partir da fita de backup dele, em uma biblioteca de fitas. |
| `mirror missing arch` | Lista os pacotes que faltam no repositório e onde conseguir cada um. |
| `mirror new alex` | Cria ppa/alex, um repositório em que os jogadores da rede publicam. |

## O que os jogadores publicam

Para publicar um programa seu, use o comando sgpack: primeiro sgpack build, que monta o pacote, depois sgpack publish. Ele vai para o primeiro repositório de jogadores da rede em que você possa publicar. Se você publicar com um nome que já existe, o pacote novo substitui o antigo, e é assim que se lança uma correção. Para tirar um pacote do ar, use sgpack unpublish.

## Se algo der errado

> [!PROBLEM] não foi possível resolver mirror://
> Este computador não está em uma rede que tenha Mirror. Ligue ele a uma, ou coloque um Mirror Server na sua.

> [!PROBLEM] não foi possível localizar o pacote
> O Mirror ainda não tem esse pacote. No computador do Mirror, digite mirror missing e o nome do repositório para ver onde conseguir. Confira também o nome, porque cada sistema chama os pacotes de um jeito.

> [!PROBLEM] o Mirror Server não está servindo
> Ou o computador dele não está em nenhuma rede, ou o serviço está parado. Ligue o cabo de dados e inicie o serviço de novo.

> [!PROBLEM] parou de encher um repositório: o disco deste computador pode estar cheio
> Cada pacote ocupa espaço no disco do Mirror. Libere espaço, ou coloque um disco maior no computador, e envie de novo: só vai o que ainda falta.

> [!PROBLEM] nenhum disco nas unidades deste computador traz pacotes daquele repositório
> Coloque na unidade o disco de um sistema desse repositório, ou de um programa que rode nele.

> [!PROBLEM] nenhum Mirror Server desta rede guarda um repositório de jogador em que você possa publicar
> Crie um no computador do Mirror, com mirror new e um nome.

> [!PROBLEM] isto não é um pacote
> Monte o pacote com sgpack build antes de publicar.

> [!SEE] jsc:mirror_servers, jsc:programs, jsc:network_boot
