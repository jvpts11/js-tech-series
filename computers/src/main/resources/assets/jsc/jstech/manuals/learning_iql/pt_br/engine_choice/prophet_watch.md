---
section: engine_choice
order: 400
icon: jsc:mainframe
---
# Prophet Database: watches, FORGET e SHOW STATES

Um watch faz uma coisa, uma vez, quando o estoque de um item passa de uma linha que você marcou. O KEEP serve para um nível que você quer sempre. O watch serve para o resto, como mandar o que sobrou para outro servidor, ou craftar um lote grande quando o anterior está acabando. A condição é um item, uma comparação e um número. Depois do DO vem a ação, escrita como qualquer outra instrução.

Os watches são do Prophet Database, então é ele que tem que estar rodando no seu Mainframe ([](jsc:prophet_database)). Digite no prompt do Prophet Reactive Console ([](jsc:prophet_console)).

1. Digite WATCH, o item, a comparação e o número.
2. Digite DO e, depois dele, a ação.
3. Clique em Aplicar. A resposta diz watch 1 posto, e repete o watch inteiro para você conferir.

```iql watch_redstone.iql
WATCH redstone < 500 DO CRAFT redstone TO 1000
```

Table: As comparações

| Comparação | Quer dizer |
| --- | --- |
| `<` | menos que |
| `<=` | no máximo |
| `>` | mais que |
| `>=` | pelo menos |

O primeiro watch que você cria é o número 1, e os seguintes continuam a contagem. Um número nunca é usado de novo, nem depois que você apaga o watch dele. A aba Assinaturas do console mostra todos.

O watch compara o que a rede tem guardado, sem contar o que ainda está a caminho. Ele dispara uma vez, quando a condição acontece, e só volta a ficar armado depois que ela deixa de valer.

## O que um watch pode fazer

Table: As ações de um watch

| Ação | O que acontece |
| --- | --- |
| `CRAFT item TO n` | Pede o que falta para o item chegar a n, contando o que a rede tem e o que esse watch já pediu. |
| Qualquer outra instrução | Roda normalmente, e a resposta aparece na aba Reações. |

O CRAFT com TO pede um lote só cada vez que o watch dispara, e nunca mais que o maior lote das configurações. Se você precisa que o nível chegue lá de qualquer jeito, escreva um KEEP.

## Esquecendo

Table: Esquecendo um item ou um watch

| Instrução | O que acontece |
| --- | --- |
| `FORGET item` | O item deixa de ser mantido. |
| `FORGET WATCH n` | O watch com esse número é apagado. |

No FORGET e no WATCH, você escreve o item dos mesmos jeitos que no KEEP: o id completo, o nome curto ou o nome que o jogo mostra ([](jsc:prophet_database)). Esquecer um item também limpa a lista das últimas Operações dele.

## SHOW STATES

O SHOW STATES lista tudo o que o motor está mantendo e vigiando. São duas palavras, em maiúsculas ou minúsculas, e você digita no console ou depois de iql num prompt. A resposta conta quantos estados e quantos watches existem, e embaixo vem uma tabela.

Table: A tabela do SHOW STATES

| Coluna | O que ela mostra |
| --- | --- |
| state | O estado do jeito que você escreveu ou, num watch, a instrução WATCH. |
| status | Uma das palavras da tabela mais embaixo. |
| held | Quanto a rede tem do item. |
| coming | Quanto do item está a caminho. |
| last | A última coisa que o motor fez pelo item. Num watch, fica vazia. |

## As palavras de status

Table: As palavras de status

| Status | O que significa |
| --- | --- |
| Novo | O motor ainda não olhou. |
| Mantendo | Está na faixa, e não tem nada a caminho. |
| Trabalhando | Tem trabalho a caminho para levar o nível até a faixa, ou para ele não sair dela. |
| Não consegue manter | Está abaixo da faixa, e o motor não conseguiu começar nada. |
| Acima | Passou da faixa. Nada é jogado fora para baixar. |
| Armado | Um watch esperando a condição dele. |
| Disparou | Um watch cuja condição aconteceu. |

Mantendo é o estado bom. Dê uma olhada quando aparecer Não consegue manter ou Acima. Os outros estão esperando, ou no meio do trabalho.

Com o motor parado, ou com as reações pausadas, nenhum watch dispara.

## Se algo der errado

> [!PROBLEM] A resposta é "sintaxe: WATCH item < n DO instrução (a comparação uma de <, <=, >, >=)".
> Escreva WATCH, o item, uma comparação, um número, DO e a ação. A comparação precisa de um espaço de cada lado.

> [!PROBLEM] A aba Reações diz que o watch disparou e foi recusado, com um motivo depois dos dois pontos.
> Leia o motivo e corrija a instrução. Depois apague o watch com FORGET WATCH e crie de novo.

> [!PROBLEM] A aba Reações diz que o watch disparou sem nada a fazer.
> A rede já tem essa quantidade, ou ela está a caminho. Não tem nada de errado.

> [!PROBLEM] FORGET diz que o item não é mantido.
> Confira o nome dele em SHOW STATES. Se dois mods têm um item com esse nome, escreva o id completo.

> [!PROBLEM] FORGET WATCH diz que nenhum watch tem esse número.
> Confira o número em SHOW STATES.

> [!SEE] jsc:prophet_database, jsc:prophet_youriql, jsc:prophet_console, jsc:engine_problems
