---
section: linux_packages
order: 293
---
# O Mirror e os pacotes que ele tem

O Mirror é o servidor de pacotes da rede. É dele que o apt, o dnf e os instaladores baixam programas e áreas de trabalho. Por trás está o Mirror Server, um programa que roda num dos computadores da rede e só tem o que você levou para ele ([](jsc:mirror_servers)). Sem Mirror o Linux funciona do mesmo jeito, só que cada programa precisa vir do próprio disco, com o comando install ([](jsc:programs)).

O computador alcança o Mirror pela rede, seja por cabo de dados ou por wi-fi. Quando um responde, o boot escreve "Found package mirror on" e o nome do computador onde ele está.

## Fazendo de um computador Linux o Mirror

Serve qualquer computador da era Legacy em diante. O Mirror Server ocupa 128 MB de disco, fora o espaço de cada pacote que ele guarda.

1. Ache o disco do Mirror Server numa construção abandonada ou com um Programador ([](jsc:mirror)). Coloque numa unidade ligada ao computador e digite install mirror-server.
2. Coloque o disco da sua distribuição na unidade e digite mirror upload, para ver o que ele traz.
3. Digite mirror upload e o nome do repositório, como em mirror upload debian. As áreas de trabalho da distribuição vão junto, e uma parte dos programas também.
4. Faça o mesmo com o disco de cada programa que você quer na rede.

O repositório é debian para Debian, Ubuntu e ChromoOS, mint para o Linux Mint, fedora para o Fedora, arch para o Arch Linux e o CachyOS, gentoo para o Gentoo e nixos para o NixOS.

Digite mirror quando quiser ver o que ele tem, e mirror missing debian para saber o que falta e onde conseguir. Deu certo quando o apt search, em outro computador da rede, mostra os pacotes.

## O que dá para instalar

As tabelas abaixo mostram tudo que o Linux consegue instalar, depois que o Mirror tiver. O nome da primeira coluna é o que você digita depois de install. Os programas que já vêm com toda área de trabalho, como Arquivos e Configurações, não estão nelas.

A era é a mais antiga que roda o programa, e a memória é quanto ele gasta num computador Legacy. Num mais novo ele gasta mais: o dobro num Transition, 4 vezes num Standard, 8 num Advanced e 16 num Exa.

A área de trabalho é o que dá janelas à distribuição ([](jsc:desktops)).

Table: Áreas de trabalho

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `kde-plasma` | KDE Plasma | 256 MB de disco, 80 MB de RAM | Legacy |
| `gnome` | GNOME | 192 MB de disco, 72 MB de RAM | Legacy |
| `cinnamon` | Cinnamon | 160 MB de disco, 56 MB de RAM | Standard |
| `cde` | CDE | 32 MB de disco, 8 MB de RAM | Legacy |

Estes funcionam no prompt, ou ajudam você a programar.

Table: No prompt, e para programar

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `vim` | Vim, um editor | 8 MB de disco, 4 MB de RAM | Legacy |
| `emacs` | Emacs, um editor | 24 MB de disco, 12 MB de RAM | Legacy |
| `screenfetch` | screenfetch, os dados do sistema com o logo dele | 4 MB de disco, 1 MB de RAM | Legacy |
| `scc` | Compilador Σ | 4 MB de disco, 2 MB de RAM | Legacy |
| `sgsc` | Compilador Σ# | 8 MB de disco, 16 MB de RAM | Legacy |
| `sigma` | Sigma Runtime, o serviço que roda programas em Σ# | 12 MB de disco, 24 MB de RAM | Legacy |
| `virtualcode` | Virtual Studio Code | 128 MB de disco, 48 MB de RAM | Legacy |
| `exposure` | Exposure, um editor | 192 MB de disco, 64 MB de RAM | Legacy |
| `knot` | Knot, para guardar versões dos seus arquivos | 48 MB de disco, 32 MB de RAM | Legacy |
| `postie` | Postie, que testa as rotas de um servidor | 90 MB de disco, 64 MB de RAM | Standard |
| `framer` | Framer, que roda programas dos Frames | 140 MB de disco, 64 MB de RAM | Legacy |

Estes são os programas do dia a dia e os jogos, e precisam de uma área de trabalho.

