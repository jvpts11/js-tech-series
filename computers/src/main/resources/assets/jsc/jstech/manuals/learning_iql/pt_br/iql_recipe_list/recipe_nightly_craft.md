---
section: iql_recipe_list
order: 412
icon: jsc:mainframe
---
# Craftar de tempos em tempos, ou toda noite

Esta receita faz a rede craftar um item várias vezes, sem você por perto. Você escolhe quando: com um intervalo entre um craft e outro, como a cada hora, ou em um horário do dia do mundo, como às duas da manhã. Nos dois casos, isso é um job, uma instrução que a rede roda sozinha ([](jsc:iql_jobs)).

Table: Do que a receita precisa

| O que | Precisa ter |
| --- | --- |
| Programa | O Motor de Automação instalado no Mainframe, e o Mainframe ligado |
| Motor | Um motor de IQL rodando no Mainframe, seja qual for |
| Padrão | Um padrão para o item na rede, e um Computador de Crafting que consiga fazer ele |

1. Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)).
2. Confira se a rede tem um padrão para o item ([](jsc:patterns)).
3. Digite só o craft em um prompt, como iql CRAFT 64 torch, para ver se a rede consegue fazer.
4. Digite o job no prompt, com iql na frente, e com a quantidade e o gatilho.
5. Procure ele no Gerenciador de Automação, ou com iql QUERY jobs.

```table
{"caption": "Linhas para um job", "rows": [[{"words": "Craftar 64 tochas a cada hora"}, {"literal": "CREATE JOB torch_hourly AS CRAFT 64 torch EVERY 1h"}], [{"words": "Craftar 64 tochas toda noite, às duas"}, {"literal": "CREATE JOB torch_nightly AS CRAFT 64 torch WHEN clock = '02:00'"}]]}
```

O EVERY conta ticks do jogo, então ele mede o tempo jogado com o mundo carregado, e não a hora do dia. A primeira vez acontece um intervalo depois de você criar o job. Já o WHEN clock lê o relógio do mundo, escrito como 'HH:MM', e dispara uma vez por dia. Só que, se os jogadores dormirem e pularem esse minuto, o relógio nunca passa por ele, e naquela noite não tem craft. Se isso for um problema, escolha um horário de dia, ou use EVERY.

Um job só dispara com o Motor de Automação instalado e o Mainframe ligado. O que ele deixou de fazer com o Mainframe desligado não é compensado depois.

O Gerenciador de Automação cria o primeiro tipo de job com um formulário, chamado Crafting em Lote. O campo se chama A cada (30s), e aceita uma duração como 30s ou 5m ([](jsc:automation_manager)).

Table: Como escrever uma duração

| Escrito assim | Ticks | Segundos |
| --- | --- | --- |
| `100t` | 100 | 5 |
| `30s` | 600 | 30 |
| `5m` | 6.000 | 300 |
| `1h` | 72.000 | 3.600 |

Um número sozinho conta em segundos. Uma letra depois dele muda a unidade: s para segundos, m para minutos, h para horas e t para ticks. São 20 ticks por segundo.

Sempre escreva a quantidade. Um CRAFT sem número pede para a rede fazer tudo o que ela conseguir, toda vez que o job roda. E para parar quando já tiver bastante, coloque um IF, como em CRAFT 64 torch IF qty < 1000 ([](jsc:recipe_keep_stock)).

## Se algo der errado

> [!PROBLEM] A resposta é "nenhum padrão crafta Tocha".
> A rede não tem um padrão para o item. Dê um a ela antes ([](jsc:patterns)).

> [!PROBLEM] A resposta é "item desconhecido: torches".
> Use o id do item, como torch, ou o nome entre aspas, "Torch".

> [!PROBLEM] A resposta é "a rede não tem um Mainframe em execução".
> Ligue o Mainframe. Sem ele, o craft do job não começa.

> [!PROBLEM] A resposta é "os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe".
> Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)).

> [!PROBLEM] O Gerenciador de Automação diz "O Crafting em Lote precisa de um item e um intervalo válido (ex.: 30s, 5m)."
> Preencha o item e um intervalo maior que zero, como 30s ou 5m.

> [!PROBLEM] O job está na lista, e nunca crafta nada.
> O intervalo ou o horário pode estar escrito errado, porque o job é salvo sem conferir o gatilho. Compare com as linhas desta página, e escreva o horário com dois algarismos de cada lado, como 02:00.

> [!SEE] jsc:iql_jobs, jsc:automation_manager, jsc:how_autocrafting_works, jsc:asking_for_a_craft
