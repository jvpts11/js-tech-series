---
section: other_mods
order: 3
icon: minecraft:comparator
---
# Scripts para modpacks: KubeJS e CraftTweaker

## O que é

São as chamadas, os eventos e as funções de receita que o J's Core oferece para os scripts de um modpack. O KubeJS e o CraftTweaker são opcionais, e cada um tem o seu jeito de chegar nisso.

## Para que serve

Para ensinar um conhecimento a uma equipe, ler os marcos e os passos dela ([o que são](jscore:teams_and_quests)), reagir ao que acontece no mundo e criar ou mudar receitas das máquinas da série, tudo por script, sem precisar de um data pack. Esta página é para quem monta o modpack.

## Como conseguir

Instale o KubeJS, o CraftTweaker ou os dois. O Core carrega antes do KubeJS, então os bindings dele já existem até nos scripts de startup.

## Como usar

1. Coloque o script onde o mod dele procura: uma receita ou um evento do KubeJS em `kubejs/server_scripts`, um script do CraftTweaker em `scripts`, as duas pastas dentro da pasta do jogo. Depois de mudar alguma coisa, rode `/reload` e procure a receita no seu visualizador de receitas.
2. No KubeJS, chame o Core como `JsCore`, de qualquer script. Os eventos dele ficam em `JsCoreEvents`, nos scripts de servidor.
3. No CraftTweaker, importe `mods.jscore.Core` para ter as mesmas chamadas do `JsCore`, e `mods.jscore.Processing` para as receitas. Os eventos são os tipos de `mods.jscore.event`.
4. Para criar uma receita numa máquina de processamento de qualquer mod, use o id do tipo da máquina: no KubeJS ele é uma função, e no CraftTweaker é o primeiro argumento de `Processing.addRecipe`.
5. O que uma receita pode ter além disso (matéria em outros estados, subprodutos, a temperatura e a pressão em que ela funciona) você escreve como no arquivo da receita, com `event.custom` no KubeJS ou `addJsonRecipe` no CraftTweaker. No CraftTweaker, `remove` e `removeByName` tiram receitas do mesmo tipo.

Uma receita no KubeJS, tirada do exemplo do próprio Core:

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

No KubeJS, a receita leva primeiro o que ela faz, depois o que ela gasta, e o resto vai pelo nome: `ticks`, `energyPerTick` (ou `energy`), `fluidOutputs`, `fluidInputs`, `catalysts` e `knowledge`. No CraftTweaker, `Processing.addRecipe` leva o tipo, um nome, o que a receita faz, o que ela gasta, e depois os ticks, a energia por tick e o conhecimento, que são opcionais. Toda receita precisa gastar alguma coisa e fazer alguma coisa, em um tick ou mais. A energia pode ser zero.

Um evento no KubeJS:

```js
JsCoreEvents.knowledgeGained(event => {
  if (event.learnt && event.knowledge == 'mymod:fusion') console.info('Fusion is known to ' + event.team)
})
JsCoreEvents.dimensionHazard(event => { if (event.player.creative) event.cancel() })
```

A mesma coisa no CraftTweaker:

```zenscript
events.register<mods.jscore.event.KnowledgeGained>(event => {
    if (event.learnt) println("The team " + event.team + " knows " + event.knowledge);
});
```

A {{table}} mostra até onde um script chega no Core:

Table: O que um script alcança no Core

| Chamada | O que ela dá |
| --- | --- |
| `teamOf` | A equipe de um jogador, ou a dele mesmo, se ele não está em nenhuma. |
| `knowledge`, `knows`, `share` | Os ids dos conhecimentos que existem, se uma equipe sabe um deles, e quanto dele ela sabe. |
| `grant`, `forget` | Faz uma equipe aprender uma parte de um conhecimento, ou ele inteiro, se você não disser quanto, ou esquecer. |
| `milestones`, `reached`, `reach` | Os marcos que existem, se uma equipe já passou por um, e faz ela passar. |
| `axes`, `steps`, `step`, `reachStep` | Os eixos de progressão, os passos de um deles, o passo em que uma equipe está, e faz ela chegar em um. |
| `materials`, `material`, `unified` | Os materiais, o item de um material numa forma, e o id do item que vale por outro nas receitas e nos drops. |
| `properties`, `property` | As propriedades dos materiais, e o valor de uma delas num material, em texto JSON. |
| `dataKinds`, `dataIds`, `data`, `dataMaps`, `dataMap` | Todos os tipos de dado que os registros do Core leem, e os data maps de todos os mods, em texto JSON. |

Um script também pode responder a estes eventos:

Table: Os eventos do J's Core

| Evento | Quando dispara |
| --- | --- |
| `knowledgeGained` | Uma equipe aprende mais de um conhecimento. |
| `milestoneReached` | Uma equipe passa por um marco. |
| `teamStepReached`, `playerStepReached` | Uma equipe, ou um jogador, chega num passo de um eixo. |
| `roomFormed`, `roomChanged`, `roomFilled`, `roomLeaking`, `roomRemoved` | Uma sala selada se forma, muda, enche, vaza ou deixa de existir. |
| `structureCollided`, `structureParted`, `structureDocked`, `structureUndocked` | Uma estrutura móvel bate, se parte, acopla ou desacopla. |
| `dimensionHazard` | Um perigo da dimensão vai atingir um jogador. O script pode cancelar para poupar ele. |
| `networkJoined`, `networkLeft` | Uma máquina entra numa rede de dados ou sai dela. |
| `operationCreated`, `operationStarted`, `operationCompleted`, `operationFailed`, `operationDiscarded` | Uma Operação muda de estado. |

Um evento só chega se tiver um script esperando por ele. E, num editor que lê tipagens, os bindings e os eventos do Core se completam enquanto você digita.

## O que pode dar errado

> [!PROBLEM] O script diz que aquele tipo de máquina de processamento não existe.
> Nenhum mod criou um tipo com esse id. A mensagem do CraftTweaker lista os que existem: escreva igual.

> [!PROBLEM] O CraftTweaker recusa uma receita.
> Ela precisa gastar alguma coisa e fazer alguma coisa, em um tick ou mais. A energia pode ser zero. Corrija as listas e os números.

> [!PROBLEM] Uma função de `JsCoreEvents` nunca roda.
> Esses eventos só são ouvidos nos scripts de servidor. Coloque a função num script de `server_scripts`, e não num de startup ou de cliente.

> [!SEE] jscore:teams_and_quests, jscore:claims_and_permissions