Table: Para o dia a dia

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `chrome` | Chromo, um navegador | 120 MB de disco, 96 MB de RAM | Standard |
| `messenger` | Midsoft Messenger | 48 MB de disco, 32 MB de RAM | Legacy |
| `exceed` | Exceed, uma planilha | 64 MB de disco, 64 MB de RAM | Legacy |
| `paint` | Paint | 48 MB de disco, 32 MB de RAM | Legacy |
| `ark` | 67ark, o compactador | 24 MB de disco, 16 MB de RAM | Legacy |
| `soundfoundry` | Soundfoundry, para música | 4 MB de disco, 16 MB de RAM | Legacy |
| `teampeeker` | TeamPeeker, para ver a tela de um parceiro | 40 MB de disco, 48 MB de RAM | Legacy |
| `mines` | Campo Minado | 16 MB de disco, 1 MB de RAM | Legacy |
| `solitaire` | Paciência | 16 MB de disco, 1 MB de RAM | Legacy |
| `snake` | Snake | 8 MB de disco, 1 MB de RAM | Legacy |
| `kubiki` | Kubiki | 8 MB de disco, 1 MB de RAM | Legacy |

Estes cuidam da rede e das máquinas dela. Alguns só entram no tipo de computador que aparece ao lado do nome.

Table: Para a rede e as máquinas dela

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `mirror-server` | Mirror Server | 128 MB de disco, 64 MB de RAM | Legacy |
| `insights` | Análise de Armazenamento | 64 MB de disco, 64 MB de RAM | Legacy |
| `studio` | Estúdio de Patterns | 96 MB de disco, 24 MB de RAM | Legacy |
| `planner` | Planejador de Crafting | 64 MB de disco, 64 MB de RAM | Legacy |
| `craftmgr` | Gerenciador de Crafting | 128 MB de disco, 32 MB de RAM | Legacy |
| `workshop` | Workshop | 64 MB de disco, 16 MB de RAM | Legacy |
| `automgr` | Gerenciador de Automação | 64 MB de disco, 96 MB de RAM | Legacy |
| `remotectl` | Controle Remoto | 48 MB de disco, 48 MB de RAM | Legacy |
| `gatewaymgr` | Gerenciador de Gateway | 96 MB de disco, 32 MB de RAM | Legacy |
| `borderlink` | Nouvell BorderLink | 24 MB de disco, 4 MB de RAM | Legacy |
| `clustermgr` | Gerenciador de Cluster | 96 MB de disco, 96 MB de RAM | Legacy |
| `backup` | Console de Backup | 48 MB de disco, 32 MB de RAM | Legacy |
| `litho` | Midsoft Lithography, para as máquinas da cadeia | 2 MB de disco, 1 MB de RAM | Legacy |
| `beacon` | Beacon, um painel da rede | 96 MB de disco, 240 MB de RAM | Transition |
| `courier-play` | Courier, um trabalho em várias máquinas | 60 MB de disco, 64 MB de RAM | Transition |
| `courier-tower` | Courier Tower | 90 MB de disco, 128 MB de RAM | Transition |
| `harborer` | Harborer, para contêineres | 160 MB de disco, 64 MB de RAM | Transition |
| `harborer-desktop` | Harborer Desktop | 220 MB de disco, 256 MB de RAM | Transition |
| `helmsman` | Helmsman, contêineres em várias máquinas | 180 MB de disco, 256 MB de RAM | Transition |
| `helmsman-dashboard` | Helmsman Dashboard | 40 MB de disco, 128 MB de RAM | Transition |
| `slurry` | Slurry, a fila dos supercomputadores | 12 MB de disco, 16 MB de RAM | Legacy |
| `weather` | Weather | 24 MB de disco, 48 MB de RAM | Legacy |
| `seisview` | Seismic Viewer | 64 MB de disco, 128 MB de RAM | Legacy |
| `isms` | IQL Server Management Studio | 128 MB de disco, 128 MB de RAM | Legacy |
| `sqldev` | Prophet IQL Developer | 128 MB de disco, 128 MB de RAM | Legacy |
| `prophet` | Prophet Reactive Console | 96 MB de disco, 64 MB de RAM | Legacy |
| `nextgre` | Nextgre Planner Studio | 96 MB de disco, 96 MB de RAM | Legacy |

Estes rodam em segundo plano e servem a rede inteira, quase todos num servidor.

