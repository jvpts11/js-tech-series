---
section: launch_operations
order: 9
icon: jsspace:transfer_pump
covers: [jsspace:sphere_shell, jsspace:tank_leg, jsspace:transfer_pump, jsspace:vent_stack]
---
# Depósito de Propelente

## O que é

É uma esfera branca em cima de pernas, que guarda um dos dois propelentes do foguete. Você monta ela como um cubo de Casco da Esfera, com um número ímpar de blocos de lado, de três a nove, e o lado de fora todo fechado. Embaixo de cada canto vai uma coluna de Pernas do Tanque até o chão, as quatro da mesma altura. No meio do topo vai uma Chaminé de Respiro, e no chão, encostada numa das pernas, a Bomba de Transferência. Quando está tudo no lugar, o cubo aparece como uma esfera redonda de verdade.

## Para que serve

Para guardar oxigênio líquido ou metano líquido, que depois vai por canos até a porta de serviço da [base de lançamento](jsspace:launch_pad). Cabe nela o mesmo que caberia numa bola da largura do cubo. O depósito de oxigênio tem um uso extra: clique na bomba com uma Garrafa de Oxigênio e ela enche.

Table: Quanto cabe num depósito

| Lado do cubo | Quanto cabe |
| --- | --- |
| 3 blocos | 14.137 mB |
| 5 blocos | 65.450 mB |
| 7 blocos | 179.594 mB |
| 9 blocos | 381.704 mB |

Só para ter uma ideia, o primeiro foguete da [página do hangar](jsspace:hangar) leva uns 76.000 mB de oxigênio líquido e 57.000 de metano líquido.

## Como conseguir

No menu criativo, aba J's Space. Nesta versão nenhuma máquina da série faz os dois líquidos, então eles também vêm do criativo: pegue o Balde de Oxigênio Líquido e o Balde de Metano Líquido na aba J's Tech, esvazie os dois em tanques de qualquer mod que aceite balde, e leve de lá até a bomba com um cano.

## Como usar

```multiblock
id: jsspace:propellant_depot
caption: O Depósito de Propelente, pronto, no maior tamanho
height: 120
```

1. Monte o cubo de Casco da Esfera, as quatro pernas, a chaminé e a bomba. O [Projetor de Estruturas](jscore:structure_projector) mostra o maior de todos, de nove blocos em cima de pernas de dois, e um [Construtor de Multiblocos](jscore:multiblock_builder) usado nele monta para você. Os outros tamanhos são na mão.
2. A bomba procura o depósito dela a cada dois segundos, e forma ele quando está completo.
3. Leve um dos líquidos até a bomba com o Cano com Camisa de Vácuo, porque o Cano de Cobre racha com líquidos tão frios ([canos básicos](jscore:basic_pipes)). Os motores queimam os dois, então você vai precisar de um depósito para cada.
4. Se o líquido vem de outro tanque, deixe a ponta do cano que encosta nesse tanque em Puxar, com a [Chave Inglesa Básica](jscore:basic_wrench), já que um tanque nunca passa líquido para outro sozinho.
5. Passe o mesmo tipo de cano da bomba até a Porta de Serviço da Base. Essa parte não precisa de chave: a porta puxa o que falta.

## O que pode dar errado

> [!PROBLEM] O depósito não se forma.
> Confira estas coisas: o lado do cubo é ímpar, de três a nove; não falta nenhum bloco por fora; as pernas têm a mesma altura e chegam ao chão; a chaminé está bem no meio do topo; e a bomba encosta numa perna.

> [!CAUTION]
> Se o depósito se desmanchar, todo o líquido evapora, e a bomba fica vazia.

> [!PROBLEM] A bomba não aceita líquido.
> Ela só aceita oxigênio líquido ou metano líquido, um de cada vez, e só com o depósito formado. Balde também não funciona nela, tem que ser por cano.

> [!PROBLEM] O líquido não vai do tanque para a bomba.
> Ou a ponta do cano no tanque não está em Puxar, ou o cano é de cobre e já rachou.
