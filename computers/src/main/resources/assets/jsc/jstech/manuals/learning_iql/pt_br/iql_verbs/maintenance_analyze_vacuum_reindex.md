---
section: iql_verbs
order: 372
---
# ANALYZE, VACUUM e REINDEX

A rede tem um índice, que é o registro do que está em cada disco. É por causa dele que ela acha um item na hora. ANALYZE, VACUUM e REINDEX cuidam desse índice. Você quase nunca vai precisar deles: use um quando a rede mostrar itens que ela não tem, ou quando não achar um item que você sabe que está num disco.

> [!DEFINE] índice
> O registro que a rede tem do que está nos discos dela. Os verbos de manutenção deixam ele em dia.

A manutenção se faz no Mainframe, e qualquer outro computador recusa. No prompt do Mainframe, você também pode digitar só analyze, vacuum ou reindex, sem o iql na frente, e assim funciona até com o motor parado.

Table: Os três verbos de manutenção

| Verbo | O que ele faz, e a resposta |
| --- | --- |
| `ANALYZE` | Confere o índice com os discos. A resposta é "ANALYZE concluído - <n> tipos reconciliados", com quantos tipos de item existem nele. |
| `VACUUM` | Limpa as entradas fantasmas, que são as que não têm nada por trás em disco nenhum. A resposta é "VACUUM liberou <n> entradas fantasmas", com quantas saíram. |
| `REINDEX` | Refaz o índice inteiro a partir dos discos. A resposta é "REINDEX iniciado - reconstruindo o catálogo a partir dos discos", e o índice novo entra no lugar do antigo pouco depois. |

Em IQL, cada um aceita uma palavra depois, como o nome de uma tabela, mas a rede ignora ela. E numa rede que roda o NextgreIQL, o ANALYZE também mede a rede para o planejador do motor, e a resposta conta o que ele mediu ([](jsc:nextgre_iql)).

## Se algo der errado

> [!PROBLEM] a manutenção só é executada no Mainframe
> Digite o comando no próprio Mainframe.

> [!PROBLEM] a rede não tem um Mainframe em execução
> Coloque um Mainframe na rede e ligue ele ([](jsc:mainframes)).

> [!PROBLEM] token inesperado: <palavra>
> Um verbo de manutenção aceita uma palavra só. Tire a que está sobrando.

> [!SEE] jsc:mainframes, jsc:iql_limits
