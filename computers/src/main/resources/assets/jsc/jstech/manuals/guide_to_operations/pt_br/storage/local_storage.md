---
section: storage
order: 119
icon: jsc:disk_vaultis_trench_20m
---
# Armazenamento local

O armazenamento local é o espaço nos discos do próprio computador: itens, fluidos e arquivos que ficam só naquele computador, e não na rede. Basta colocar um disco nele para ter ([](jsc:disks)). E o que está num disco anda junto com o disco: você pode tirar ele de um computador e levar para outra máquina, para um rack ou até para outra dimensão.

O conteúdo não fica dentro do item em si. O mundo guarda tudo o que está nos discos num lugar só, e cada disco leva apenas um número, que serve para achar a parte dele.

Os discos usam as mesmas medidas de tudo o que existe na rede: itens, fluidos e produtos químicos ([](jsc:items_as_data)). Assim que um disco guarda alguma coisa, a descrição dele ganha uma linha que começa com "Usado".

O armazenamento local funciona sem rede nenhuma. O computador mostra o espaço dele em slots de armazenamento, e o que está guardado você vê na aba Local do programa Rede dele, de onde também dá para passar itens para o seu inventário e do seu inventário para lá ([](jsc:network_interactor)).

> [!DEFINE] Slot de armazenamento
> A medida que o jogo usa para mostrar o espaço de um computador, 64 itens cada um. Não é um limite do que cabe no disco.

Table: Slots de armazenamento de cada computador

| Computador | Lugares para disco | Slots de armazenamento que ele mostra |
| --- | --- | --- |
| Computador Pessoal | 2 | até 18 |
| Computador Workstation | 4 | até 18 |
| Computador de Crafting | 2 | até 18 |
| Computador de Gerenciamento de Cluster | 2 | até 18 |
| Mainframe | 4 | até 27 |

> [!WARNING] Formatar um disco apaga tudo o que tem nele: os itens, os arquivos e os sistemas instalados. Tire antes o que você quer guardar.

Tirar um disco do computador não apaga nada, os dados continuam nele para a próxima máquina. Já na baia de um servidor, o que acontece com esses dados depende do modo RAID do array ([](jsc:raid_arrays)).

## Quem pode ler um disco

A rede não lê os discos de um computador se você não deixar, e só consegue ler os de um Computador Pessoal, de um Computador Workstation ou de um notebook. Os do Computador de Crafting, do Computador de Gerenciamento de Cluster e do Mainframe são só deles. Cada disco tem um compartilhamento público, que é a parte dele que a rede pode ler, medida em por mil, ou seja, em milésimos. Um disco novo é todo privado, então começa em 0 por mil.

> [!DEFINE] Por mil
> Partes de mil: 1.000 é o disco inteiro, e 100 é um décimo dele.

A {{table}} mostra o que cada valor significa.

Table: O compartilhamento público de um disco

| Valor, em por mil | O que a rede faz |
| --- | --- |
| `0` | Não lê nada desse disco. É assim que ele vem. |
| `500` | Lê metade do disco. A outra metade continua privada. |
| `1000` | Lê o disco inteiro. |

Você muda isso no programa Configurações, em Rede, na opção "Compartilhamento público do disco de sistema", que vale para o disco do sistema daquele computador ([](jsc:this_pc_and_desktop_tools)). Cada clique muda 5%, que são 50 por mil. Num prompt, o comando `config netshare 500` faz a mesma coisa e deixa em metade ([](jsc:shared_folders)).

Da parte pública a rede só tira itens, nunca coloca, e só recorre a ela depois dos servidores. Os itens que ficam nessa parte são escolhidos na hora em que você muda o valor. Se a rede levar alguns, os seus itens privados não entram no lugar deles: a parte pública só enche de novo com o que você colocar no disco depois. Já os discos de um servidor são sempre públicos por inteiro.

No Gerenciador de Rede ([](jsc:network_manager)), a linha de cada computador mostra essa divisão como "Privado". Então "Privado 90%" quer dizer que um décimo daquele disco é público.

## Se algo der errado

> [!PROBLEM] Os itens que você guardou num computador não aparecem na rede.
> Eles estão no armazenamento local, que é privado até você compartilhar. Aumente o compartilhamento público, ou mande os itens para a rede pelo programa Rede ([](jsc:network_interactor)).

> [!PROBLEM] O Gerenciador de Rede diz "Privado 100%" para o seu computador.
> O disco de sistema dele não está compartilhando nada. Aumente o compartilhamento público nas Configurações, em Rede.

> [!SEE] jsc:items_as_data, jsc:personal_computers, jsc:mainframes, jsc:disks
