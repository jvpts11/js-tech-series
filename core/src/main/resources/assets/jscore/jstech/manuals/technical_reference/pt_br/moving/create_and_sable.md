---
section: moving
order: 21
icon: minecraft:piston
---
# Create e Sable

## O que é

Como as estruturas móveis do J's Core, e os blocos dos mods feitos sobre ele, encontram as contraptions do Create e as naves do Sable, o mod com que o Create Aeronautics faz voar as suas naves. Os dois mods são opcionais.

## Para que serve

Usar uma máquina da série enquanto ela é carregada, e impedir que uma estrutura móvel atravesse uma contraption ou uma nave.

## Como conseguir

Instale o Create, o Sable ou os dois. A série só trabalha com eles nas versões com que é testada.

Table: As versões com que a série trabalha

| Mod | Versões |
| --- | --- |
| Create | de 6.0.10 até 6.1, sem incluir 6.1 |
| Sable | de 2.0.6 até 2.1, sem incluir 2.1 |

## Como usar

1. Monte uma contraption com blocos do J's Core, do J's Industrial ou do J's Space e a inicie como qualquer outra. Os blocos dela viajam funcionando, como se não fossem carregados: uma máquina continua o seu trabalho, uma rede a bordo funciona pelos seus próprios cabos e pela sua energia, e o Wi-Fi alcança a partir de onde a contraption está agora.
2. Assente a contraption. Cada bloco desce exatamente onde, e como, o Create assenta os seus. Uma contraption que sai do nível sem ser assentada leva os seus blocos com ela, e eles voltam onde ela voltar.
3. Deixe uma estrutura móvel encontrar uma contraption. Ela a trata como um obstáculo que se move, e pode pousar numa que gira num rolamento e viajar nela.
4. Com o Sable instalado, uma estrutura móvel encontra uma nave do mesmo jeito, tão depressa quanto a nave voa. Um lugar a bordo de uma nave é perguntado ao mundo onde a nave o tem.

O Create não move nenhum bloco que uma estrutura móvel guarda, então um rolamento ou o montador de uma nave nunca tira um dela. Uma estrutura móvel nunca é feita de blocos de uma nave.

Uma contraption que cai muito abaixo do bloco mais baixo da sua dimensão some com tudo o que carrega.

## O que pode dar errado

> [!PROBLEM] Os blocos da série não viajam numa contraption, ou uma estrutura móvel ignora uma nave.
> Confira a versão do Create ou do Sable. Em qualquer outra versão a série deixa desligado o seu trabalho com esse mod e escreve um aviso no log com o mod, a versão dele e as versões com que é testada. O jogo segue sem esse trabalho.

> [!PROBLEM] Uma estrutura móvel não entra no lugar por onde uma nave navega.
> Com um Sable de uma versão com que a série não é testada, a série não encontra nenhuma das naves dele nem toma nenhum dos blocos dele, e recusa os blocos da grade padrão das parcelas do Sable. Instale um Sable de uma das versões acima.

> [!SEE] jscore:physics_tool, jscore:vehicles
