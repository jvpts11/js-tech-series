---
section: other_mods
order: 2
icon: minecraft:comparator
---
# FTB Teams e FTB Quests

## O que é

Como a série descobre quem é o seu time, e os três tipos de tarefa de quest que ela acrescenta ao FTB Quests. Os dois mods são opcionais.

## Para que serve

O que um time sabe, os marcos que ele passa e os passos que ele alcança ao longo de um eixo de progressão ficam guardados para o time, não para um só jogador. Com o FTB Teams, o seu grupo é esse time. Com o FTB Quests, uma quest pode pedir qualquer um deles.

## Como conseguir

Instale o FTB Teams para os times, e o FTB Quests para as tarefas. Sem o FTB Teams, o Core usa os times do próprio jogo, e um jogador sem time é um time de um só.

## Como usar

1. Entre num grupo ou num time de servidor no FTB Teams. Você está nesse time também para a série, e o nome dele é o que o FTB Teams lhe dá. Um jogador sozinho está no seu próprio time de um só.
2. Espere um instante depois de o servidor iniciar. Até o FTB Teams ler os seus times, respondem os times do próprio jogo.
3. No FTB Quests, acrescente uma tarefa a uma quest e escolha um dos três tipos que o Core acrescenta: Conhecimento, Marco ou Passo num Eixo.
4. Preencha os campos dela conforme a tabela.
5. Continue jogando. Cada tarefa é conferida uma vez por segundo para cada jogador de um time que tem a quest aberta, e de novo quando ele entra no jogo.

A {{table}} mostra as tarefas do J's Core.

Table: As tarefas do J's Core

| Tarefa | Campo | Está pronta quando |
| --- | --- | --- |
| `jscore:knowledge` | Conhecimento | O seu time conhece o conhecimento, como `mymod:fusion`. O progresso é quanto dele o time conhece, em porcentagem, então um conhecimento aprendido aos poucos enche a tarefa aos poucos. Só fica pronta quando o time o conhece inteiro. |
| `jscore:milestone` | Marco | O seu time passa o marco. |
| `jscore:axis_step` | Eixo, Passo | O seu time alcança o passo ao longo do eixo, ou um passo além: a era de hardware `legacy`, um tier industrial, qualquer eixo que um mod declare. |

Uma tarefa sem título próprio se chama "Saber" com o nome do conhecimento, "Alcançar" com o nome do marco, ou o eixo e o passo, como em "Era de hardware: Legacy".

## O que pode dar errado

> [!PROBLEM] Uma tarefa de quest nunca enche.
> Confira se o conhecimento, o marco, ou o eixo e o passo estão escritos como os seus ids, e se o seu time é o time que a quest acompanha. A tarefa é conferida uma vez por segundo, então dê um instante a ela.

> [!PROBLEM] Um jogador está num time de um só embora tenha entrado num grupo.
> O grupo pertence ao FTB Teams. Confira se o FTB Teams está instalado no servidor e se o jogador entrou enquanto ele estava rodando.

> [!SEE] jscore:claims_and_permissions, jscore:modpack_scripts