Table: Para um Mainframe ou um servidor

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `iqlengine` | Midsoft IQL Server, um motor | 32 MB de disco, 24 MB de RAM | Legacy |
| `nextgreiql` | NextgreIQL, um motor | 32 MB de disco, 48 MB de RAM | Legacy |
| `youriql` | Prophet YourIQL, um motor | 32 MB de disco, 24 MB de RAM | Legacy |
| `prophetdb` | Prophet Database, um motor | 64 MB de disco, 96 MB de RAM | Legacy |
| `autoeng` | Motor de Automação | 32 MB de disco, 64 MB de RAM | Legacy |
| `backupsvc` | Serviço de Backup | 48 MB de disco, 32 MB de RAM | Legacy |
| `msgsvc` | Serviço de Mensagens | 48 MB de disco, 8 MB de RAM | Legacy |
| `knothub` | KnotHub, para compartilhar repositórios do Knot | 64 MB de disco, 16 MB de RAM | Legacy |
| `sfserver` | Soundfoundry Server | 32 MB de disco, 16 MB de RAM | Legacy |
| `loadbal` | Balanceador de Carga | 32 MB de disco, 16 MB de RAM | Legacy |
| `predcache` | Cache Preditivo | 32 MB de disco, 128 MB de RAM | Legacy |
| `integrity` | Monitor de Integridade | 32 MB de disco, 32 MB de RAM | Legacy |
| `datacomp` | Compressor de Dados | 32 MB de disco, 64 MB de RAM | Legacy |
| `miningpool` | Pool de Mineração | 32 MB de disco, 32 MB de RAM | Transition |
| `stakingpool` | Pool de Staking | 32 MB de disco, 32 MB de RAM | Transition |
| `opensouk` | OpenSouk, um mercado | 96 MB de disco, 64 MB de RAM | Standard |

Estes são para as moedas deste mundo ([](jsc:teracoin)).

Table: Para Teracoin e Ethera

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `wallet` | Carteira Cripto | 32 MB de disco, 64 MB de RAM | Transition |
| `miner` | Minerador Blockwright | 16 MB de disco, 8 MB de RAM | Transition |
| `miningpanel` | Painel de Mineração | 48 MB de disco, 48 MB de RAM | Transition |
| `stakingpanel` | Painel de Staking | 48 MB de disco, 48 MB de RAM | Transition |
| `lightkeep` | Lightkeep, o validador do Ethera | 24 MB de disco, 16 MB de RAM | Transition |
| `shopmgr` | Gerenciador de Loja | 40 MB de disco, 32 MB de RAM | Standard |

Estes treinam e rodam modelos, ou usam um computador quântico ([](jsc:ai_frameworks)).

Table: Para inteligência artificial e pesquisa

| Comando | Programa | Disco e RAM | A partir da era |
| --- | --- | --- | --- |
| `neuralmgr` | Neural Manager | 16 MB de disco, 16 MB de RAM | Legacy |
| `neurosim` | NeuroSim, um framework | 2 MB de disco, 2 MB de RAM | Legacy |
| `lantern` | Lantern, um framework | 8 MB de disco, 16 MB de RAM | Legacy |
| `theia` | Theia, um framework | 32 MB de disco, 64 MB de RAM | Transition |
| `espresso` | Espresso, um framework | 128 MB de disco, 256 MB de RAM | Standard |
| `tensorstream` | TensorStream, um framework | 512 MB de disco, 512 MB de RAM | Standard |
| `pylantern` | PyLantern, um framework | 1.024 MB de disco, 1.024 MB de RAM | Advanced |
| `opencompute` | OpenCompute, para placas de vídeo de qualquer marca | 64 MB de disco, 32 MB de RAM | Transition |
| `tensorserve` | TensorServe, um serviço de modelos | 256 MB de disco, 256 MB de RAM | Standard |
| `vserve` | vServe, um serviço de modelos | 256 MB de disco, 512 MB de RAM | Advanced |
| `quizkit` | Quizkit, para computadores quânticos | 512 MB de disco, 1.024 MB de RAM | Exa |

O Mirror também entrega os sites prontos, que são os pacotes que começam com ores- ([](jsc:websites)), o CachyOS Hello, para o CachyOS, e o que os jogadores publicam ([](jsc:sigma_publish_mirror)). Um programa de jogador feito em Sigma# precisa antes do Sigma Runtime: apt install sigma.

## Quanto tempo leva

A instalação leva o tamanho do programa dividido por 8 MB por segundo, e um computador mais novo é mais rápido: 2 vezes num Legacy, 3 num Transition, 4 num Standard, 8 num Advanced e 16 num Exa. Ela nunca leva menos de 3 segundos nem mais de 90. Remover leva um quinto do tempo de instalar.

## Se algo der errado

> [!PROBLEM] E: não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror
> Nenhum Mirror responde. Confira se o computador está na rede, e se o computador do Mirror está ligado. Se a rede ainda não tem um, faça de um dos computadores dela o Mirror, como explicado acima.

> [!PROBLEM] não foi possível localizar o pacote
> O Mirror ainda não tem esse pacote. Envie o disco em que ele vem: mirror missing debian diz qual é.

> [!PROBLEM] A mensagem diz que o programa "só instala em" outro tipo de computador.
> Instale nesse computador. As tabelas dizem qual é, ao lado do nome do programa.

> [!PROBLEM] este computador não pode armazenar programas instalados
> Ele não tem onde guardar programas. Instale num computador que tenha disco.

> [!SEE] jsc:apt, jsc:dnf, jsc:mirror, jsc:mainframes
