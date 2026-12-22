---
section: get_programs
order: 80
icon: jsc:cd_rom
---
# Mirror Servers e fontes de software

Um Mirror Server é um programa num servidor que hospeda repositórios de pacotes para a rede, para que os computadores dela instalem pelo nome sem mídia ([](jsc:programs)). Ele roda no Linux, no Frames e nos BSDs, da era Legacy em diante. Um espelho começa vazio e se enche conforme você traz o que acha no mundo, ou copia de outro espelho. A página do Mirror diz como iniciar o seu primeiro, num prompt ([](jsc:mirror)).

> [!DEFINE] Mirror Server
> O programa de servidor que hospeda os repositórios de pacotes da rede, enchidos com mídia, com outros espelhos e com fitas.

## A janela

A tabela lista cada repositório que ele hospeda: os pacotes de um sistema, as atualizações de um fabricante, uma loja, imagens de boot, ou um repositório de jogadores. Cada linha diz quão completo o repositório está diante de tudo que aquele sistema tem, e a última mudança. Clique numa linha para abri-la: você pode pesquisar os pacotes que faltam e filtrá-los por seção, e cada pacote que falta diz onde consegui-lo, em que mídia da rede ele está, ou que só mídia o traz.

## Enchendo um espelho

- Enviar de mídia... copia para um repositório o que o disco no drive do servidor traz, ou o que um computador da rede instalou de mídia. O disco de um sistema traz todas as áreas de trabalho dele e uma parte dos programas; o disco de um programa, aquele programa. O diálogo diz quantos pacotes são novos no espelho e quão completo ele fica depois.
- Sincronizar de... copia um repositório de outro espelho, da sua rede ou de uma federada, pelo endereço dele, como `mirror.lighthouse.fed`. Sincronizar agora pergunta de novo mais tarde, e Sincronizar o N, numa linha aberta, copia só o que falta. Um espelho que outros podem sincronizar os serve do mesmo jeito.
- Restaurar da fita... restaura um repositório inteiro de uma vez a partir de uma fita de backup de um espelho completo. Essas fitas são achadas em datacenters abandonados; coloque uma numa biblioteca de fitas ligada à rede. Os pacotes que já estão no espelho não são lidos de novo.

Parar encerra o que o espelho está fazendo.

## Repositórios de jogadores

Novo repositório... cria um repositório para programas que jogadores publicam em Sigma#. Dê um nome a ele, diga quem pode publicar nele, e se outros espelhos podem sincronizá-lo. O diálogo mostra a linha de fonte que cada sistema acrescenta para instalar dele. O Virtual Studio publica nele, e um jogador que acrescenta a fonte recebe os programas e as atualizações deles pelo gerenciador de pacotes.

## De onde um computador instala

Sem fontes listadas, um computador pergunta aos Mirror Servers da sua rede. Um instalador também: ele oferece as áreas de trabalho que eles guardam, e o firmware inicia pela rede as imagens de boot que eles guardam ([](jsc:network_boot)). Para perguntar a outros, liste-os nas fontes do próprio sistema:

Table: As fontes de cada sistema

| Sistema | Onde ficam as fontes |
| --- | --- |
| Debian, Ubuntu, Mint | `/etc/apt/sources.list`, uma linha `deb http://host/...` cada |
| Arch | as linhas `Server =` de `/etc/pacman.d/mirrorlist` |
| Gentoo | a linha `GENTOO_MIRRORS="http://host/gentoo"` de `/etc/portage/make.conf` |
| FreeBSD | os arquivos de repositório do `pkg` |
| Frames | `pckmgr source list`, `pckmgr source add <nome> <endereço>`, `pckmgr source remove <nome>` |

`apt update` imprime uma linha Hit para cada fonte que respondeu e uma linha Err para uma que não respondeu, e diz quantos dos pacotes do sistema cada uma tem e de onde vem o resto.

No Linux Mint, as Fontes de Software escolhem os espelhos numa janela. A página Repositórios oficiais lista os espelhos da sua rede e das federadas, os mais rápidos primeiro, cada um com quão completo está; clique no campo Principal ou no Base, e depois num espelho, para usá-lo. Componentes opcionais acrescenta o código-fonte e os símbolos de depuração, e Atualizar o cache lê as fontes de novo.

> [!DEFINE] Fontes de Software
> A janela do Linux Mint que escolhe os espelhos de onde o gerenciador de pacotes instala.

## Se algo der errado

> [!PROBLEM] O Mirror Server diz que não está rodando neste computador.
> Inicie-o pelos serviços do servidor, ou abra-o de novo.

> [!PROBLEM] Um pacote diz que só mídia o traz.
> Nenhum espelho da rede o tem ainda. Ache o disco dele no mundo e envie, ou sincronize de um espelho que o tenha.

> [!PROBLEM] apt update imprime Err para uma fonte.
> Nada respondeu naquele endereço. Verifique o nome nas fontes, e se o servidor do espelho está rodando.

> [!PROBLEM] Restaurar da fita diz que nenhuma fita está numa biblioteca de fitas.
> Coloque antes a fita de um espelho completo numa biblioteca de fitas ligada à rede.

> [!SEE] jsc:programs, jsc:mirror, jsc:websites
