---
section: autocrafting
order: 142
---
# Padrões

Um padrão é uma receita escrita para a rede, para ela conseguir fazer a coisa sem você. Existem três tipos, cada um para um trabalho, e cada um tem a própria aba no Estúdio de Patterns, que é onde você escreve eles ([](jsc:pattern_studio)).

Só que escrever não basta, o padrão precisa ser carregado para valer. O de crafting table vai para a ROM de uma Placa de Crafting ([](jsc:crafting_cards)), e os de máquina e de múltiplos estágios vão para uma Interface de Crafting ([](jsc:crafting_interfaces)). Até lá ele é só um arquivo, com .craft no fim do nome, em um disco ou em uma mídia.

## Padrões de crafting table

É a grade 3x3 que você já conhece, com nove células e um resultado. A grade tem que formar uma receita que funcione em uma crafting table do jogo, e o que a receita deixa vazio continua vazio. Se quiser, dê um nome ao padrão, de até 64 caracteres, e uma nota, de até 256. Sem nome, ele aparece com o nome do resultado.

Uma célula pode aceitar uma tag no lugar de um item exato, como "qualquer tábua". Aí, na hora de planejar o craft, a rede usa o item daquela tag que ela mais tem guardado, e se não tiver nenhum, volta para o item que você desenhou. Para escolher a tag, clique com o botão direito na célula, no Estúdio de Patterns, como diz a dica "Clique com o botão direito em uma célula: a tag que ela aceita".

Esse tipo de padrão só trabalha com itens. Fluidos e químicos entram nos padrões de máquina.

## Padrões de máquina

Um padrão de máquina diz o que entra em uma máquina e o que sai dela. Você preenche as entradas e as saídas, cada uma com a quantidade por execução, ou seja, por vez que a máquina trabalha. O padrão não diz qual é a máquina: ele roda onde estiver a Interface de Crafting que guarda ele.

A {{table}} mostra as partes de um padrão de máquina.

Table: As partes de um padrão de máquina

| Parte | O que vai nela |
| --- | --- |
| Entrada | Um item, um fluido ou um químico, com a quantidade gasta por execução (no mínimo 1). |
| Saída | Um item, um fluido ou um químico, com a quantidade que sai por execução e a chance, em porcentagem. A primeira saída é o que o padrão serve para fazer. |
| Tempo esgotado | Quanto tempo o craft espera quando nada se move na interface, em ticks (o normal é 200, que dá 10 segundos). |

A chance de uma saída vai de 1 a 100 por cento. Com 100, ela sempre sai. Com menos, é um subproduto, que pode sair ou não. No plano, a rede conta com a média do subproduto, mas ele nunca trava um craft: o que vale é a quantidade que sair de verdade quando a máquina trabalhar.

E se sair da máquina uma coisa que não está no padrão? É uma saída inesperada, vai para a rede, e nenhum craft falha por causa disso.

Uma entrada pode aparecer como estimada. Isso acontece quando a quantidade veio de uma receita que mede o gasto por tick, e não de quem escreveu o padrão. O Estúdio de Patterns mostra "por execução (estimado)" depois da quantidade, e a receita roda mesmo assim. Vale conferir com o que a máquina gasta de verdade e digitar o número certo.

Uma entrada também pode durar várias execuções. É o caso da ferramenta de uma receita, como a máscara de uma Estação de Litografia: um padrão feito a partir da receita deixa ela na máquina o tempo todo. Para marcar uma entrada assim, dê Shift-clique nela e preencha "Cada uma dura quantas execuções". Com 8, por exemplo, a célula mostra "/8" no canto de cima, à esquerda, no mesmo lugar em que uma saída mostra a chance. Daí em diante a entrada fica dentro da máquina, e a Interface de Crafting só coloca mais quando a máquina tem menos do que a quantidade, então a que você colocou à mão também serve. No plano, a rede conta uma a cada oito execuções, somando todas as etapas que usam ela.

> [!DEFINE] Entrada mantida
> Uma entrada de um padrão de máquina que dura várias execuções: a interface deixa ela na máquina e repõe quando acaba.

## Padrões de múltiplos estágios

Um padrão de múltiplos estágios é um pipeline: uma lista de estágios em ordem, em que cada estágio é um padrão de crafting table ou um padrão de máquina. O estágio 1 pega as entradas dele da rede. Cada estágio seguinte pega o que o anterior fez, e só começa quando o anterior termina.

> [!DEFINE] Pipeline
> Um padrão de múltiplos estágios: uma lista de estágios que a rede faz em ordem, um depois do outro.

Na maioria das vezes você nem precisa de um: com um padrão para cada passo, a rede já monta sozinha a sequência de receitas. O pipeline serve para quando você quer uma linha sempre na mesma ordem. E os estágios não precisam ser carregados à parte, porque o pipeline já leva as receitas deles. Carregue o pipeline na interface da máquina que faz os estágios de máquina dele: é essa interface que fica com todos eles, então todos têm que servir para essa mesma máquina. Se os passos pedem máquinas diferentes, escreva um padrão para cada máquina e deixe a rede juntar tudo.

Fluidos só funcionam dentro de estágios de máquina. Um pipeline não pode ter outro pipeline dentro, e cabem até 16 estágios nele.

Quem calcula quanto cada estágio precisa fazer é a rede, do último para o primeiro. Por exemplo, um estágio que faz um bloco de ferro precisa de nove lingotes do estágio anterior, e um estágio que faz um lingote precisa de nove pepitas.

## Pedir pelo nome do padrão

O nome também serve para pedir. No IQL, `CRAFT n PATTERN 'name'` pede o que o padrão com aquele nome faz, o que ajuda quando vários itens diferentes têm o mesmo id e você quer um deles em especial. Maiúsculas e minúsculas não fazem diferença. O pedido é recusado se nenhum padrão tiver esse nome, ou se padrões com o mesmo nome fizerem coisas diferentes ([](jsc:iql_craft)).

## Se algo der errado

> [!PROBLEM] O pipeline não tem estágios.
> Adicione um padrão de crafting table ou de máquina como estágio.

> [!PROBLEM] A tela diz "Um pipeline não pode conter outro pipeline".
> Coloque os estágios do pipeline de dentro direto no seu, um padrão de crafting table ou de máquina por vez.

> [!PROBLEM] A tela diz "Um pipeline tem no máximo 16 estágios".
> Remova um estágio antes de adicionar outro, ou divida o trabalho em dois padrões.

> [!SEE] jsc:pattern_studio, jsc:pattern_encoders, jsc:crafting_interfaces, jsc:fluids, jsc:when_a_craft_goes_wrong
