---
section: other_mods
order: 1
icon: minecraft:comparator
---
# Claims e permissões

## O que é

Esta página é sobre quem pode usar as suas coisas, e quem pode mexer no seu terreno, num servidor com outros jogadores. Um claim é um pedaço de terra que uma equipe marca como dela, com um mod como o FTB Chunks ou o Open Parties and Claims. Já uma permissão é o que o dono do servidor deixa cada jogador fazer, com um mod como o LuckPerms ou o FTB Ranks. Os quatro são opcionais.

Antes de uma máquina, um robô, um líquido, um projétil ou uma estrutura móvel da série mudar o mundo, ela pergunta: este jogador pode fazer isto aqui? As ações são quebrar, colocar, usar, explodir, queimar, escorrer, entrar e atirar. Quem responde são todas as proteções instaladas: a proteção do spawn do jogo, o FTB Chunks, o Open Parties and Claims e qualquer outra que um mod traga.

## Para que serve

Para que o que é seu continue seu num servidor com claims. Uma máquina, um robô ou uma estrutura móvel vale como se fosse o dono dela, esteja ele online ou não, e nunca como um estranho. O que é do próprio mundo não sai do claim em que está. Os líquidos da série perguntam antes de escorrer para dentro de um claim, os projéteis antes de acertar ali, os robôs antes de quebrar um bloco, e uma estrutura móvel que bate num claim só quebra o que quem fez ela pode quebrar.

A {{table}} mostra o que cada mod de claims decide.

Table: O que cada mod de claims decide

| Mod | O que ele decide |
| --- | --- |
| FTB Chunks | O jogador passa pela mesma regra que o FTB Chunks usa com todo mundo. A máquina que age pelo dono segue o modo de editar ou de interagir com blocos da equipe do claim (só os membros, os aliados também, ou qualquer um) e o bypass do dono. Uma explosão só entra onde a equipe deixa. O dano entre jogadores segue o PvP da equipe. |
| Open Parties and Claims | Quem tem acesso ao chunk, seja o jogador ou o dono de uma máquina, pode mexer e usar. O dano entre jogadores fica com a proteção do próprio mod. |

## Como conseguir

O que você coloca já é seu, sem mod nenhum. Para os claims, instale o FTB Chunks ou o Open Parties and Claims, e para as permissões, o LuckPerms ou o FTB Ranks. Sem mod de claims, nenhum terreno tem dono. Sem mod de permissões, vale o nível de operador que cada permissão pede.

## Como usar

Se você é jogador, escolha quem pode usar uma máquina sua:

1. Abra a máquina e vá na aba Proteção.
2. Gire a chave ACESSO para uma das três posições (a {{table}}). Só o dono consegue girar.

Table: A chave ACESSO

| Posição | Quem pode usar a máquina |
| --- | --- |
| Só o dono | Só você. A máquina já vem assim quando você coloca. |
| A equipe do dono | Você e quem for da sua equipe ([](jscore:teams_and_quests)). |
| Todos | Qualquer jogador. |

Seja qual for a posição, só você muda as configurações da máquina e leva ela embora. Os operadores também podem, a não ser que um mod de permissões diga outra coisa.

Se você é dono do servidor, distribua as permissões:

1. Rode `/jstech dump permissions` como operador. Ele cria a pasta `jstech-permissions` na pasta do jogo, com dois arquivos: `nodes.md`, uma tabela com todos os nós, quem tem cada um por padrão e o que ele permite, e `luckperms.txt`, com os comandos que criam dois grupos no LuckPerms, `jstech-players` e `jstech-admins`, o segundo feito em cima do primeiro. Com o LuckPerms instalado, cole esses comandos no console do servidor.
2. Dê ou negue um nó no LuckPerms ou no FTB Ranks. Um nó pode valer numa dimensão ou num claim e não valer em outro: o mod de permissões recebe o contexto `jscore:dimension` e o contexto `jscore:claim`, que é o dono do claim, ou `none` fora de qualquer claim.
3. Para saber quem mexeu em quê, ligue "Manter o registro de auditoria", em Proteção, nas configurações do J's Core, porque ele vem desligado. Dali em diante, leia com `/jstech audit`, com `/jstech audit player <nome>` para um jogador, ou com `/jstech audit at <posição>` para um lugar. Ele mostra quem usou, mudou ou quebrou uma coisa que é de outro jogador.

Os nós que você dá ou nega num mod de permissões são estes:

Table: Nós de permissão do J's Core

| Nó | Quem tem por padrão | O que ele permite |
| --- | --- | --- |
| `jscore.owned.use_others` | Operadores de nível 2 | Usar as coisas de outros jogadores, seja qual for o acesso. |
| `jscore.owned.open_others` | Operadores de nível 2 | Abrir as máquinas de outros jogadores. |
| `jscore.owned.set_up_others` | Operadores de nível 2 | Mudar a configuração das máquinas de outros jogadores. |
| `jscore.owned.break_others` | Operadores de nível 2 | Quebrar as coisas de outros jogadores. |
| `jscore.config.edit` | Operadores de nível 2 | Mudar as configurações do servidor pela tela de configurações. |
| `jscore.multiblock.build` | Todos os jogadores | Construir multiblocos. |
| `jscore.limits.bypass` | Operadores de nível 2 | Passar dos limites de cada jogador: robôs, estruturas móveis, edições grandes. |
| `jscore.diagnostics.warnings` | Operadores de nível 2 | Receber um aviso no chat quando uma parte da série trava ou fica mais lenta de propósito. |
| `jscore.developer.tools` | Operadores de nível 2 | Usar as ferramentas de desenvolvedor que leem ou mudam o mundo, com o modo de desenvolvedor do servidor ligado. |
| `<mod>.command.<nome>` | Operadores de nível 3 | Rodar o comando `/jstech <nome>` daquele mod. |

Os mods feitos em cima do Core têm os nós deles, e o dump lista todos.

## O que pode dar errado

> [!PROBLEM] A máquina não faz nada dentro de um claim.
> Ela age como o dono dela, e o claim não deixa esse dono mexer ali. Mude o modo de editar ou de interagir com blocos do claim, ou coloque o dono na equipe.

> [!PROBLEM] Um jogador vê "Isto pertence a" e um nome.
> Aquilo tem dono, e a chave ACESSO não deixa esse jogador usar. Peça para o dono girar a chave, ou dê a um operador o nó `jscore.owned.use_others` ou `jscore.owned.break_others`.

> [!PROBLEM] As máquinas de quem saiu do servidor continuam trancadas.
> Um operador ainda pode abrir, configurar e quebrar todas elas.

> [!PROBLEM] Um nó não faz efeito.
> Sem um mod de permissões, só conta o nível de operador do nó. Com o LuckPerms, rode `/jstech dump permissions`, cole o `luckperms.txt` no console e coloque os seus jogadores no grupo `jstech-players`.

> [!SEE] jscore:teams_and_quests, jscore:modpack_scripts
