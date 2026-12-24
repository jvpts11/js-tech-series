---
section: other_mods
order: 2
icon: minecraft:comparator
---
# FTB Teams e FTB Quests

## O que é

Esta página explica como a série sabe quem é da sua equipe, e quais são os três tipos de tarefa que ela coloca no FTB Quests. Os dois mods são opcionais.

## Para que serve

O que uma equipe sabe, os marcos por que ela passa e os passos que ela sobe num eixo de progressão ficam guardados para a equipe inteira, e não para um jogador só. Com o FTB Teams, o seu grupo é essa equipe. Com o FTB Quests, uma quest pode pedir qualquer uma dessas coisas.

> [!DEFINE] Conhecimento
> Uma coisa que a equipe aprende, de uma vez ou aos poucos, e que libera algo para ela: uma receita, uma máquina.

> [!DEFINE] Marco
> Uma coisa que a equipe faz pela primeira vez e o mundo guarda, como o primeiro pouso na Lua, no J's Space.

> [!DEFINE] Eixo de progressão
> Uma escada que a equipe vai subindo: as eras de hardware, a começar pela Vintage, ou os tiers industriais.

## Como conseguir

Instale o FTB Teams para as equipes e o FTB Quests para as tarefas. Sem o FTB Teams, o Core usa as equipes do próprio jogo, e quem não está em nenhuma conta como uma equipe de um só.

## Como usar

1. Entre num grupo ou numa equipe do servidor no FTB Teams. A série passa a contar você nessa equipe, com o mesmo nome que ela tem lá. Quem joga sozinho está na própria equipe, de um só.
2. Espere um instante depois que o servidor abre: até o FTB Teams ler as equipes dele, quem responde são as do jogo.
3. Se é você quem faz as quests, abra o FTB Quests no modo de edição, coloque uma tarefa numa quest e escolha um dos três tipos do Core: Conhecimento, Marco ou Passo num Eixo.
4. Preencha os campos como mostra a {{table}}.
5. Faça um teste: como operador, dê para a sua equipe o que a tarefa pede, com `/jstech knowledge <jogadores> grant <id>`, `/jstech milestone <jogadores> <id>` ou `/jstech progress <jogadores> <eixo> <passo>`, e veja a tarefa encher.
6. Continue jogando. Cada tarefa é conferida uma vez por segundo para todo jogador de uma equipe que está com a quest aberta, e de novo quando ele entra no jogo.

Table: As tarefas do J's Core

| Tarefa | Campo | Quando ela fica pronta |
| --- | --- | --- |
| `jscore:knowledge` | Conhecimento | Quando a equipe sabe aquele conhecimento, como `mymod:fusion`. O progresso é a porcentagem que ela já sabe, então o que é aprendido aos poucos enche a tarefa aos poucos. Só fica pronta quando a equipe sabe tudo. |
| `jscore:milestone` | Marco | Quando a equipe passa pelo marco. |
| `jscore:axis_step` | Eixo, Passo | Quando a equipe chega naquele passo do eixo, ou num mais à frente: a era de hardware `legacy`, um tier industrial, ou o de qualquer eixo que um mod tenha criado. |

Se a tarefa não tem título, ela aparece como "Saber" e o nome do conhecimento, "Alcançar" e o nome do marco, ou o eixo e o passo, como em "Era de hardware: Legacy".

## O que pode dar errado

> [!PROBLEM] Uma tarefa de quest nunca enche.
> Veja se o conhecimento, o marco, ou o eixo e o passo estão escritos com o id certo, e se a sua equipe é a que a quest acompanha. O comando `/jstech knowledge <jogadores>` mostra o que uma equipe sabe. A tarefa é conferida uma vez por segundo, então espere um pouquinho.

> [!PROBLEM] Um jogador aparece sozinho numa equipe, mesmo tendo entrado num grupo.
> O grupo é do FTB Teams. Veja se o FTB Teams está instalado no servidor, e se o jogador entrou no grupo com ele funcionando.

> [!SEE] jscore:claims_and_permissions, jscore:modpack_scripts
