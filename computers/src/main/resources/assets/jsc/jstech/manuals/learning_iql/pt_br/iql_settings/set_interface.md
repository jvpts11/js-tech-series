---
section: iql_settings
order: 376
---
# SET INTERFACE, SET ROUTER, RENAME, PAUSE e RESUME

A Interface de Crafting é a peça do cabo que usa uma máquina para a rede: ela guarda os padrões da máquina e coloca os ingredientes lá dentro quando um craft precisa ([](jsc:crafting_interfaces)). Já o Roteador de Entrada de Crafting fica no cabo próprio de uma interface, encostado em uma face de entrada da máquina, e leva até ali o que aquela face aceita ([](jsc:input_routers_and_receiving_buses)).

Com estas instruções você muda o que mudaria na janela de qualquer um dos dois: os ajustes, o nome, e por qual roteador cada ingrediente passa. Elas servem para deixar várias máquinas iguais, ou para um job que, por exemplo, pausa uma máquina à noite.

1. Dê um nome à interface ou ao roteador na janela dele. É pelo nome que o IQL acha cada um, e tanto faz maiúscula ou minúscula.
2. Digite iql e a instrução em um prompt da rede. Se o nome tiver espaços, coloque entre aspas.
3. Leia a resposta: "Kiln A ajustado" quer dizer que a mudança foi feita.

A {{table}} mostra as instruções para interfaces e roteadores:

Table: As instruções para interfaces e roteadores

| Instrução | O que faz |
| --- | --- |
| `SET INTERFACE 'x' EXCLUSIVE ON` | A interface trabalha uma receita por vez. |
| `SET INTERFACE 'x' EXCLUSIVE OFF` | A interface pode trabalhar várias receitas ao mesmo tempo. |
| `SET INTERFACE 'x' MAX JOBS 4` | No máximo 4 jobs por vez, e nunca mais que 64. Com 0, ela pega quantos a máquina aceitar. |
| `SET INTERFACE 'x' MAX JOBS AUTO` | O mesmo que 0. |
| `SET INTERFACE 'x' ROUTE 'pattern' INPUT item TO ROUTER 'router'` | Manda aquele ingrediente do padrão pelo roteador que você escolher. |
| `SET INTERFACE 'x' ROUTE 'pattern' INPUT item AUTO` | Manda aquele ingrediente pelo roteador que tem ele no filtro, como era antes de você escolher. |
| `SET ROUTER 'x' setting` | Muda um Roteador de Entrada de Crafting, com os ajustes do SET BUS ([](jsc:set_bus)). |
| `PAUSE INTERFACE 'x'` | A interface não pega jobs novos. |
| `RESUME INTERFACE 'x'` | A interface pausada volta a trabalhar. |
| `RENAME INTERFACE 'x' TO 'new name'` | Dá um nome novo à interface. O RENAME ROUTER faz o mesmo com um roteador. |

O ajuste de que um roteador mais precisa é o filtro, que diz o que a face dele aceita: SET ROUTER 'North' FILTER ONLY gravel, coal.

A rede responde a cada instrução com uma destas mensagens:

Table: As respostas

| Resposta | O que significa |
| --- | --- |
| `<nome> ajustado` | A mudança foi salva. |
| `<antigo> agora se chama <novo>` | O nome mudou. |
| `nenhuma Interface de Crafting chamada <nome> nesta rede` | Nenhuma interface da rede tem esse nome. |
| `nenhum Roteador de Entrada de Crafting chamado <nome> nesta rede` | Nenhum roteador da rede tem esse nome. |
| `a interface <nome> não guarda nenhum padrão chamado <padrão>` | A interface não tem um padrão com esse nome. |
| `<entrada> não é uma entrada de <padrão>` | Escolha um dos ingredientes do padrão. |
| `nenhum roteador chamado <roteador> no cabo da interface <nome>` | O roteador não está no cabo dessa interface. |

## Se algo der errado

> [!PROBLEM] nenhuma Interface de Crafting chamada <nome> nesta rede
> Confira o nome na janela da interface. A rede só acha as interfaces que estão no cabo de crafting de um dos Computadores de Crafting dela, então esse cabo precisa chegar em um.

> [!PROBLEM] SET INTERFACE precisa do nome da interface, entre aspas quando tem espaços
> Escreva o nome da interface depois de INTERFACE.

> [!PROBLEM] SET ROUTER precisa do nome do roteador, entre aspas quando tem espaços
> Escreva o nome do roteador depois de ROUTER.

> [!PROBLEM] SET INTERFACE precisa de um ajuste: EXCLUSIVE, MAX JOBS ou ROUTE
> Coloque um desses três depois do nome.

> [!PROBLEM] uma interface não tem o ajuste <palavra>
> Use EXCLUSIVE, MAX JOBS ou ROUTE.

> [!PROBLEM] RENAME precisa de TO e do novo nome
> Escreva TO e o nome novo depois do nome antigo.

> [!PROBLEM] esperava o nome do padrão
> Escreva o nome do padrão depois de ROUTE.

> [!PROBLEM] esperava uma das entradas do padrão
> Escreva o id do ingrediente depois de INPUT.

> [!PROBLEM] esperava o nome do roteador
> Escreva o nome do roteador depois de TO ROUTER, ou use AUTO.

> [!SEE] jsc:crafting_interfaces, jsc:pattern_encoders, jsc:set_bus
