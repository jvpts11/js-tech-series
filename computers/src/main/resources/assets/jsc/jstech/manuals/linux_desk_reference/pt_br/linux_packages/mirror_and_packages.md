---
section: linux_packages
order: 293
---
# O Mirror e os pacotes nele

O Mirror é o servidor de pacotes da rede. Ele guarda os programas e as áreas de trabalho que apt e dnf buscam. É um Mirror Server, um programa num dos computadores da rede, e guarda o que você trouxe para ele ([](jsc:mirror_servers)). Um computador Linux alcança o Mirror pelo cabo de dados. O Guia de Operações tem uma página própria sobre o Mirror ([](jsc:mirror)).

## Fazendo de um computador Linux o Mirror

1. Coloque o disco do Mirror Server numa unidade ligada ao computador, e digite install mirror-server.
2. Coloque o disco da sua distribuição na unidade, e digite mirror upload para ver o que ele traz.
3. Digite mirror upload e o repositório, como em mirror upload debian. As áreas de trabalho da distribuição vêm com ele, e uma parte dos programas.
4. Faça o mesmo com o disco de cada programa que você quer na rede.

Digite mirror a qualquer momento para ver o que ele guarda, e mirror missing debian para ver o que falta. Se aparecer "não foi possível resolver mirror://", confira se o computador dele está ligado.

Quando um Mirror responde, a inicialização de um computador imprime "Found package mirror on" e o nome dele.

## O que há para instalar

A tabela lista os programas que apt e dnf oferecem no Linux, depois que o Mirror os guarda. Para cada um, ela dá o disco que ocupa, a memória que mantém enquanto roda e a era mais antiga que consegue rodá-lo. O nome da primeira coluna é o que você digita depois de install. Programas que vêm com todo sistema, como o programa Arquivos e as Configurações, não estão na tabela.

Table: Programas que o Mirror oferece ao Linux

| Comando | Programa | Disco e RAM | Era mínima |
| --- | --- | --- | --- |
| `kde-plasma` | Área de trabalho KDE Plasma | 256 MB de disco, 224 MB de RAM | Legacy |
| `gnome` | Área de trabalho GNOME | 192 MB de disco, 256 MB de RAM | Legacy |
| `cinnamon` | Área de trabalho Cinnamon | 160 MB de disco, 160 MB de RAM | Standard |
| `vim` | Editor Vim | 8 MB de disco, 4 MB de RAM | Vintage |
| `emacs` | Editor Emacs | 24 MB de disco, 12 MB de RAM | Vintage |
| `screenfetch` | screenfetch, a identidade do sistema com o seu logo | 4 MB de disco, 1 MB de RAM | Vintage |
| `sgsc` | Compilador Sigma# | 8 MB de disco, 16 MB de RAM | Legacy |
| `scc` | Compilador Sigma | 4 MB de disco, 2 MB de RAM | Vintage |
| `sigma` | Runtime Sigma, um serviço em segundo plano | 12 MB de disco, 24 MB de RAM | Legacy |
| `mirror-server` | Mirror Server | 128 MB de disco, 64 MB de RAM | Legacy |
| `mines` | Campo Minado | 16 MB de disco, 1 MB de RAM | Vintage |
| `solitaire` | Paciência | 16 MB de disco, 1 MB de RAM | Vintage |
| `snake` | Snake | 8 MB de disco, 1 MB de RAM | Vintage |
| `ark` | 67ark, o arquivador | 24 MB de disco, 16 MB de RAM | Vintage |
| `paint` | Paint | 48 MB de disco, 32 MB de RAM | Vintage |
| `soundfoundry` | Soundfoundry, para música | 4 MB de disco, 16 MB de RAM | Legacy |
| `exceed` | Exceed, a planilha de células | 64 MB de disco, 64 MB de RAM | Vintage |
| `messenger` | Midsoft Messenger | 48 MB de disco, 32 MB de RAM | Vintage |
| `knot` | Knot, a ferramenta de repositório | 48 MB de disco, 32 MB de RAM | Vintage |
| `insights` | Análise de Armazenamento | 64 MB de disco, 64 MB de RAM | Vintage |
| `planner` | Planejador de Fabricação | 64 MB de disco, 64 MB de RAM | Vintage |
| `autoeng` | Motor de Automação, um serviço | 32 MB de disco, 64 MB de RAM | Vintage |
| `msgsvc` | Serviço de Mensagens, um serviço | 48 MB de disco, 8 MB de RAM | Vintage |
| `iqlengine` | Motor IQL, apenas no Mainframe | 32 MB de disco, 24 MB de RAM | Vintage |
| `nextgreiql` | Motor NextgreIQL, apenas no Mainframe | 32 MB de disco, 48 MB de RAM | Legacy |
| `youriql` | Motor Prophet YourIQL, apenas no Mainframe | 32 MB de disco, 24 MB de RAM | Legacy |
| `prophetdb` | Motor Prophet Database, apenas no Mainframe | 64 MB de disco, 96 MB de RAM | Vintage |

Os números são os do próprio jogo, não requisitos exatos. Um programa só é instalado em um computador que tenha o disco e o hardware para ele. O tempo de instalação é o tamanho do programa dividido por 8 MB por segundo, multiplicado pelo fator da era: 1 na Vintage, 2 na Legacy, 3 na Transition, 4 na Standard, 8 na Advanced, 16 na Exa e 32 na Singularity. O tempo fica entre 3 e 90 segundos.

Remover um programa leva um quinto do tempo que a instalação leva. Programas que os jogadores publicam no Mirror são instalados da mesma forma. Um programa do jogador escrito em Sigma# precisa primeiro do Sigma Runtime: apt install sigma. A publicação é descrita em [](jsc:sigma_publish_mirror).

## Se algo der errado

> [!PROBLEM] E: não foi possível resolver mirror://: conecte este computador a uma rede com um Mirror
> Conecte o cabo de dados do computador à rede. Se a rede ainda não tiver um Mirror, faça de um dos computadores dela o Mirror, como acima.

> [!PROBLEM] não foi possível localizar o pacote
> O Mirror ainda não o guarda. Envie o disco em que ele vem: mirror missing debian diz qual.

> [!PROBLEM] este computador não pode armazenar programas instalados
> Este computador não tem onde guardar programas instalados. Instale o programa em um computador com disco.

> [!SEE] jsc:apt, jsc:dnf, jsc:mirror, jsc:mainframes
