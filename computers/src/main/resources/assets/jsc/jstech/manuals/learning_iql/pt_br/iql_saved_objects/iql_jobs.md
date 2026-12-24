---
section: iql_saved_objects
order: 380
---
# Jobs, EVERY e WHEN

> [!DEFINE] job
> Uma instrução que a rede roda sozinha, toda vez que o gatilho dela dispara.

> [!DEFINE] tick
> Um passo do relógio do jogo. São 20 ticks por segundo.

Um job é uma instrução que a rede roda sozinha. Você dá um gatilho para ele, que pode ser um intervalo de tempo, com EVERY, ou uma condição, com WHEN. Toda vez que o gatilho dispara, a instrução roda de novo, sem ninguém no teclado. Serve para craftar mais de um item quando ele está acabando, para esvaziar um baú de tempos em tempos, ou para fazer o backup de um servidor de madrugada.

Quem cuida dos jobs é o Motor de Automação, um serviço que você instala no Mainframe. Ele vem em CD, que aparece em construções abandonadas da era Legacy e também é vendido pelo Programador ([](jsc:automation_engine)). O Mainframe ainda precisa ter um motor de IQL rodando, porque é ele que executa as instruções. Pode ser qualquer um, até o NextgreIQL: para os jobs, tanto faz ([](jsc:iql_engines_overview)).

```iql jobs.iql
CREATE JOB restock AS SELECT 64 iron_ingot EVERY 30s
CREATE JOB low_gold AS SELECT 64 gold_ingot WHEN qty(gold_ingot) < 100
```

1. Digite antes só a instrução, depois de iql, no prompt. Se ela fizer o que você quer, o job também vai fazer.
2. Digite CREATE JOB, um nome, AS, a instrução, e no fim EVERY com uma duração ou WHEN com uma condição.
3. Aperte [[Enter]]. A resposta é "job restock criado".
4. Confira no Gerenciador de Automação, que mostra todos os jobs com os gatilhos deles ([](jsc:automation_manager)).

Para um job fazer várias coisas, escreva todas entre chaves, com um ponto e vírgula depois de cada uma. Ou salve tudo em um procedimento e mande o job rodar ele: CREATE JOB nightly AS EXEC restock EVERY 1h ([](jsc:iql_procedures)). As instruções rodam na ordem, e param na primeira que for recusada. Um job também pode esperar no meio: o WAIT, o WAIT FOR e o WAIT UNTIL seguram as instruções que vêm depois ([](jsc:operation_life)). Enquanto ele espera, o job não dispara de novo.

```iql torches.iql
CREATE JOB torches AS { CRAFT 64 torch; WAIT FOR OPERATION @last; MOVE 64 torch FROM items TO porch } EVERY 10m
```

Esse job crafta as tochas, espera elas ficarem prontas, e aí manda para fora por um barramento chamado porch. O nome é uma palavra só, com até 64 caracteres, e um job novo com o nome de um antigo entra no lugar dele. A palavra do gatilho é sempre o último EVERY ou WHEN que estiver fora de aspas e de chaves. E um detalhe: o que um SELECT traz num job vai para o armazenamento do próprio Mainframe, porque é nele que o job roda.

## EVERY: um intervalo de tempo

A {{table}} mostra como escrever um intervalo.

Table: Como escrever uma duração

| Escrito assim | Significa | Ticks |
| --- | --- | --- |
| `30` | 30 segundos, porque um número sem letra conta em segundos | 600 |
| `100t` | 100 ticks | 100 |
| `30s` | 30 segundos | 600 |
| `5m` | 5 minutos | 6.000 |
| `1h` | 1 hora | 72.000 |

A rede olha os jobs a cada 10 ticks, então um intervalo pode variar mais ou menos isso. A primeira olhada só começa a contar, e por isso o job não dispara na hora: ele espera um intervalo inteiro antes. A contagem recomeça quando o mundo é carregado, e também quando você reinicia um job pausado.

## WHEN: uma condição

Com WHEN, o job dispara uma vez, no momento em que a condição deixa de ser falsa e passa a ser verdadeira. Enquanto ela continuar verdadeira, ele não dispara de novo. Se ela já for verdadeira na primeira olhada, ele dispara ali.

A {{table}} mostra o que uma condição consegue ler. Você compara com =, !=, <, >, <= ou >=, e junta condições com AND, OR e NOT.

Table: O que um WHEN consegue ler

| Campo | O que ele tem |
| --- | --- |
| `qty(iron_ingot)` | Quanto do item a rede tem. Escreva o item pelo id. Itens danificados ou encantados ficam de fora da conta. |
| `clock` | O relógio do mundo, como 'HH:MM'. Por exemplo, '02:00'. |
| `weekday` | O dia da semana, pelo nome em inglês, como 'Sunday'. |
| `forecast(iron_ingot, 2)` | Quanto do item um modelo de previsão carregado espera que a rede tenha daqui a esse tanto de dias ([](jsc:ai_forecasts)). |

Um WHEN com qualquer outro campo nunca dispara.

