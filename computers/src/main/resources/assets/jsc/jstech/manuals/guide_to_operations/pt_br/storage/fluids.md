---
section: storage
order: 122
icon: minecraft:water_bucket
---
# Fluidos e produtos químicos

A rede não guarda só itens, ela guarda fluidos também, e do mesmo jeito: como dados. A diferença é que eles são contados em milibaldes (mB). Um balde tem 1.000 milibaldes, então um balde cheio ocupa exatamente o mesmo espaço que um item ([](jsc:items_as_data)).

> [!DEFINE] Milibalde (mB)
> A milésima parte de um balde. É nisso que fluidos e produtos químicos são contados, e cada um ocupa a milésima parte do espaço de um item.

Se você já tem um tanque, de qualquer mod, um Barramento de Armazenamento Externo encostado nele faz a rede usar o fluido de lá como armazenamento, igual a um baú de itens ([](jsc:external_storage_bus)). Um Barramento de Importação e um de Exportação levam fluido de um tanque para a rede e da rede para um tanque, sozinhos ([](jsc:buses)). Para o resto, a rede precisa de discos com espaço, que são os mesmos em que os itens ficam ([](jsc:storage_servers)).

Também dá para colocar e tirar fluido na mão, com um balde ou com um tanque em forma de item, e cada um se comporta de um jeito.

A {{table}} mostra como a rede trata cada recipiente.

Table: Os recipientes e a rede

| Recipiente | O que acontece |
| --- | --- |
| Balde | Entrega os 1.000 mB de uma vez, ou nada. Você recebe o balde vazio de volta. |
| Tanque em forma de item | Entrega o que couber, até o limite que o próprio item permite de cada vez. Você recebe o tanque de volta. |

Para tirar é parecido: um balde só é enchido se a rede tiver um balde inteiro daquele fluido. E o fluido que não couber na rede continua no recipiente.

As duas coisas são feitas no programa Rede ([](jsc:network_interactor)):

1. Para guardar, pegue o balde ou o tanque cheio com o cursor e clique com ele na grade de itens. O fluido entra, e o recipiente vazio volta para você.
2. Para tirar, pegue um balde ou um tanque vazio com o cursor e clique com o botão direito no fluido, na grade.

Só tome cuidado com o shift-clique: se você der um num balde do seu inventário, a rede guarda o balde inteiro, como um item com o fluido dentro, e não o fluido.

## Gases

Os gases do J's Core, como o cloro de uma Célula Eletrolítica ou o nitrogênio de uma Unidade de Separação de Ar, são guardados do mesmo jeito, em milibaldes. Para carregar um deles na mão existe o Cilindro de Gás ([](jscore:gas_cylinder)): coloque um cheio na rede e o gás entra. O cilindro cheio também serve para dizer qual gás você quer, no filtro de um barramento ou numa célula do Estúdio de Patterns, assim como um balde serve para dizer qual fluido.

## Produtos químicos

> [!DEFINE] Produto químico
> Uma substância que um mod como o Mekanism guarda em tanques próprios.

> [!DEFINE] Ponte
> A parte deste mod que ensina a rede a ler os tanques de um mod de química.

Os produtos químicos também ocupam espaço em milibaldes, como um fluido. Para isso você precisa do Mekanism instalado: com ele, a rede passa a ler os tanques químicos dele ([](jsc:mekanism)).

## Se algo der errado

> [!PROBLEM] O fluido não entra.
> A rede está sem espaço, ou com menos espaço do que um balde inteiro. Coloque mais discos ou servidores ([](jsc:storage_trouble)).

> [!PROBLEM] Nenhum produto químico aparece no armazenamento da rede.
> Instale o Mekanism. É só por ele que a rede lê produtos químicos.

> [!PROBLEM] Um balde de água foi guardado como balde, e não como água.
> Foi por causa do shift-clique, que guarda a pilha inteira como item. Tire o balde de volta, pegue ele com o cursor e clique na grade.

> [!SEE] jsc:items_as_data, jsc:external_storage_bus, jsc:mekanism
