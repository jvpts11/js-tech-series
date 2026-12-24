---
section: par_jobs_parts
order: 620
---
# O que os trabalhos fazem

Um supercomputador só é útil quando alguém pede alguma coisa a ele. Aqui está o que dá para pedir.

## O tempo

Um trabalho WEATHER calcula como vai estar o tempo do mundo daqui a alguns dias: cinco dias com oito nós, dez com quarenta e oito. A previsão está sempre certa, coisa que nenhum telejornal consegue; o que diminui, quanto mais longe ela vai, é a certeza. A rede guarda o resultado, e o programa Weather de qualquer computador dela mostra. Na aba Configurações dele, dá para mandar o trabalho na hora, ou deixar que ele se repita sozinho de tempos em tempos ([](jsc:weather_forecasts)).

A {{table}} mostra a diferença que um supercomputador faz.

Table: Até onde a previsão alcança

| Calculada em | Alcance |
| --- | --- |
| Um computador sozinho | 6 horas |
| Um servidor | 1 dia |
| 8 nós | 5 dias |
| 48 nós | 10 dias |

## O LINPACK

Um trabalho HPL roda o LINPACK por três minutos na máquina inteira e coloca ela na lista TOP500 do servidor, pelo Rmax. Não produz nada e não crafta nada: serve para você saber se o seu é maior do que o do vizinho. O primeiro lugar dá a conquista "Número Um" ([](jsc:top500)).

## Consultas gigantes

Uma consulta IQL de um milhão de linhas ou mais vira sozinha um trabalho dividido por até 32 nós. Você digita a consulta como sempre, e o prompt diz quanto tempo vai levar. O EXPLAIN mostra o plano e quanto ele demora aqui, comparado com o Mainframe sozinho ([](jsc:parallel_queries)).

> [!SEE] jsc:weather_forecasts, jsc:top500, jsc:parallel_queries
