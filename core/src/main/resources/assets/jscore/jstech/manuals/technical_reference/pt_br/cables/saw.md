---
section: cables
order: 16
icon: jscore:saw
covers: [jscore:saw, jscore:microblock]
---
# Serra e microblocos

## O que é

É a serra de todos os mods da série, uma lâmina de ferro num cabo de madeira, e o que ela corta são os microblocos: pedaços de qualquer bloco inteiro, de qualquer mod, que continuam com a cara do bloco de onde saíram.

![Serra](item:jscore:saw)

![Microbloco](item:jscore:microblock)

## Para que serve

Para construir com peças menores que um bloco e para dar acabamento nos cabos: várias peças, os cabos e o que estiver preso neles cabem todos no espaço de um bloco só. Com uma fachada, por exemplo, você esconde um cabo dentro da parede e ele continua funcionando.

A {{table}} mostra as peças:

Table: As peças

| Propriedade | Valor |
| --- | --- |
| Laje, painel, cobertura | Metade, um quarto e um oitavo de bloco encostado numa face, e as espessuras entre elas |
| Oca | Uma peça de face com um furo no meio, por onde o cabo continua ligado |
| Poste | Uma barra numa aresta do bloco, ou passando pelo meio dele |
| Canto | Um cubo num dos cantos do bloco |
| Fachada | Uma cobertura junto com um cabo: esconde o cabo que está atrás, e ele continua funcionando |

O corte é feito na grade da crafting table, só com a serra e um bloco ou peça. O lugar da serra em volta da peça é que decide o corte:

Table: O lugar da serra na grade

| Propriedade | Valor |
| --- | --- |
| Em cima da peça | Duas metades: um bloco dá duas lajes, uma laje dá dois painéis, um painel dá duas coberturas |
| Do lado dela | Corte atravessado: uma peça de face dá dois postes, e um poste dá dois cantos |
| Na diagonal dela | Furo no meio: uma peça de face dá a mesma peça oca |

## Como conseguir

A serra é um graveto e dois lingotes de ferro em fila na crafting table. Ela faz 512 cortes antes de gastar toda, e continua na grade depois de cada um.

```recipes
type: minecraft:crafting
making: jscore:saw
```

## Como usar

1. Para esconder um cabo: corte um bloco em duas lajes, uma laje em dois painéis e um painel em duas coberturas. Junte uma cobertura com um cabo qualquer na grade, que vira uma fachada, e coloque a fachada na face do cabo que você quer cobrir.
2. Coloque a peça na face de um bloco para ela ficar no espaço da frente. Se você clicar no lado de uma peça que já está lá, a nova entra no mesmo espaço.
3. O poste vai para a aresta mais perto de onde você clicou, ou para o meio, se você clicar perto do meio da face. O canto vai para o canto mais próximo.
4. Duas peças da mesma forma e do mesmo bloco, lado a lado na grade, viram uma só com a espessura das duas. Duas lajes viram o bloco de novo.
5. Quebre uma peça para tirar só ela, que volta para você. As outras ficam.

## O que pode dar errado

> [!PROBLEM] A peça não vai para o lugar.
> Já tem algo ali, ela bateria em outra peça ou num cabo, ou tem alguém parado no espaço. Num cabo, use uma cobertura, um painel ou uma peça oca.

> [!PROBLEM] O cabo parou de se ligar por uma face.
> Uma cobertura inteira fecha a face. Use ali uma peça oca ou uma fachada.

> [!PROBLEM] A serra não corta um bloco.
> Ela só corta bloco inteiro: escada e vidraça não vão, nem bloco que guarda alguma coisa, como um baú ou uma máquina. E na grade só podem estar a serra e a peça.

> [!SEE] jscore:cable_block
