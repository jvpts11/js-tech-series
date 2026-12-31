---
section: get_programs
order: 79
icon: jsc:cd_rom
---
# Programas

Um programa é um software que faz um trabalho para você, como desenhar uma imagem, rodar um jogo ou guardar uma lista de arquivos. Todo sistema já vem com alguns, e você pode instalar outros. Cada programa tem um nome, roda em certos sistemas e ocupa um pouco de disco e de memória.

> [!DEFINE] Programa
> Um software que o sistema roda para você, numa janela ou num prompt.

Dá para instalar um programa de dois jeitos. O primeiro é pela mídia de instalação, que é o disco ou o pen drive em que ele vem: um CD (compact disc), um DVD (digital versatile disc) ou um pen drive USB (universal serial bus), por exemplo. O segundo é pelo [Mirror](jsc:mirror), só com o nome, sem mídia nenhuma.

## Onde achar um programa

Programa não se crafta. As mídias de instalação ficam nos baús das construções abandonadas, e cada construção guarda programas da era dela ([](jsc:abandoned_buildings)). Você também pode comprar de um Programador, um aldeão que vende em troca de esmeraldas e libera uma era nova a cada nível ([](jsc:computer_villagers)). A dica da mídia diz qual programa ela instala.

O que vale aqui é a era do programa, e não a do seu computador. Um programa da era Vintage vem em disquete mesmo que você vá usar ele num computador Advanced, então esse computador vai precisar de uma Unidade de Disquete.

A {{table}} mostra em que mídia vem cada era.

Table: Mídia de instalação por era

| Era do programa | Mídia | Unidade que você usa |
| --- | --- | --- |
| Vintage | Disquete | Unidade de Disquete |
| Legacy | CD | Unidade de CD |
| Transition | DVD | Unidade de DVD |
| Standard | Pen drive USB para um serviço que roda em segundo plano, DVD para o resto | Dock Station para o pen drive, Unidade de DVD para o disco |
| Advanced e Exa | Pen drive USB para um serviço que roda em segundo plano, Blu-ray para o resto | Dock Station para o pen drive, Unidade de Blu-ray para o disco |

Os sistemas seguem as mesmas mídias, conforme a era: os da Vintage vêm em disquete, os da Legacy em CD, os da Transition em DVD, e os da Standard, Advanced e Exa em pen drive. Uma unidade mais nova também lê os discos das mais antigas, e a porta USB na frente de um gabinete aceita pen drive. As unidades têm uma página só delas ([](jsc:drives)).

## Instalando pela mídia

1. Coloque a mídia de instalação numa unidade ligada ao computador. A unidade está ligada quando tem um cabo periférico até ele, quando está encostada nele ou quando fica numa baia do gabinete.
2. Num prompt, digite install e o nome do programa, e aperte [[Enter]]. O computador responde com uma linha que começa com "Configurando" e diz o nome do programa e de onde ele está vindo, como o disquete ou o CD.
3. Quando terminar, abra o programa: pelo menu da área de trabalho, ou digitando o nome dele no prompt.

Na área de trabalho do Frames, dá para fazer isso sem digitar nada: abra Este Computador, dê dois cliques na unidade que tem o disco, e mais dois no instalador que está dentro.

> [!DEFINE] Área de trabalho
> A cara gráfica de um sistema: as janelas, os ícones, os menus e os programas que você abre por ali.

Depois de instalar, pode tirar a mídia e usar em outro computador. Ela não se gasta.

### Programas que vêm em partes

Alguns programas abrem um instalador próprio, que pergunta o que você quer. O Midsoft IQL Server é um motor, e com ele vêm um estúdio, um banco de exemplo e mais coisas; já o Virtual Studio pergunta que tipos de projeto você faz. Marque as partes que quiser. O instalador diz quanto elas ocupam do disco e quanto sobra.

Mudou de ideia? Rode o instalador de novo pelo disco. Ele mostra o que está instalado, e você acrescenta o que tinha deixado de fora ou tira alguma parte.

Num prompt do Frames, uma palavra depois do nome do instalador já faz a escolha por você, como mostra a {{table}}.

Table: O que um instalador aceita no prompt

| Digite | O que faz |
| --- | --- |
| `setup /S` | Instala as partes de costume e não pergunta nada. |
| `setup /S /ALL` | Instala todas as partes. |
| `setup /ADD:<parte>` | Acrescenta uma parte a um programa já instalado. |
| `setup /REMOVE:<parte>` | Tira uma parte. |
| `setup /?` | Lista as partes pelo nome. |

