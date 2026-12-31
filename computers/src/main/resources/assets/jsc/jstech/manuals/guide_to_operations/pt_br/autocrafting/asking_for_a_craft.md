---
section: autocrafting
order: 149
icon: jsc:crafting_computer
---
# Pedindo um craft

Depois que a rede aprendeu uma receita, você só precisa pedir o item, e ela faz o resto. Dá para pedir de qualquer computador da rede, no mesmo lugar que você já usa para todo o resto: na janela Rede ([](jsc:network_interactor)), no terminal do MC-NET, ou em IQL, a linguagem de consulta da rede, com CRAFT 512 piston ([](jsc:iql)).

A rede planeja o craft de baixo para cima: o que ela já tem, o que precisa fazer antes, em que ordem e em quais máquinas. Depois ela começa. As receitas de crafting table rodam no Computador de Crafting, com tantos estágios ao mesmo tempo quanto as threads dele permitirem, e as de máquina rodam nas Interfaces de Crafting, cada uma na sua máquina ([](jsc:crafting_computers)). Quando o craft termina, o item fica no armazenamento da rede, e você pede ele como qualquer outro.

Se quiser ver o plano inteiro antes de pedir, com cada passo e o que está faltando, use o Planejador de Crafting ([](jsc:craft_planner)).

## Na janela Rede

1. Abrir a janela Rede na área de trabalho do computador e ir para a aba Crafting. Ela lista tudo o que os padrões da rede sabem fazer.
2. Dar um clique duplo no item, ou selecionar ele e apertar Craftar nos detalhes, ou ainda apertar [[Ctrl+Shift+C]]. Isso abre a janelinha do craft, que já pede o plano na hora.
3. Digitar a quantidade, ou mudar pelos botões, de 1 a 99.999 itens.
4. Olhar o plano: o ingrediente em vermelho é o que a rede tem de menos, e uma linha embaixo diz como isso se resolve.
5. Apertar Craftar para fazer tudo, ou Parcial para fazer só o que dá agora.
6. Acompanhar na aba Operations, onde o craft aparece enquanto roda.

Table: As teclas da janelinha do craft

| Tecla | O que ela faz |
| --- | --- |
| `Enter` | Pede o craft inteiro, igual ao botão Craftar. |
| `Backspace` | Apaga o último número da quantidade. |
| `Escape` | Fecha a janelinha. |
| `Left` | Escolhe outra receita, quando o item tem mais de uma. |
| `Right` | Escolhe outra receita, quando o item tem mais de uma. |

Se vários padrões fazem o mesmo item, até três receitas aparecem lado a lado, com uma linha que diz qual é a diferença entre a que você escolheu e a outra. O computador lembra da sua escolha para cada item, então você só escolhe uma vez.

Table: Os textos da janelinha do craft

| O texto | O que ele diz |
| --- | --- |
| RECEITA | Quantos padrões fazem o item, quando tem mais de um. |
| PLANO - com, e uma receita | O plano, com a receita que você escolheu. |
| PLANO - matérias-primas | O plano, quando não há receita para escolher. |
| planejando | O plano está sendo calculado. |
| máx, e um número | O máximo que a rede consegue fazer agora, quando é menos do que você pediu. |
| EST, e os segundos | O tempo estimado do craft, em segundos. |
| EST com dois hífens | Ainda não tem estimativa. |
| Prio, e um nível | A prioridade do craft, que você muda nesse mesmo botão: BAIXA, MÉD-, MÉD, MÉD+ ou ALTA. O normal é MÉD ([](jsc:priorities)). |

## No terminal

A aba Craftar do terminal ([](jsc:mc_net)) lista o que está EM EXECUÇÃO e o que é RECÉM-FEITO, e diz "nada sendo feito" quando a rede está parada. Escolha um item ali para abrir o craft dele, que tem os botões CRAFT, PARCIAL e FECHAR. CRAFT faz tudo. PARCIAL faz só o que dá agora, e a tela mostra quanto é isso em "máx agora". O terminal só crafta com algum padrão carregado: sem nenhum, ele diz "nenhum padrão carregado" e manda você carregar um de uma mídia, em Padrões.

Table: As palavras de um craft terminado

| Palavra | O que ela quer dizer |
| --- | --- |
| concluído | O craft fez tudo o que foi pedido. |
| parcial | O craft fez só uma parte do que foi pedido. |
| bloqueado | Outra operação estava segurando o que o craft precisava, e ele cansou de esperar. |
| falhou | Não deu para fazer o craft. |
| descartado | O craft foi abandonado, que é o que acontece quando você cancela. |

## Pausando e cancelando um craft

Abra o craft na aba Operations da janela Rede. Pausar segura ele: nenhuma etapa nova começa e nenhuma máquina é abastecida, mas o que já está dentro das máquinas termina e conta. Retomar faz ele continuar. Já Cancelar acaba com o craft de vez: o que ele tinha separado volta para a rede, e o que já está dentro de uma máquina fica lá. Também dá para cancelar pelo Gerenciador de Rede, no Mainframe ([](jsc:network_manager)).

## Se algo der errado

> [!PROBLEM] O item não aparece na aba Crafting.
> Nenhum padrão da rede faz esse item, ou o Computador de Crafting que guarda o padrão está desligado ([](jsc:how_autocrafting_works)).

> [!PROBLEM] Um craft de muitas etapas falha em uma delas.
> O tempo daquela etapa acabou: a máquina está sem energia, está cheia, ou o que ela fez não chegou ao Barramento de Recepção. O próprio craft diz qual foi a etapa ([](jsc:when_a_craft_goes_wrong)).

> [!PROBLEM] O craft aparece como "bloqueado".
> Outra operação estava segurando o que ele precisava. Espere ela terminar e peça de novo.

> [!SEE] jsc:iql, jsc:craft_planner, jsc:crafting_manager, jsc:network_manager, jsc:when_a_craft_goes_wrong, jsc:priorities, jsc:operation_states
