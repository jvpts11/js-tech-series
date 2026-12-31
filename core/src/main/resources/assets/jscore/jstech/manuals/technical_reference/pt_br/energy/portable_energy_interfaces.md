---
section: energy
order: 8
icon: minecraft:redstone
covers_family: jscore:portable_energy_interfaces
---
# Interfaces de Energia Portáteis

## O que é

São dois blocos que passam energia para o que se move: a Interface JE Portátil e a Interface FE Portátil. Elas só existem com o Create instalado.

> [!DEFINE] Contraption
> Blocos que um rolamento, um pistão, uma polia ou um trem do Create leva embora e depois coloca de volta no lugar.

## Para que serve

Para carregar as baterias de uma contraption quando ela para, ou trazer para casa a energia que um gerador fez a bordo. Elas fazem com a energia o que as interfaces portáteis do próprio Create fazem com itens e líquidos.

## Como conseguir

Cada uma é feita de cobre, ferro, carcaça de andesito do Create e um [Cabo de Cobre Isolado](jscore:insulated_copper_cable), e a de FE leva redstone também. Com o J's Computers instalado, elas usam o fio de cobre e o motor elétrico dele no lugar. O visualizador de receitas mostra qual vale para você.

## Como usar

1. Coloque uma no chão e outra na contraption, com as faces se olhando quando ela para, a um ou dois blocos uma da outra. Duas do mesmo tipo se acoplam: as faces saem e se encontram.
2. Ligue cada uma ao lado dela pelas costas. A de J's Energy precisa de um cabo ali, mesmo com a bateria a um bloco de distância. A de FE aceita um cabo, ou a própria bateria ou máquina encostada.
3. Se você não mexer em nada, a que está parada dá energia para a que está sendo carregada. Para mudar isso, clique nela com a mão vazia: ela passa a sempre dar, a sempre receber, ou volta a decidir sozinha.
4. Com o mod Jade instalado, olhe para uma delas para ver se está acoplada e quanto está passando. Sem ele, dá para saber pelas faces, que saem e se encontram.

Table: O que cada uma passa

| Bloco | O máximo que ela passa |
| --- | --- |
| Interface FE Portátil | 100.000 FE por tick |
| Interface JE Portátil | O mesmo que um [Conversor FE](jscore:fe_converters) da classe dela |

A Interface JE Portátil pega a classe de tensão da linha que chega nas costas dela, e fica com a cor dessa classe. Duas de classes diferentes não se acoplam.

## O que pode dar errado

> [!PROBLEM] Elas estão de frente uma para a outra e não se acoplam.
> Estão a mais de dois blocos, uma não está bem de frente para a outra, uma é de FE e a outra de J's Energy, ou as linhas delas são de classes diferentes.

> [!PROBLEM] Elas se acoplam e não passa nada.
> As duas estão para dar, ou as duas para receber: clique numa delas com a mão vazia até ela dizer que decide sozinha. Ou uma bateria de J's Energy está encostada direto na interface: ponha um cabo entre as duas.

> [!SEE] jscore:create_and_sable, jscore:fe_converters