Num Quince, você arrasta o programa para Aplicativos, e não há nada para escolher.

## Instalando pelo Mirror

Pelo Mirror você instala só com o nome, mas o computador precisa estar numa rede que tenha um. O Mirror é o serviço de pacotes da rede: um Mirror Server rodando num dos computadores dela, cheio do que vocês foram achando pelo mundo ([](jsc:mirror)). Cada computador baixa dele com o seu gerenciador de pacotes.

> [!DEFINE] Pacote
> Um programa do jeito que o repositório da rede guarda, pronto para instalar pelo nome.

> [!DEFINE] Gerenciador de pacotes
> O programa que busca um pacote e anota o que está instalado no computador, como o apt, o dnf, o pacman, o emerge, o pkg e o pckmgr.

A {{table}} mostra o gerenciador de pacotes de cada sistema e o que digitar para instalar um pacote.

Table: Gerenciadores de pacotes por sistema

| Sistema | Gerenciador de pacotes | Para instalar um pacote |
| --- | --- | --- |
| Ubuntu, Debian, Linux Mint e ChromoOS | `apt` | `apt install <pacote>` |
| Fedora | `dnf` | `dnf install <pacote>` |
| Arch Linux e CachyOS | `pacman` | `pacman -S <pacote>` |
| Gentoo | `emerge` | `emerge <pacote>` |
| NixOS | `nix-env` | `nix-env -iA nixos.<pacote>` |
| FreeBSD | `pkg` | `pkg install <pacote>` |
| OpenBSD | `pkg_add` | `pkg_add <pacote>` |
| NetBSD | `make` | `make install`, na pasta do pacote em `/usr/pkgsrc` |
| Solarix, até o 10 | `pkgadd` | `pkgadd -d <pacote>` |
| Solarix, do 11 em diante | `pkg` | `pkg install <pacote>` |
| PK-UX | `swinstall` | `swinstall -s <depot> <pacote>` |
| Frames | `pckmgr` | `pckmgr install <pacote>` |
| Quince OS X e os sistemas depois dele, da era Standard em diante | `keg` | `keg install <pacote>` |
| MC-DOS, MC-NET, UNIX System V, NonStop OS, Quince System e Quince OS 9 | Nenhum: estes sistemas só instalam programas pela mídia. | `install <programa>`, com o disco dele numa unidade |

Algumas áreas de trabalho também têm uma janela para isso: o Linux Mint tem o Software Manager ([](jsc:mint_software_manager)), e os sistemas mais novos da Quince têm a loja deles ([](jsc:quince_programs)). Já o Droidix não tem gerenciador de pacotes para digitar: os apps dele vêm da loja dele.

O Gentoo compila cada programa a partir do código-fonte. Se o computador tem espaço para a compilação, ela aparece rodando no terminal, e a resposta só vem no fim.

## Procurando, listando e removendo

Estes comandos funcionam no prompt de qualquer sistema:

Table: Os comandos para programas

| Comando | O que faz |
| --- | --- |
| `programs` | Lista os programas instalados neste computador. |
| `store` ou `available` | Lista todos os programas que não vêm de fábrica, um por linha, com o comando de instalação do lado. |
| `install <programa>` | Instala um programa a partir da mídia que está numa unidade ligada. |
| `uninstall <programa>` | Remove um programa deste computador, no MC-DOS e no Frames. Num sistema Unix, quem remove é o gerenciador de pacotes ([](jsc:software_commands)). |

A lista do store é a mesma em qualquer computador, então um programa que está nela ainda pode se recusar a instalar no seu, e a instalação diz por quê. Quando não sobra nada, o store responde "nada mais para instalar".

Você também pode remover um programa pela página Programas das Configurações, ou com o gerenciador de pacotes. No Frames, o pckmgr entende os verbos install, remove, search, list, update e source. O list com --available mostra tudo que o Mirror oferece, e o source diz para quais Mirrors ele pergunta ([](jsc:mirror_servers)).

Alguns programas são serviços que rodam num Mainframe. Quando você instala um deles ali, o serviço já entra no ar, e o Mainframe anota a versão. Outros ainda precisam de um motor de IQL na rede ([](jsc:engines)).

E dá para publicar os seus próprios pacotes no Mirror, para outros jogadores instalarem, com a ferramenta de pacotes do Sigma ([](jsc:sigma_publish_mirror)).

