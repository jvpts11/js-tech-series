---
section: bus_windows
order: 130
---
# O que um barramento fez

A aba ATIVIDADE da janela de um barramento é o diário dele ([](jsc:bus_window)). Quando um barramento não faz o que você queria, olhe aqui primeiro. Cada linha é uma leva que ele fez, ou uma vez em que ele se segurou, sempre com o motivo. Ele guarda as últimas 16 linhas, com a mais nova em cima, e mostra 8 de cada vez, então role para ver o resto.

Cada leva é uma Operação ([](jsc:what_operations_are)), e por isso ela também aparece no log da rede, que você lê no terminal ou no Gerenciador de Rede ([](jsc:network_manager)).

Uma linha mostra a hora do dia no jogo, o item com a quantidade depois de um x, o motivo embaixo deles, e um status à direita.

A {{table}} explica cada status:

Table: Os status

| Status | O que significa |
| --- | --- |
| `COMPLETED` | Foi tudo. |
| `COMPLETED_PARTIAL` | Foi só uma parte. O Barramento de Importação segura o resto e tenta de novo; no de Exportação, o que não foi continua na rede. |
| `WAITING` | Ele se segurou, por causa do MANTER ou de uma condição que não estava valendo. |
| `RESOURCE_LOCKED` | Ele não conseguiu continuar: não tinha espaço para os itens, ou o bloco fica em um terreno reivindicado por outra pessoa. |

O motivo aparece com uma destas frases:

Table: Os motivos

| Motivo | O que significa |
| --- | --- |
| para a rede | Um Barramento de Importação levou os itens para a rede. |
| para o baú | Um Barramento de Exportação levou os itens para o baú. |
| o baú guarda 16 | O MANTER do barramento é 16. O de Exportação já encheu o baú até esse número, ou o de Importação já levou tudo o que passava dele. |
| a rede está cheia | Um Barramento de Importação não achou espaço na rede. |
| o baú está cheio | Um Barramento de Exportação achou o baú cheio. |
| uma condição o segura | Uma condição não estava valendo, então ele esperou. |
| fica em terreno reivindicado | O bloco em que o barramento encosta está no terreno de alguém que não deixa ele entrar. |

Se o barramento se segura várias vezes pelo mesmo motivo, ele não cria uma linha para cada vez: só atualiza a hora da mais nova. E o que o Barramento de Importação não conseguiu entregar não se perde. Os itens esperam dentro dele até a rede ter espaço, e caem ao lado do cabo se você tirar o barramento dali.

## Se algo der errado

> [!PROBLEM] A aba diz "Nada movido ainda."
> O barramento ainda não levou nenhum item, e também não anotou nada que esteja segurando ele. Confira o que um barramento precisa para trabalhar ([](jsc:buses)) e o que o filtro dele deixa passar ([](jsc:bus_filters_and_tags)).

> [!PROBLEM] O status diz RESOURCE_LOCKED.
> Falta espaço na rede ou no baú. Esvazie um pouco o baú, ou coloque mais armazenamento na rede ([](jsc:storage)).

> [!PROBLEM] O motivo diz "uma condição o segura".
> Uma condição não está valendo. Leia as condições do barramento na aba CONFIGURAR ([](jsc:bus_conditions)).

> [!PROBLEM] O motivo diz "fica em terreno reivindicado".
> O terreno é de outro jogador ou de outro time. Peça para eles deixarem você usar os blocos dali, ou deixe o barramento e o baú no mesmo terreno.

> [!SEE] jsc:bus_window, jsc:bus_conditions
