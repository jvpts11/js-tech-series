---
section: automation_jobs
order: 152
icon: jsc:mainframe
---
# O Motor de Automação e os jobs

Tem trabalho que devia acontecer sozinho, sem você ficar vigiando: craftar mais de um item quando ele está acabando, ou mover coisas de hora em hora. É para isso que existem os jobs. Um job é uma instrução de IQL, a linguagem de consulta da rede, salva junto com um gatilho, que diz quando ela deve rodar. Quem guarda os jobs e dispara cada um na hora certa é um serviço, o Motor de Automação.

> [!DEFINE] Job
> Uma instrução de IQL salva, que a rede roda sozinha em um horário ou quando uma condição acontece.

> [!DEFINE] Motor de Automação
> O serviço do Mainframe que guarda os jobs e dispara eles. Ele não tem janela própria.

Você precisa de três coisas: um Mainframe com sistema, um motor de IQL rodando nele, que todo Mainframe novo já tem ([](jsc:engines)), e o Motor de Automação. O Motor de Automação é da Red Cap e vem em CD: procure nos baús das construções abandonadas da era Legacy ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)).

Instale o Motor de Automação no Mainframe, como qualquer serviço ([](jsc:mainframe_services)). Ele não tem botão de ligar e desligar: estando instalado, dispara os jobs enquanto o Mainframe estiver montado direito e ligado. Se você prefere uma janela a um prompt, o Gerenciador de Automação escreve os jobs para você ([](jsc:automation_manager)).

Com o Mainframe desligado, os jobs continuam na lista, mas nenhum dispara. É só ligar de novo que eles voltam a trabalhar.

## Gatilhos

O gatilho vem no fim da linha: EVERY e um intervalo, ou WHEN e uma condição. O Motor de Automação olha os jobs a cada 10 ticks, ou seja, duas vezes por segundo.

> [!DEFINE] Gatilho
> A parte do job que diz quando ele dispara: um intervalo depois de EVERY, ou uma condição depois de WHEN.

Com EVERY, o job dispara de tempos em tempos. A primeira olhada só começa a contar, então um job novo espera um intervalo inteiro antes de rodar pela primeira vez.

Com WHEN, o job dispara no momento em que a condição deixa de ser falsa e passa a ser verdadeira. Enquanto ela continuar verdadeira, ele não dispara de novo. E se a condição já for verdadeira na primeira olhada, ele dispara ali mesmo, uma vez.

> [!DEFINE] Borda de subida
> O momento em que uma condição passa de falsa para verdadeira. Um job com WHEN dispara uma vez a cada momento desses.

A {{table}} mostra o que uma condição de WHEN pode olhar.

Table: O que um WHEN pode olhar

| Condição | É verdadeira enquanto |
| --- | --- |
| `qty(iron_ingot) < 64` | A rede tem menos de 64 do item. |
| `clock = '02:00'` | O relógio do mundo marca esse minuto, então o job roda uma vez por dia. |
| `weekday = 'Sunday'` | É esse dia da semana no mundo. Junte com um horário usando AND. |
| `forecast(iron_ingot, 2) < 64` | Um modelo de previsão carregado calcula que, daqui a esse tanto de dias, vai haver menos de 64 do item ([](jsc:ai_forecasts)). |

Os operadores são =, ==, !=, <, >, <= e >=. Um nome sem dois-pontos é do Minecraft, então iron_ingot é minecraft:iron_ingot. Um item de outro mod precisa do nome completo, com o nome do mod antes dos dois-pontos.

O WHEN EVENT espera um evento do mundo que a rede consiga ver. WHEN EVENT mymod:solar_storm COMING dispara quando a rede percebe que ele está vindo, e para isso ela precisa de uma máquina que sirva de instrumento para aquele evento. UNDER WAY dispara quando ele começa no lugar onde a rede está, e ENDED, quando ele acaba. Escreva o evento pelo id, ou só pela parte depois dos dois-pontos. E WHEN ERA standard REACHED e WHEN TIER t3 REACHED disparam uma vez, quando o time dono da rede chega naquela era de hardware ou naquele tier industrial.

```iql storm_shelter.iql
CREATE JOB shelter AS SET BUS 'Ore in' OFF WHEN EVENT mymod:solar_storm COMING
```

Table: Como escrever uma duração

| Escrito assim | Significa | Ticks |
| --- | --- | --- |
| `30s` | 30 segundos | 600 |
| `5m` | 5 minutos | 6.000 |
| `1h` | 1 hora | 72.000 |
| `100t` | 100 ticks | 100 |
| `30` | 30 segundos, sem letra nenhuma | 600 |

As letras são s para segundos, m para minutos, h para horas e t para ticks. Um número sem letra conta em segundos, e cada segundo tem 20 ticks.

## Escrevendo um job

1. Instale o Motor de Automação no Mainframe.
2. No prompt de um computador da rede, digite uma linha CREATE JOB, como a do exemplo.
3. Aperte [[Enter]]. A resposta cita o nome do job e termina com "criado".
4. Confira o job no Gerenciador de Automação, ou no título Programas de um Mainframe com MC-NET.