Os programas dos outros capítulos têm páginas próprias: o Gerenciador de Crafting ([](jsc:crafting_manager)), o Estúdio de Patterns ([](jsc:pattern_studio)) e o Workshop ([](jsc:workshop)). Os da área de trabalho vêm nas próximas páginas: a janela Rede, Este Computador, Arquivos, o Editor, Configurações, o Monitor do Sistema, o Gerenciador de Tarefas, a Calculadora, o Paint, o Exceed e os jogos. E os livros da série, um para cada família de sistemas, vão mais fundo ([](jsc:library)).

## Atualizações

Quando o Mirror tem uma versão mais nova de um programa seu, a página Programas das Configurações marca ele, em qualquer área de trabalho. Embaixo do nome aparece "atualização disponível", com a versão nova e a que você tem, e o botão Atualizar instala a nova. No alto, a página diz quantas atualizações o Mirror tem. Um pacote que outro jogador publicou de novo com o mesmo nome também conta como atualização.

No prompt, quem faz isso é o gerenciador de pacotes. A {{table}} mostra como cada um lista as atualizações, sem instalar nada, e como instala todas. Atualizar nunca traz um programa que você não tinha. No UNIX System V, as atualizações só aparecem nas Configurações. No OpenBSD, o syspatch -c lista os patches do próprio sistema ([](jsc:openbsd_patches)).

Table: Os comandos das atualizações

| Gerenciador | Lista | Instala |
| --- | --- | --- |
| `apt` | `apt list --upgradable` | `apt upgrade` |
| `dnf` | `dnf check-update` | `dnf upgrade` |
| `pacman` | `pacman -Qu` | `pacman -Syu` |
| `emerge` | `emerge -pvuD @world` | `emerge --update @world` |
| `pkg` | `pkg version -vRL=` | `pkg upgrade` |
| `pkg_add` | `pkg_add -un` | `pkg_add -u` |
| `keg` | `keg outdated` | `keg upgrade` |
| `nix-env` | só nas Configurações | `nix-env -u` |
| `pckmgr` | só nas Configurações | `pckmgr update` |

## Se algo der errado

> [!PROBLEM] A instalação diz que o programa precisa do disco de instalação em uma unidade conectada.
> Coloque o disco desse programa numa unidade ligada a este mesmo computador e instale de novo.

> [!PROBLEM] O disco não entra na unidade.
> A unidade é de um tipo mais antigo do que o disco. A tabela lá de cima diz qual unidade lê a mídia de cada era.

> [!PROBLEM] A instalação diz que o programa precisa de hardware de uma era mais nova.
> O seu computador é mais antigo do que o programa aceita. Instale num mais novo.

> [!PROBLEM] A instalação diz que o programa só instala em um tipo de computador, como o Mainframe.
> Instale no tipo de computador que a mensagem diz.

> [!PROBLEM] A instalação diz que não há espaço no disco, que o processador é lento demais ou que falta memória de vídeo.
> A mensagem mostra o que o computador tem e o que o programa precisa, como em "não há espaço livre no disco: 0 MB de 8 MB". Resolva o que falta e instale de novo.

> [!PROBLEM] A instalação diz que não foi possível resolver mirror://.
> O computador não está numa rede com um Mirror. Ligue ele a uma ([](jsc:mirror)).

> [!PROBLEM] A instalação diz que este sistema instala programas a partir de mídia de instalação, não de um gerenciador de pacotes.
> Coloque a mídia do programa numa unidade ligada e instale por ela.

> [!PROBLEM] A instalação diz que não foi possível localizar o pacote, seguido de um nome.
> O Mirror ainda não tem esse pacote, ou o nome dele é outro. Procure o nome com o search do seu gerenciador de pacotes, e veja no Mirror o que está faltando ([](jsc:mirror)).

> [!PROBLEM] A instalação diz que este computador ainda está configurando um programa.
> Espere essa instalação terminar antes de começar outra.

> [!PROBLEM] A instalação diz que não pôde ser gravada no disco.
> O disco está cheio, ou não tem disco. Libere espaço ou coloque um disco no computador, e instale de novo.

> [!PROBLEM] A instalação diz que um programa já é a versão mais recente.
> Está tudo certo: ele já está instalado e atualizado.

> [!SEE] jsc:installing, jsc:the_systems, jsc:drives, jsc:mirror
