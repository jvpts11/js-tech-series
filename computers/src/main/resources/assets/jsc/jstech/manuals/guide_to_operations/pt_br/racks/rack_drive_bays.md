---
section: racks
order: 56
---
# Baias de unidades e troca a quente

Uma baia de unidades guarda um disco. Você pode retirar o disco da baia e colocá-lo de volta enquanto a máquina está ligada, o que se chama troca a quente.

> [!DEFINE] Troca a quente
> Retirar uma peça de uma máquina, ou colocar uma, enquanto a máquina continua ligada.

As unidades de um servidor vão com ele. Quando você retira um servidor de um rack, as unidades das baias dele vão para dentro do item, e a dica do item diz quantas são. Monte-o de novo, em qualquer rack ou num tanque de imersão ([](jsc:immersion_tank)), e elas voltam para as baias dele. Um rack quebrado larga os servidores com as unidades dentro.

Você também pode pôr ou tirar as unidades de um servidor com ele na mão. A tela de montagem dele ([](jsc:assembly_screen)) mostra as baias de unidades na frente, antes da parede de ventoinhas: cinco por coluna, duas colunas num servidor de 2U. A leitura UNIDADES conta as unidades que há nelas.

As unidades de uma Gaveta de Discos pertencem à gaveta, não ao servidor de cima, e ficam no rack.

Uma baia de unidades aceita apenas um disco da era do rack ou de uma anterior, como os compartimentos de disco de um computador ([](jsc:disks)).

Você preenche as baias na tela do rack ([](jsc:server_racks)). Os slots da frente das fileiras de uma máquina são as baias dela, abertas até onde o chassi dela fornece cabeamento a elas. Ponha um disco num deles, ou tire um, enquanto a máquina roda. Passe o ponteiro sobre uma baia vazia e ela diz o que é: "Compartimento de disco - troque um disco a quente aqui", ou "Slot de membro do array" e o modo do array quando os discos do servidor formam um array.

As unidades podem se juntar em um único volume, chamado RAID. Dependendo do modo, um array RAID continua funcionando quando uma unidade se perde ([](jsc:raid_arrays)).

> [!DEFINE] RAID
> Uma forma de juntar várias unidades em um único volume, com ou sem uma cópia dos dados.

O que acontece quando você retira uma unidade depende da baia em que ela está ({{table}}).

Table: Retirando uma unidade

| Baia | O que acontece |
| --- | --- |
| Uma unidade independente | Ela sai com os itens que estão nela. |
| Um array RAID 0 | O array inteiro perde seus itens. |
| Um array RAID 1 ou RAID 5 | O array continua funcionando enquanto uma unidade substituta o reconstrói. |

Em um array RAID 1 ou RAID 5, o conteúdo de uma unidade retirada passa para as unidades que permanecem, na medida em que elas têm espaço para isso.

Uma reconstrução leva 20 ticks para cada 1.000 itens de capacidade do array. Nunca leva menos de 40 ticks, que são 2 segundos, nem mais de 3 minutos. Enquanto roda, o rack mostra RECONSTR. e uma porcentagem. O rack também marca um array como DEGRADADO ou COM FALHA.

## Se algo der errado

> [!PROBLEM] A baia recusa o item.
> Uma baia de unidades aceita apenas um disco da era do rack ou de uma anterior. Segure o item sobre a baia para ler qual regra o deixa de fora.

> [!PROBLEM] O array perdeu tudo.
> Um array RAID 0 não guarda cópia, então perde tudo quando uma unidade é perdida. Use RAID 1 ou RAID 5 para ter uma cópia ([](jsc:raid_arrays)).

> [!SEE] jsc:server_types, jsc:disks
