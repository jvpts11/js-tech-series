---
section: shell_commands
order: 254
---
# Processos, jobs e agendamento

Estes comandos mostram o que o computador está fazendo, param o que você não quer e deixam trabalho para quando você estiver longe: uma linha que roda por trás do prompt, ou uma que roda toda manhã. Todo sistema Unix já vem com eles.

## O que está rodando

Um processo é um programa que está rodando agora. Cada um tem um número, o ID do processo (PID), e o ps lista todos com o número, o estado e a memória que ocupam. Primeiro vêm os do próprio sistema. O número 1 é o primeiro de todos, que inicia os outros: systemd na maioria das distribuições Linux, e init no Gentoo, nos BSDs e no UNIX. Depois vem cada serviço do sistema, e os programas que você inicia são numerados a partir de 1000. As janelas da área de trabalho não aparecem nessa lista; quem mostra elas também é o htop ([](jsc:process_tools)).

> [!DEFINE] Processo
> Um programa que está rodando. Cada um tem um número, que o ps mostra como PID.

O kill para um processo pelo número, como em kill 1000. O processo para onde está, e o que ele não terminou fica sem terminar. Dá para colocar um sinal antes do número: com -9, ou -KILL, o programa acaba na hora, sem nem se despedir. O kill -l lista os sinais. Um serviço que você para continua parado até o computador ligar de novo. E parar o processo 1 derruba o sistema inteiro: o kernel entra em pânico, mostra o motivo na tela, e o computador reinicia sozinho.

```command
id: jsc:command/linux/ps
```

```command
id: jsc:command/linux/kill
```

## Quando a memória acaba

Quando o computador fica sem memória, o kernel, que é o núcleo do sistema, encerra o processo que mais ocupa, depois o seguinte, até o que sobrar caber. Numa área de trabalho, a janela que ele encerra fecha com um balão, "Sem memória", que diz o nome dela. Um programa encerrado na frente do terminal deixa a palavra Killed. O dmesg mostra o que o kernel anotou desde que o computador ligou: o que ele encontrou ao iniciar, e uma linha para cada processo que encerrou.

O kernel só entra em pânico quando não sobra mais nada para encerrar, e aí o computador reinicia sozinho. Num rack é a mesma coisa, cada servidor por si, e um serviço que o kernel encerra nele, ou que você para, só volta a atender a rede quando esse servidor ligar de novo. Se isso acontece muito, coloque mais memória ([](jsc:memory)) ou swap ([](jsc:swap)).

```command
id: jsc:command/linux/dmesg
```

## Jobs

Um job é um comando que você deixou em segundo plano com o & ([](jsc:pipes_and_variables)). O comando jobs lista os seus, e kill %1 tira um da lista, em que 1 é o número dele ali. As linhas que você agenda também aparecem nela.

Um job sai da lista quando começa, e a maioria acaba na hora. Um demorado, como uma instalação, continua sozinho até terminar. O computador roda 8 desses ao mesmo tempo, e os que vierem depois esperam na lista.

```command
id: jsc:command/linux/jobs
```

## Uma linha com hora marcada

O crontab guarda uma linha para a máquina rodar sozinha, na hora que você escolher, todos os dias ou só em alguns. Isso é um agendamento. Por exemplo, crontab 06:00 interac get 64 coal --to local traz 64 carvões para este computador toda manhã.

> [!DEFINE] Agendamento
> Uma linha que a máquina roda sozinha, numa hora marcada, todos os dias ou nos dias que você disser.

Table: Os argumentos do crontab

| Argumento | O que faz |
| --- | --- |
| `-l` | Lista as linhas que a máquina roda, e quando. |
| `-r <id>` | Tira a linha com esse número. |
| `06:00` | A hora em que a linha roda, pelo relógio do mundo. A forma 6 também serve. |
| `M, T, W, Th, F, Sa, Su` | Os dias, depois da hora, de segunda a domingo em inglês, com vírgulas e sem espaços: M,W,F. Sem eles, a linha roda todos os dias. |

Um dia do mundo dura 20 minutos, então uma linha diária volta de 20 em 20 minutos. O computador precisa estar ligado nessa hora, e uma linha roda no máximo uma vez por hora. O que ela mostra não aparece na tela: se você quer ler, grave num arquivo com >.

```command
id: jsc:command/linux/crontab
```

## Minerando em segundo plano

O Minerador Blockwright minera Teracoin no prompt ou por trás dele, depois que você instala o pacote dele, o miner ([](jsc:mining)). miner --address com o endereço da sua carteira diz para quem ele paga; miner sozinho mostra ele minerando até você apertar Q; miner start deixa ele minerando em segundo plano sempre que a máquina está ligada; e miner stop acaba com isso.

```command
id: jsc:command/linux/miner
```

O Lightkeep, o cliente validador do Ethera, também é um pacote e roda do mesmo jeito, por trás do prompt ([](jsc:staking)): lightkeep validator start assina, sempre que a máquina está ligada, por cada arquivo de chave de validador que ela tem; lightkeep validator status mostra cada validador; e lightkeep validator stop para tudo.

```command
id: jsc:command/linux/lightkeep
```

## Se algo der errado

> [!PROBLEM] O kill diz "não é um id de processo".
> Dê o número do processo, que está na lista do ps, e não o nome. No Linux e nos BSDs, quem para pelo nome é o killall ([](jsc:process_tools)).

> [!PROBLEM] O kill diz "nenhum job assim".
> O comando jobs mostra os números de agora. Use um deles depois do sinal de porcentagem.

> [!PROBLEM] O crontab diz que a palavra que você deu não é um horário do dia.
> A hora vem primeiro. Escreva "06:00" ou "6".

> [!PROBLEM] O crontab diz que os seus dias não são dias da semana.
> Use as letras da tabela, com vírgulas e sem espaços entre elas.

> [!PROBLEM] Uma linha agendada não roda.
> O computador estava desligado nessa hora, ou o agendador dele está desligado: digite config cron on. Rode a linha você mesmo uma vez, para ver o que ela responde.

> [!SEE] jsc:pipes_and_variables, jsc:system_commands
