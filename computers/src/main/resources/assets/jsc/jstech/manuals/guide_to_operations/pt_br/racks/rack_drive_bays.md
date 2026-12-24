---
section: racks
order: 56
---
# Baias de disco e troca a quente

Os discos que guardam os seus itens ficam nas baias de disco, na frente do rack. Cada baia leva um disco, e você pode tirar e colocar discos com a máquina ligada. O nome disso é troca a quente.

> [!DEFINE] Troca a quente
> Tirar ou colocar uma peça numa máquina sem precisar desligar ela.

Você enche as baias pela tela do rack ([](jsc:server_racks)). As baias de uma máquina são os slots da frente das fileiras dela, até quantas o chassi tiver ([](jsc:server_types)). Dá para colocar e tirar discos com a máquina rodando, e o espaço passa a contar para a rede na hora, contanto que o servidor esteja ligado e o rack esteja na rede.

Uma baia só aceita disco da era do rack ou de uma mais antiga, como os slots de disco de um computador ([](jsc:disks)). Passe o mouse numa baia vazia e ela diz o que é: "Baia de disco - troque um disco a quente aqui", ou "Slot de membro do array" e o modo do array, quando os discos do servidor formam um.

## Os discos de um servidor vão com ele

Quando você tira um servidor do rack, os discos das baias dele vão para dentro do item, com tudo o que tem neles, e a dica do item diz quantos são. Coloque o servidor de novo, em qualquer rack ou num Tanque de Imersão ([](jsc:immersion_tank)), e eles voltam para as baias. Se você quebrar o rack, os servidores caem com os discos dentro.

Também dá para colocar e tirar os discos com o servidor na mão. A tela de montagem dele ([](jsc:assembly_screen)) mostra as baias na frente, antes da parede de ventoinhas: cinco por coluna, e duas colunas num servidor de 2U. O número em UNIDADES diz quantos discos tem nelas.

Já os discos de uma Gaveta de Discos são da gaveta, e não do servidor de cima, então eles ficam no rack ([](jsc:rack_equipment)).

## Tirando um disco

Os discos podem se juntar num volume só, o que se chama RAID. Dependendo do modo, um array RAID continua funcionando mesmo quando um disco se perde ([](jsc:raid_arrays)).

> [!DEFINE] RAID
> Um jeito de juntar vários discos num volume só, com ou sem uma cópia dos dados.

O que acontece quando você tira um disco depende da baia em que ele está ({{table}}).

Table: Tirando um disco

| Baia | O que acontece |
| --- | --- |
| Um disco independente | Ele sai com os itens que estão nele. |
| Um array RAID 0 | O array inteiro perde os itens. |
| Um array RAID 1 ou RAID 5 | O array continua funcionando, e um disco novo reconstrói o que faltou. |

Num array RAID 1 ou RAID 5, o que estava no disco que você tirou passa para os que ficaram, até onde couber. Por isso ele sai vazio, ou só com o que não coube.

Depois que você tira um disco independente ou de um array RAID 0, o índice da rede ainda lista o que estava nele, e fica desconfiado desse servidor até ler tudo de novo. Um servidor com o serviço Monitor de Integridade resolve isso sozinho ([](jsc:network_services)).

Para reconstruir um array RAID 1 ou RAID 5, basta colocar outro disco na baia vazia. A reconstrução começa sozinha e leva 20 ticks para cada 1.000 itens de capacidade do array, nunca menos de 40 ticks, que são 2 segundos, nem mais de 3 minutos. Enquanto isso o rack mostra RECONSTR. e uma porcentagem, e o array move itens um quarto mais devagar. Um array com um disco faltando aparece como DEGRADADO, e um que perdeu mais discos do que o modo dele aguenta aparece como COM FALHA.

## Se algo der errado

> [!PROBLEM] A baia recusa o item.
> Ela só aceita disco da era do rack ou de uma mais antiga. Segure o item sobre a baia para ler qual regra deixa ele de fora.

> [!PROBLEM] O array perdeu tudo.
> Um array RAID 0 não guarda cópia, então perde tudo quando um disco se perde. Use RAID 1 ou RAID 5 para ter uma ([](jsc:raid_arrays)).

> [!PROBLEM] O array continua DEGRADADO mesmo com um disco novo.
> Ele ainda tem menos discos do que quando foi feito. Encha todas as baias que tinham um disco dele.

> [!SEE] jsc:server_types, jsc:raid_arrays, jsc:disks
