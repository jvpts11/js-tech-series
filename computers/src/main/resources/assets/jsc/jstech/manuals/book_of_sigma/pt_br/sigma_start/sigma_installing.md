---
section: sigma_start
order: 406
---
# Instalando os compiladores e o runtime

O Sigma e o Sigma# não vêm com o computador, então a primeira coisa é instalar as ferramentas deles. São até três pacotes, todos feitos pela Sigma Foundation: o Compilador Σ (scc), o Compilador Σ# (sgsc) e o Sigma Runtime (sigma). Cada pacote é instalado pelo nome, como qualquer outro programa ([](jsc:programs)).

> [!DEFINE] Compilador Σ
> O pacote scc, que transforma o seu código em Sigma em uma listagem.

> [!DEFINE] Compilador Σ#
> O pacote sgsc, que transforma o seu código em Sigma# em uma listagem. O depurador sgdb vem junto com ele.

> [!DEFINE] Sigma Runtime
> O pacote sigma, que dá ao computador o comando sigma, usado para rodar as suas listagens, e a ferramenta de empacotar sgpack.

Para começar, basta o compilador da linguagem que você vai usar: o computador roda pelo nome aquilo que ele compilou, com ou sem o runtime ([](jsc:sigma_run)). Mesmo assim, vale instalar o runtime em todo computador que aceite ele, porque é o comando sigma que dá mais memória a um programa, mostra o que está rodando e compila para outros computadores.

O compilador do Sigma é o menor dos três, e o único que cabe em um computador Vintage. Já o compilador do Sigma# e o runtime precisam de um Legacy ou mais novo.

A {{table}} mostra os três pacotes.

Table: Os três pacotes

| Pacote | Nome | Era mais antiga | Disco e memória |
| --- | --- | --- | --- |
| `scc` | Compilador Σ | Vintage | 4 MB de disco, 2 MB de memória enquanto roda |
| `sgsc` | Compilador Σ# | Legacy | 8 MB de disco, 16 MB de memória enquanto roda |
| `sigma` | Sigma Runtime | Legacy | 12 MB de disco, 24 MB de memória enquanto roda |

A memória da tabela é a que cada um usa em um computador Legacy. Como acontece com todo programa, ela é menor em um Vintage, e dobra a cada era a partir da Transition.

No Frames, a edição também conta. O Frames 95 só aceita o compilador do Sigma: para o compilador do Sigma# e para o runtime, você precisa do Frames XP ou mais novo.

Dá para instalar de dois jeitos: pelo Mirror, só com o nome, ou com o disco em que o pacote vem.

## Pelo Mirror

O Mirror é o repositório de pacotes da rede: um Mirror Server rodando em um dos computadores dela. Então o seu computador precisa estar em uma rede que tenha um. E ele só serve o que alguém levou até lá, por isso, na primeira vez, é preciso enviar o disco de cada pacote para ele ([](jsc:mirror)).

A {{table}} mostra como instalar pelo Mirror em cada sistema.

Table: Instalando pelo Mirror

| Sistema | O que digitar |
| --- | --- |
| Frames | `pckmgr install <name>` |
| Debian e Ubuntu | `apt install <name>` |
| Fedora | `dnf install <name>` |
| Arch | `pacman -S <name>` |
| Gentoo, que compila cada pacote a partir do código-fonte | `emerge <name>` |
| FreeBSD | `pkg install <name>` |
| OpenBSD | `pkg_add <name>` |
| Quince OS X e os sistemas depois dele | `keg install <name>` |

No lugar de name vai o nome do pacote, como scc ou sgsc.

1. Abra um prompt: o Prompt de Comando no Frames, um terminal nos outros sistemas.
2. Digite o comando do seu sistema com o nome scc ou sgsc, como pckmgr install sgsc, e aperte [[Enter]].
3. Faça o mesmo com o nome sigma, se o seu computador for um Legacy ou mais novo.
4. Digite só o nome do compilador, como sgsc. Se ele responder com a linha de uso, está tudo pronto.

## Por um disco

O MC-DOS, o MC-NET, o UNIX System V e os primeiros sistemas da Quince só instalam programas por mídia de instalação, e não pelo Mirror. Na prática, em um computador Vintage o jeito é este. O Compilador Σ vem em um disquete, e os outros dois em CD. Esses discos aparecem em construções abandonadas ([](jsc:abandoned_buildings)), ou você compra de um Programador: o Novato vende os disquetes, e o Aprendiz vende os CDs ([](jsc:computer_villagers)).

1. Coloque o disco em uma unidade ligada ao computador: a Unidade de Disquete para o disquete, a Unidade de CD para o CD ([](jsc:drives)).
2. No prompt, digite install e o nome do pacote, como install scc, e aperte [[Enter]].

## O que o prompt ganha

Assim que um pacote é instalado, o comando dele passa a existir no prompt. O prompt é a linha onde você digita um comando e onde o sistema responde. Cada palavra de comando é um verbo: uma palavra que o sistema conhece, como install ou run.

> [!DEFINE] prompt
> A linha onde você digita um comando, e onde o sistema responde.

> [!DEFINE] verbo
> Uma palavra de comando que o sistema conhece, como install ou run.

Enquanto o pacote não estiver instalado, os verbos dele não existem no prompt. A {{table}} mostra qual pacote traz cada um.

Table: Os verbos que cada pacote traz

| Pacote | Verbos |
| --- | --- |
| `scc` | `scc` |
| `sgsc` | `sgsc`, `sgdb` |
| `sigma` | `sigma`, `sgpack` |

O sgdb é o depurador ([](jsc:sigma_debugging)), e o sgpack empacota um programa para outros jogadores instalarem ([](jsc:sigma_sharing)).

## Se algo der errado

> [!PROBLEM] Aparece "sgsc precisa de hardware Legacy ou posterior".
> Este computador é um Vintage: instale nele o compilador do Sigma, o scc. Ou use um computador Legacy ou mais novo.

> [!PROBLEM] Aparece "não foi possível localizar o pacote sgsc".
> O Mirror ainda não tem esse pacote para o sistema deste computador. Envie o disco dele no Mirror Server ([](jsc:mirror)). No Frames, você pode procurar o nome com pckmgr search.

> [!PROBLEM] Aparece "não foi possível resolver mirror:// - conecte este computador a uma rede com um Mirror".
> Ligue este computador a uma rede com um Mirror, ou instale pelo disco.

> [!PROBLEM] Aparece "este sistema instala programas a partir de mídia de instalação, não de um gerenciador de pacotes".
> Coloque o disco do pacote em uma unidade ligada ao computador, e digite install com o nome dele.

> [!PROBLEM] Aparece "requisitos não atendidos (hardware ou espaço livre em disco)".
> O computador é de uma era antiga demais para o pacote, ou falta espaço no disco. Libere espaço, ou use um computador de uma era mais nova.

> [!PROBLEM] Aparece "este verbo precisa de um nome de pacote" depois de pckmgr install.
> Faltou o nome do pacote depois de install, como em pckmgr install scc.

> [!SEE] jsc:programs, jsc:mirror, jsc:sigma_first_program
