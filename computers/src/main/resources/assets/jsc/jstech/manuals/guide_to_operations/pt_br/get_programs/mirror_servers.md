---
section: get_programs
order: 80
icon: jsc:cd_rom
---
# Mirror Servers e fontes de software

O Mirror Server é o programa que guarda os repositórios de pacotes da rede, para os computadores dela instalarem pelo nome, sem mídia ([](jsc:programs)). Ele roda num servidor ou em qualquer outro computador com Linux, Frames, um BSD ou Solarix, da era Legacy em diante. Um Mirror começa vazio e vai enchendo com o que você leva para ele, seja achado pelo mundo ou copiado de outro Mirror.

Onde achar o programa e como montar o primeiro, num prompt, está na página do Mirror ([](jsc:mirror)). Aqui o assunto é a janela dele, para os sistemas com área de trabalho, e de onde cada computador tira os pacotes.

> [!DEFINE] Mirror Server
> O programa que guarda os repositórios de pacotes da rede e entrega eles aos computadores. Ele enche com mídias, com outros Mirrors e com fitas.

## A janela

Um repositório é um conjunto de pacotes guardados juntos com um nome curto, como debian. A tabela da janela mostra cada um que ele tem: os pacotes de um sistema, as atualizações de um fabricante, uma loja, as imagens de boot ou o repositório de um jogador. Cada linha diz o quanto ele está completo, comparado com tudo que aquele sistema tem, e quando mudou pela última vez. Clique numa linha para abrir. Dentro dela dá para procurar os pacotes que faltam e filtrar por seção, e cada um deles diz onde conseguir: em que mídia da rede ele está, ou que só existe em mídia.

## Enchendo um Mirror

- Enviar de mídia... copia para um repositório o que tem no disco que está na unidade do servidor, ou o que um computador da rede instalou de alguma mídia. O disco de um sistema traz todas as áreas de trabalho dele e uma parte dos programas, e o disco de um programa traz só aquele programa. A janelinha diz quantos pacotes são novos e como o repositório fica depois.
- Sincronizar de... copia um repositório de outro Mirror, da sua rede ou de uma federada, pelo endereço dele, como `mirror.lighthouse.fed`. Mais tarde, Sincronizar agora pergunta de novo, e Sincronizar o N, numa linha aberta, copia só o que falta. Se você deixar, os outros também sincronizam do seu.
- Restaurar da fita... recupera um repositório inteiro de uma vez, a partir da fita de backup de um Mirror completo. Essas fitas aparecem nos datacenters abandonados ([](jsc:abandoned_buildings)). Coloque uma numa Biblioteca de Fitas ligada à rede ([](jsc:backups)), e os pacotes que já estão no Mirror nem são lidos de novo.

O botão Parar interrompe o que ele estiver fazendo. Todo pacote ocupa espaço no disco do Mirror, então, quando o disco enche, ele para e avisa na linha do repositório. Libere espaço e mande continuar, que ele segue de onde parou.

Deu certo quando outro computador da rede instala pelo nome um pacote que antes não conseguia.

## Repositórios de jogadores

Novo repositório... cria um lugar para os programas que os jogadores publicam em Sigma#. Você dá um nome, diz quem pode publicar e se outros Mirrors podem sincronizar. A janelinha mostra a linha que cada sistema precisa acrescentar nas fontes dele para instalar dali. O Virtual Studio publica nesse repositório, e quem acrescenta a fonte recebe os programas e as atualizações pelo gerenciador de pacotes ([](jsc:sigma_publish_mirror)).

## De onde um computador instala

Sem nenhuma fonte na lista, o computador pergunta aos Mirror Servers da própria rede, então na sua rede você não precisa configurar nada. O instalador de um sistema faz igual: ele oferece as áreas de trabalho que os Mirrors têm, e o firmware consegue iniciar pela rede as imagens de boot deles ([](jsc:network_boot)). Para perguntar a outros, acrescente eles nas fontes do sistema:

Table: As fontes de cada sistema

| Sistema | Onde ficam as fontes |
| --- | --- |
| Debian, Ubuntu, Mint, ChromoOS | `/etc/apt/sources.list`, uma linha `deb http://host/...` para cada |
| Fedora | as linhas `baseurl=` de `/etc/yum.repos.d/mirror.repo` |
| Arch | as linhas `Server =` de `/etc/pacman.d/mirrorlist` |
| Gentoo | a linha `GENTOO_MIRRORS="http://host/gentoo"` de `/etc/portage/make.conf` |
| FreeBSD | o arquivo de repositório do `pkg`, `/usr/local/etc/pkg/repos/mirror.conf` |
| OpenBSD | `/etc/installurl`, um endereço em cada linha |
| Frames | `pckmgr source list`, `pckmgr source add <nome> <endereço>`, `pckmgr source remove <nome>` |

O `apt update` escreve uma linha Hit para cada fonte que respondeu e uma linha Err para cada uma que não respondeu. Ele também diz quantos pacotes do sistema cada fonte tem e de onde vem o resto.

No Linux Mint, dá para escolher os Mirrors numa janela, as Fontes de Software. A página Repositórios oficiais mostra os Mirrors da sua rede e das federadas, os mais rápidos primeiro, cada um com o quanto está completo. Para usar um, clique no campo Principal ou no Base, e depois no Mirror. Componentes opcionais acrescenta o código-fonte e os símbolos de depuração, e Atualizar o cache lê as fontes de novo.

> [!DEFINE] Fontes de Software
> A janela do Linux Mint em que você escolhe de quais Mirrors o gerenciador de pacotes instala.

## Se algo der errado

> [!PROBLEM] O Mirror Server diz que não está rodando neste computador.
> Inicie ele pelos serviços do servidor, ou abra de novo.

> [!PROBLEM] Um pacote diz que só existe em mídia.
> Nenhum Mirror da rede tem ele ainda. Ache o disco pelo mundo e envie, ou sincronize de um Mirror que tenha.

> [!PROBLEM] Um repositório parou antes de ficar completo.
> O disco do Mirror encheu. Libere espaço, ou coloque um disco maior no computador, e mande o repositório continuar.

> [!PROBLEM] O apt update escreve Err numa fonte.
> Ninguém respondeu naquele endereço. Confira o nome nas fontes, e veja se o servidor daquele Mirror está ligado.

> [!PROBLEM] A Restaurar da fita diz que não tem fita nenhuma numa biblioteca de fitas.
> Coloque antes a fita de um Mirror completo numa Biblioteca de Fitas ligada à rede.

> [!SEE] jsc:programs, jsc:mirror, jsc:websites
