---
section: other_mods
order: 1
icon: minecraft:comparator
---
# Claims e permissões

## O que é

O modo como a série pergunta antes de uma máquina, um robô, um líquido, um projétil ou uma estrutura móvel mudar o mundo, e os nós de permissão que o dono de um servidor distribui. O FTB Chunks e o Open Parties and Claims dão os claims, e o LuckPerms e o FTB Ranks dão as permissões. Os quatro são opcionais.

Antes de agir, todo mod da série faz ao Core uma só pergunta: este ator pode fazer isto neste lugar? As ações são quebrar, colocar, usar, explodir, queimar, escorrer, entrar em e atirar. Toda proteção instalada responde: a proteção de spawn do jogo, o FTB Chunks, o Open Parties and Claims e qualquer uma que um mod registre.

## Para que serve

Manter o que é seu seu, num servidor com claims. Uma máquina, um robô ou uma estrutura móvel é pesada como o seu dono, esteja ele conectado ou não, nunca como um estranho. O trabalho do próprio mundo fica dentro do claim de onde vem. Os líquidos do Core perguntam antes de escorrer para um claim, os projéteis dele antes de acertar ali, os robôs antes de quebrar um bloco, e uma estrutura móvel que bate num claim quebra só o que o seu criador pode quebrar.

A {{table}} mostra o que cada mod de claims decide.

Table: O que cada mod de claims decide

| Mod | O que decide |
| --- | --- |
| FTB Chunks | Um jogador é perguntado como o FTB Chunks pergunta aos seus próprios jogadores. Uma máquina que age pelo seu dono segue o modo de edição ou de interação de blocos do time que reivindicou (os membros, os aliados também, ou todo mundo) e o bypass do dono. Uma explosão só vai onde o time deixa entrar explosões. O dano entre jogadores segue a configuração de PvP do time. |
| Open Parties and Claims | Quem o claim dá acesso ao chunk, um jogador ou o dono por quem uma máquina age, pode mudá-lo e usá-lo. O dano entre jogadores fica com a proteção própria dele. |

## Como conseguir

Instale o FTB Chunks ou o Open Parties and Claims para os claims, e o LuckPerms ou o FTB Ranks para as permissões. Sem um mod de claims, nada é reivindicado. Sem um mod de permissões, vale o nível de operador com que cada permissão foi declarada.

## Como usar

1. Confie em jogadores pelo nome. O dono de um bloco ou de uma entidade nomeia jogadores e dá a cada um um nível de confiança. Cada nível inclui os de cima na tabela.
2. Rode `/jstech dump permissions` como operador. Ele escreve a pasta `jstech-permissions` na pasta do jogo com dois arquivos: `nodes.md`, uma tabela com todos os nós, com quem os tem por padrão e o que cada um permite a um jogador, e `luckperms.txt`, os comandos de console que criam dois grupos do LuckPerms, `jstech-players` e `jstech-admins`, o segundo montado sobre o primeiro. Cole-os no console do servidor com o LuckPerms instalado.
3. Conceda ou negue um nó no LuckPerms ou no FTB Ranks. Um nó pode ser concedido numa dimensão ou num claim e não em outro: o mod de permissões recebe o contexto `jscore:dimension` e o contexto `jscore:claim`, que guarda o dono do claim, ou `none` fora de todo claim.
4. Quando o servidor guarda o registro de auditoria, leia-o com `/jstech audit`, ou `/jstech audit player <nome>` para um jogador, ou `/jstech audit at <posição>` para um lugar. Ele lista quem usou, mudou ou quebrou o que é de outro jogador.

A {{table}} mostra os níveis de confiança:

Table: Níveis de confiança

| Nível | O que o jogador pode fazer |
| --- | --- |
| Usar | Abri-lo, pôr coisas nele e tirá-las. |
| Usar e configurar | Usá-lo, e mudar as configurações dele, os lados dele e quem mais pode usá-lo. |
| Usar, configurar e quebrar | Usá-lo, configurá-lo e quebrá-lo. |

Os nós que você concede ou nega num mod de permissões são estes:

Table: Nós de permissão do J's Core

| Nó | Quem tem por padrão | O que permite a um jogador |
| --- | --- | --- |
| `jscore.owned.use_others` | Operadores de nível 2 | Usar o que é de outros jogadores, seja qual for o acesso. |
| `jscore.owned.open_others` | Operadores de nível 2 | Abrir as máquinas que são de outros jogadores. |
| `jscore.owned.set_up_others` | Operadores de nível 2 | Mudar como as máquinas de outros jogadores são configuradas. |
| `jscore.owned.break_others` | Operadores de nível 2 | Quebrar o que é de outros jogadores. |
| `jscore.config.edit` | Operadores de nível 2 | Mudar as configurações de um servidor pela tela de configurações. |
| `jscore.multiblock.build` | Todo jogador | Construir estruturas multibloco. |
| `jscore.limits.bypass` | Operadores de nível 2 | Passar dos limites de cada jogador: robôs, estruturas móveis, edições grandes. |
| `jscore.diagnostics.warnings` | Operadores de nível 2 | Ser avisado no chat quando uma parte da série trava ou se retarda. |
| `jscore.developer.tools` | Operadores de nível 2 | Usar as ferramentas de desenvolvedor que leem ou mudam o mundo, enquanto o modo de desenvolvedor do servidor está ligado. |
| `<mod>.command.<nome>` | Operadores de nível 3 | Rodar o comando `/jstech <nome>` desse mod. |

Os mods feitos sobre o Core acrescentam nós próprios, e o dump lista todos.

## O que pode dar errado

> [!PROBLEM] Uma máquina não faz nada dentro de um claim.
> A máquina age como o seu dono, e o claim não deixa o dono entrar. Mude o modo de edição ou de interação de blocos do claim, ou faça o dono entrar no time que o reivindicou.

> [!PROBLEM] Um jogador é recusado com "Isto pertence a" e um nome.
> O bloco ou a entidade tem um dono que não confiou nesse jogador. Peça ao dono um nível de confiança, ou dê a um operador o nó `jscore.owned.use_others` ou `jscore.owned.break_others`.

> [!PROBLEM] Um nó não tem efeito.
> Sem um mod de permissões, só vale o nível de operador do nó. Com o LuckPerms, rode `/jstech dump permissions` e cole `luckperms.txt` no console, depois dê aos seus jogadores o grupo `jstech-players`.

> [!SEE] jscore:teams_and_quests, jscore:modpack_scripts