Em vez de uma condição, o WHEN também pode esperar alguma coisa acontecer. A {{table}} mostra essas formas, e cada uma dispara o job uma vez.

Table: O que um WHEN consegue esperar

| Escrito assim | Quando dispara |
| --- | --- |
| `WHEN EVENT mymod:solar_storm COMING` | A rede vê que aquele evento do mundo está vindo. Para isso, ela precisa de uma máquina que sirva de instrumento para o evento. |
| `WHEN EVENT mymod:solar_storm UNDER WAY` | O evento começa no lugar em que a rede está. |
| `WHEN EVENT mymod:solar_storm ENDED` | O evento acaba. |
| `WHEN ERA standard REACHED` | A equipe dona da rede chega naquela era de hardware. |
| `WHEN TIER t3 REACHED` | A equipe chega naquele tier industrial. |

Um evento é escrito pelo id, ou só pela parte depois dos dois-pontos. O QUERY events lista os que a sua rede está vendo agora, com o id de cada um.

Existe uma exceção: um CREATE JOB com SET BUS ... ON e WHEN TIME BETWEEN duas horas não cria job nenhum. Ele define as horas do próprio barramento ([](jsc:set_bus)).

## WHEN com o relógio, e o BACKUP

WHEN clock = '02:00' dispara o job às duas da manhã, no relógio do mundo, uma vez por dia. O relógio só marca aquele minuto uma vez, então a condição só fica verdadeira uma vez. Junte AND weekday = 'Sunday' para ser só aos domingos. Os dias são escritos em inglês, de Monday a Sunday, e o dia do mundo começa às seis da manhã, como o relógio dele.

O BACKUP roda na hora uma das tarefas do Serviço de Backup, pelo nome: BACKUP Nightly. Quando você marca um horário para um backup no Console de Backup, o que ele faz é criar um job desses para você ([](jsc:backups)).

```iql nightly.iql
CREATE JOB backup_Nightly AS BACKUP Nightly WHEN clock = '02:00'
```

## Vendo, pausando e apagando um job

O Gerenciador de Automação lista os jobs, e é nele que você pausa, reinicia e apaga cada um ([](jsc:automation_manager)). Num Mainframe com MC-NET, eles ficam no título Programas da tela ([](jsc:interactor_screen)), e no estúdio, em Agente de Automação, no Pesquisador de Objetos ([](jsc:studio_explorer)). O QUERY jobs também lista todos em qualquer prompt, com o gatilho, o estado e a instrução. Um job pausado continua na lista, e não dispara até você reiniciar ele.

Para apagar um job, digite DROP JOB e o nome. A {{table}} mostra as respostas.

Table: As respostas para jobs

| Resposta | O que significa |
| --- | --- |
| `job <nome> criado` | O Motor de Automação guardou o job, e a partir de agora dispara ele. |
| `job <nome> removido` | O job não roda mais. |
| `nenhum job chamado <nome>` | Nenhum job tem esse nome. |

O trabalho de um job é feito de Operações comuns, então você encontra ele no histórico, junto com as outras ([](jsc:cancelling_and_the_log)).

## Se algo der errado

> [!PROBLEM] CREATE JOB precisa de um gatilho: EVERY <duração> ou WHEN <condição>
> Depois da instrução, coloque EVERY e uma duração, ou WHEN e uma condição.

> [!PROBLEM] CREATE JOB precisa de um corpo antes do seu gatilho
> Faltou a instrução. Ela vem antes de EVERY ou WHEN.

> [!PROBLEM] o gatilho do CREATE JOB precisa de um valor
> Faltou a duração ou a condição depois da palavra do gatilho.

> [!PROBLEM] os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe
> Instale o Motor de Automação no Mainframe e crie o job depois.

> [!PROBLEM] O job nunca dispara, e nenhum erro aparece.
> O CREATE JOB não confere o gatilho. Um intervalo zero, um intervalo como 1.5s ou 30 segundos, e um WHEN escrito errado passam todos, e nunca disparam. Compare o seu com as tabelas desta página e crie o job de novo.

> [!PROBLEM] O job não dispara de jeito nenhum.
> Confira se o Mainframe está ligado, se o Motor de Automação está instalado nele, se tem um motor de IQL rodando, e se o job não está pausado.

> [!PROBLEM] O job dispara, e nada acontece.
> Uma das instruções dele está sendo recusada. O log de eventos da rede diz qual, e por quê: "o job <nome> parou na instrução <n>", com o motivo depois ([](jsc:network_manager)). Ele avisa uma vez por motivo, e não toda vez que o job dispara. Corrija a instrução e crie o job de novo.

> [!PROBLEM] Um job com WHEN disparou uma vez e nunca mais.
> A condição continua verdadeira, então ela não tem como passar a ser de novo. Um craft em que faltaram ingredientes, por exemplo, deixa o item tão em falta quanto antes. Use EVERY para o que precisa ser tentado várias vezes.

> [!PROBLEM] DROP JOB precisa de um nome
> Faltou o nome depois de DROP JOB.

> [!SEE] jsc:automation_engine, jsc:iql_procedures, jsc:set_bus