```iql keep_iron.iql
CREATE JOB keep_iron AS CRAFT 64 iron_ingot EVERY 5m
```

A ordem é: o nome, depois AS e a instrução que o job vai rodar, e no fim EVERY com uma duração ou WHEN com uma condição. O nome tem até 64 caracteres. Uma dica: antes, digite só a instrução, depois de iql. Se ela fizer o que você quer na mão, o job também vai fazer. Para apagar um job, use DROP JOB e o nome dele. O livro de IQL explica tudo sobre as instruções de job ([](jsc:iql_jobs)).

## Acompanhando os jobs

Em um computador com área de trabalho, o Gerenciador de Automação lista os jobs, e é nele que você pausa e retoma cada um ([](jsc:automation_manager)). Já em um Mainframe com MC-NET, o título Programas da tela mostra primeiro o motor da rede, e depois cada job, com o gatilho e o estado ([](jsc:interactor_screen)). A {{table}} mostra os estados.

Table: Os estados de um job

| Estado | O que significa |
| --- | --- |
| `ativo` | O Motor de Automação está rodando, então o job pode disparar. |
| `ocioso` | O Motor de Automação não está rodando, então o job não dispara. |
| `pausado` | O job está pausado, e só volta a disparar quando for reiniciado. |

Nesse título, selecione uma linha e use os botões em cima da lista. Parar e Iniciar são para o motor da rede. Num job, Encerrar pausa ele, e Reiniciar faz ele voltar a funcionar.

## Pausando e reiniciando

Um job pausado continua na lista, só não dispara. Quando você reinicia, ele volta, e um job com EVERY começa a contar o intervalo de novo a partir dali. O DROP JOB apaga o job, com pausa e tudo.

## Backups com hora marcada

Se você marca uma hora para um backup no Console de Backup, isso também vira um job aqui, com o nome backup_ e o nome do backup, como backup_Nightly. Ele roda BACKUP Nightly WHEN clock = '02:00'. Quem cria, muda e apaga esse job é o console, junto com o backup, então mude a hora lá, e não aqui ([](jsc:backups)).

## Se algo der errado

> [!PROBLEM] Aparece "os jobs ficam com o Motor de Automação; instale-o primeiro no Mainframe".
> Instale o Motor de Automação no Mainframe e digite o job de novo.

> [!PROBLEM] O job está ativo, e nada acontece na hora em que ele devia disparar.
> O Mainframe não tem nenhum motor de IQL rodando para executar a instrução. Inicie um na aba Serviços do Gerenciador de Rede ([](jsc:engine_services)). Se já houver um rodando, digite você mesmo a instrução do job, depois de iql: o prompt diz o que há de errado com ela.

> [!PROBLEM] Aparece "CREATE JOB precisa de um gatilho: EVERY <duração> ou WHEN <condição>".
> Coloque EVERY com uma duração, ou WHEN com uma condição, no fim da linha.

> [!PROBLEM] Aparece "CREATE JOB precisa de um corpo antes do seu gatilho".
> Faltou a instrução. Ela vai entre AS e o EVERY ou o WHEN.

> [!PROBLEM] Aparece "o gatilho do CREATE JOB precisa de um valor".
> Escreva a duração ou a condição depois de EVERY ou de WHEN.

> [!PROBLEM] Aparece a lista do que o CREATE cria: um DATABASE, uma TABLE, uma VIEW, uma PROCEDURE, um JOB e mais.
> A palavra depois de CREATE não é nenhuma dessas. Para um job, escreva JOB.

> [!PROBLEM] Aparece que CREATE JOB precisa de um nome e de um corpo AS, ou "esperava AS depois do nome de job".
> Escreva CREATE JOB, o nome, depois AS e a instrução. O nome é uma palavra só.

> [!PROBLEM] Aparece "um nome tem no máximo 64 caracteres".
> Escolha um nome mais curto.

> [!PROBLEM] Um job feito em IQL nunca dispara, porque o intervalo está errado.
> O IQL não confere a duração do EVERY quando você cria o job, então uma errada passa, e o job nunca dispara. Escreva um número com uma das letras, s, m, h ou t, como 30s ou 100t.

> [!PROBLEM] Um job aparece como pausado.
> Reinicie ele com o > no Gerenciador de Automação, ou com Reiniciar no título Programas do MC-NET.

> [!PROBLEM] Um job com WHEN disparou uma vez e nunca mais.
> Ele só dispara quando a condição passa a ser verdadeira. Se o job não mudou isso, como um craft em que faltaram ingredientes, a condição continua verdadeira, e nada mais dispara. Use EVERY para o que precisa ser tentado várias vezes.

> [!PROBLEM] O job dispara, mas nada se move.
> O que ele faz são Operações comuns. Procure as que ele começou ([](jsc:operations)): cada uma mostra o estado e o motivo.

> [!SEE] jsc:automation_manager, jsc:engines, jsc:operations
