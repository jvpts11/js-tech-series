---
section: other_mods
order: 3
icon: minecraft:comparator
---
# Scripts para modpacks: KubeJS e CraftTweaker

## O que é

As chamadas, os eventos e as funções de receita que o J's Core entrega aos scripts de um modpack. O KubeJS e o CraftTweaker são opcionais, e cada um tem a sua própria entrada.

## Para que serve

Ensinar um conhecimento a um time, ler os marcos e os passos dele, reagir ao que acontece no mundo, e acrescentar ou mudar as receitas das máquinas da série, por um script em vez de um data pack. Esta página é para quem faz o modpack.

## Como conseguir

Instale o KubeJS, o CraftTweaker ou os dois. O Core é criado antes do KubeJS, então os bindings dele já estão lá também nos scripts de startup.

## Como usar

1. No KubeJS, chame o Core como `JsCore`, de qualquer script. Escute os eventos dele como `JsCoreEvents`, nos scripts de servidor.
2. No CraftTweaker, importe `mods.jscore.Core` para as mesmas chamadas do `JsCore`, e `mods.jscore.Processing` para receitas. Os eventos são os tipos de `mods.jscore.event`.
3. Para acrescentar uma receita a uma máquina de processamento de qualquer mod, use o id do tipo da máquina: uma função sob esse id no KubeJS, ou o id do tipo como primeiro argumento de `Processing.addRecipe` no CraftTweaker.
4. O que uma receita pode ter além dessas chamadas (matéria de outros estados, subprodutos, a temperatura e a pressão entre as quais ela roda) se escreve como o arquivo da receita, com `event.custom` no KubeJS ou `addJsonRecipe` no CraftTweaker. O CraftTweaker tira receitas com `remove` e `removeByName` no mesmo tipo de receita.

Uma receita no KubeJS, como o próprio exemplo do Core a escreve:

```js
ServerEvents.recipes(event => {
  event.recipes.jsindustrial.macerating(['2x jscore:iron_dust'], ['#c:ores/iron']).ticks(200).energyPerTick(40)
  event.recipes.mymod.fusing(['mymod:alloy'], ['mymod:a', 'mymod:b']).knowledge('mymod:fusion')
})
```

Duas receitas no CraftTweaker:

```zenscript
import mods.jscore.Processing;
Processing.addRecipe("jsindustrial:macerating", "iron_dust", [<item:jscore:iron_dust> * 2],
    [<tag:items:c:ores/iron> * 1], 200, 40);
Processing.addRecipe("mymod:fusing", "alloy", [<item:mymod:alloy>], [<item:mymod:a>, <item:mymod:b>], 100, 20,
    "mymod:fusion");
```

No KubeJS, uma receita recebe o que faz, depois o que leva, depois o resto por nome: `ticks`, `energyPerTick` (ou `energy`), `fluidOutputs`, `fluidInputs`, `catalysts` e `knowledge`. No CraftTweaker, `Processing.addRecipe` recebe o tipo, um nome, o que faz, o que leva, depois os ticks, a energia por tick e o conhecimento, que você pode omitir. Uma receita precisa levar algo e fazer algo, ao longo de um tick ou mais, com nenhuma energia ou alguma.

Um evento no KubeJS:

```js
JsCoreEvents.knowledgeGained(event => {
  if (event.learnt && event.knowledge == 'mymod:fusion') console.info('Fusion is known to ' + event.team)
})
JsCoreEvents.dimensionHazard(event => { if (event.player.creative) event.cancel() })
```

O mesmo no CraftTweaker:

```zenscript
events.register<mods.jscore.event.KnowledgeGained>(event => {
    if (event.learnt) println("The team " + event.team + " knows " + event.knowledge);
});
```

A {{table}} mostra o que um script alcança do Core:

Table: O que um script alcança do Core

| Chamada | O que dá |
| --- | --- |
| `teamOf` | O time de um jogador: o próprio dele quando não está em nenhum. |
| `knowledge`, `knows`, `share` | Os ids dos conhecimentos que existem, se um time conhece um conhecimento, e quanto dele. |
| `grant`, `forget` | Faz um time conhecer uma parte de um conhecimento, ele inteiro se não for dito, ou esquecê-lo. |
| `milestones`, `reached`, `reach` | Os marcos que existem, se um time passou um, e faz um time passar um. |
| `axes`, `steps`, `step`, `reachStep` | Os eixos de progressão, os passos de um, o passo em que um time está, e faz um time alcançar um. |
| `materials`, `material`, `unified` | Os materiais, o item de um material numa forma, e o id do item que vale por outro em receitas e drops. |
| `properties`, `property` | As propriedades dos materiais, e o valor de uma para um material, como texto JSON. |
| `dataKinds`, `dataIds`, `data`, `dataMaps`, `dataMap` | Todo tipo de dado que os registros do Core leem e os data maps de todo mod, como texto JSON. |

Um script também pode responder a estes eventos:

Table: Os eventos do J's Core

| Evento | Dispara quando |
| --- | --- |
| `knowledgeGained` | Um time conhece mais de um conhecimento. |
| `milestoneReached` | Um time passa um marco. |
| `teamStepReached`, `playerStepReached` | Um time, ou um jogador, alcança um passo ao longo de um eixo. |
| `roomFormed`, `roomChanged`, `roomFilled`, `roomLeaking`, `roomRemoved` | Uma sala selada se forma, muda, enche, vaza ou some. |
| `structureCollided`, `structureParted`, `structureDocked`, `structureUndocked` | Uma estrutura móvel bate, se parte, acopla ou desacopla. |
| `dimensionHazard` | O perigo de uma dimensão está prestes a cair sobre um jogador. Um script o cancela para poupá-lo. |
| `networkJoined`, `networkLeft` | Uma máquina entra numa rede de dados ou sai dela. |
| `operationCreated`, `operationStarted`, `operationCompleted`, `operationFailed`, `operationDiscarded` | Uma Operation muda de estado. |

Um evento só é repassado enquanto algum script o escuta. Com um editor que lê tipagens, os bindings e os eventos do Core são completados enquanto você digita.

## O que pode dar errado

> [!PROBLEM] Um script diz que não há tipo de máquina de processamento.
> O id do tipo não é um que algum mod declarou. A mensagem do CraftTweaker lista os tipos que existem; escreva o id como ela o lista.

> [!PROBLEM] O CraftTweaker recusa uma receita.
> Ela precisa levar algo e fazer algo, ao longo de um tick ou mais, com nenhuma energia ou alguma. Corrija as listas e os números.

> [!PROBLEM] Um escutador de `JsCoreEvents` nunca roda.
> Os eventos são escutados nos scripts de servidor. Ponha o escutador num script de `server_scripts`, não num script de startup ou de cliente.

> [!SEE] jscore:teams_and_quests, jscore:claims_and_permissions
