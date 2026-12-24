---
section: gentoo_base
order: 320
---
# O make.conf e o MAKEOPTS

Antes de compilar qualquer programa, o Portage lê um arquivo de opções: o /etc/portage/make.conf, no sistema novo. A base já traz um, com as opções do compilador, o idioma das mensagens e o ajuste que decide quantas compilações rodam ao mesmo tempo. É nesse último que vale a pena mexer, porque é ele que faz um processador forte terminar a instalação mais cedo.

O seu processador (CPU) tem vários núcleos, e cada um consegue fazer um trabalho diferente ao mesmo tempo. Passe o mouse no processador para ver quantos ele tem ([](jsc:processors)).

> [!DEFINE] Núcleo
> Uma das unidades que fazem conta dentro de um processador. Cada uma pode fazer um trabalho diferente ao mesmo tempo.

A {{table}} mostra as linhas do make.conf que vem com a base.

Table: As linhas do make.conf da base

| Linha | O que faz |
| --- | --- |
| `COMMON_FLAGS="-O2 -pipe"` | As opções do compilador para todos os programas. -O2 pede programas mais rápidos, e -pipe deixa o próprio compilador mais rápido. |
| `SGFLAGS="${COMMON_FLAGS}"` | Passa essas opções para os programas escritos em Sigma. |
| `SGSFLAGS="${COMMON_FLAGS}"` | Passa essas opções para os programas escritos em Sigma#. |
| `LC_MESSAGES=POSIX.utf8` | Escreve as mensagens da compilação em inglês. |

Repare que não tem nenhuma linha MAKEOPTS. Sem ela, só uma compilação roda de cada vez, o que é um desperdício em uma máquina com vários núcleos. Então coloque a linha você mesmo: ela é a única do arquivo que muda o tempo que você espera.

> [!DEFINE] MAKEOPTS
> A opção do make.conf que diz quantas compilações rodam ao mesmo tempo.

## Como colocar a linha

1. Digite nano -w /mnt/gentoo/etc/portage/make.conf e aperte [[Enter]].
2. Escreva uma linha nova, MAKEOPTS="-j4", com a quantidade de núcleos que você tem depois do -j. Não mexa nas outras.
3. Aperte [[Ctrl]]+[[X]], depois [[Y]] e depois [[Enter]], para salvar e fechar o nano ([](jsc:medium_shell)).

Se você já está dentro do sistema novo, dá para fazer com um comando só: digite echo 'MAKEOPTS="-j4"' >> /etc/portage/make.conf e aperte [[Enter]].

O número é o que vem depois do -j. Uma linha que começa com # é só um comentário, e não conta. E pedir mais compilações do que você tem núcleos não adianta: vale sempre o menor dos dois números.

A {{table}} mostra alguns casos.

Table: Quantas compilações rodam ao mesmo tempo

| A linha no make.conf | Núcleos | Compilações ao mesmo tempo |
| --- | --- | --- |
| nenhuma | qualquer | 1 |
| `MAKEOPTS="-j4"` | 8 | 4 |
| `MAKEOPTS="-j16"` | 4 | 4 |
| `MAKEOPTS="-j"` | qualquer | 1 |
| `MAKEOPTS="-j0"` | qualquer | 1 |

Um -j sem número é como não ter a linha, e um número menor que 1 vira 1. Se houver mais de uma linha MAKEOPTS, vale a última.

Para ter uma ideia do que isso muda: a 2.000 MHz, o kernel leva pouco mais de 4 minutos com uma compilação de cada vez, e mais ou menos 1 minuto com quatro. O arquivo vai junto para o sistema instalado, então os programas que você colocar depois também são compilados com essa linha.

## Se algo der errado

> [!PROBLEM] As compilações demoram, mesmo em uma máquina forte.
> O make.conf da base não tem a linha MAKEOPTS, então só uma compilação roda de cada vez. Coloque a linha, como mostra a {{table:-1}}.

> [!PROBLEM] A sua linha MAKEOPTS não faz diferença.
> Ela começa com #, e por isso virou comentário, ou falta o número depois do -j. Tire o # do começo da linha e escreva o número.

> [!PROBLEM] O nano diz "<nome> é um diretório".
> O nome que você digitou é o de uma pasta. Digite o nome do arquivo inteiro: /mnt/gentoo/etc/portage/make.conf.

> [!SEE] jsc:package_tree_and_world, jsc:building_from_source
