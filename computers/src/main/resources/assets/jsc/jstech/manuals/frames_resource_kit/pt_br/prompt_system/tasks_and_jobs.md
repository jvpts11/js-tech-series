---
section: prompt_system
order: 242
---
# Tarefas, comandos em segundo plano e a agenda

Uma tarefa é um programa que o computador está rodando agora. Já um job é uma linha que o computador guarda para rodar depois, ou numa certa hora de todo dia. Com estes comandos você vê o que está rodando e para o que quiser, começa um comando sem esperar por ele, e deixa o computador trabalhando enquanto você está fora.

> [!DEFINE] Tarefa
> Um programa que o computador está rodando agora.

> [!DEFINE] PID
> O identificador do processo: o número que diz qual é a tarefa.

> [!DEFINE] Job
> Uma linha que o computador guarda para rodar depois ou numa certa hora. Enquanto espera, ela ocupa memória.

> [!DEFINE] Agenda
> A lista dos jobs, cada um com a sua hora e os seus dias.

## tasklist e taskkill

O tasklist lista as tarefas que o computador está rodando, inclusive as do próprio sistema. As colunas são PID, NOME, ARQUIVO, ESTADO e MEM. A MEM mostra quanta memória cada tarefa está usando, da que foi prometida a ela. Quando não tem nada rodando, ele diz "Nenhuma tarefa está em execução."

```command
id: jsc:command/frames/tasklist
```

O taskkill para uma tarefa. Diga o número com /PID, como em taskkill /PID 12, ou o nome com /IM. O número e o nome são os que o tasklist mostra.

> [!CAUTION] O taskkill não pergunta nada, e o que a tarefa não tinha salvo se perde. Não mexa na tarefa chamada System, a de número 4: ela é o próprio Frames, e parar ela derruba o computador na página azul.

Os dois funcionam no MC-DOS e do Frames XP em diante. O Frames 95 não tem nenhum dos dois: lá quem faz isso é a caixa Fechar Programa ([](jsc:task_manager)).

```command
id: jsc:command/frames/taskkill
```

## where e start

O where procura um comando pelo nome e diz onde a máquina tem ele. Se não acha nada, diz INFO: Não foi possível localizar "NOME". Funciona no MC-DOS e do Frames XP em diante.

```command
id: jsc:command/frames/where
```

O start roda um comando e devolve o prompt na hora, enquanto o comando continua. Serve para um trabalho demorado, como start interac craft 64 chest. A máquina roda um de cada vez, na ordem em que você começou, e cada um ocupa 1 MB de memória enquanto roda.

```command
id: jsc:command/mc_dos/start
```

No Frames ele faz mais. Com um programa, o start abre a janela dele; com um arquivo, abre no programa que cuida daquele tipo; com uma pasta, abre a pasta ([](jsc:programs_by_name)). Qualquer outra linha roda sozinha, como no MC-DOS, e o start sem nada depois abre um segundo Prompt de Comando.

```command
id: jsc:command/frames/start
```

## O at e a agenda

O at roda um comando numa certa hora do dia do mundo, todo dia ou só nos dias que você disser. O computador precisa estar ligado nessa hora, mas ninguém precisa estar na frente dele.

A {{table}} mostra as formas do at.

Table: As formas do at

| Forma | O que faz |
| --- | --- |
| `at` | Lista os jobs, com a hora e os dias de cada um. |
| `at 06:00 COMANDO` | Roda o comando todo dia nessa hora. |
| `at 06:00 /EVERY:M,W,F COMANDO` | Roda o comando só nos dias indicados: M, T, W, Th, F, Sa e Su, de segunda a domingo. |
| `at 2 /DELETE` | Tira o job 2 da lista. |

Por exemplo, AT 06:00 INTERAC GET 64 COAL /LOCAL traz 64 carvões para este computador toda manhã, às seis. Só a hora conta: os minutos depois dos dois-pontos não são guardados, então escreva 06:00. Uma hora do mundo dura um pouco menos de um minuto seu.

Quando o at adiciona um job, ele diz "Adicionado um novo job com ID = " e o número. Quando exclui, diz "Job", o número e "excluído". Sem job nenhum, ele diz "Não há entradas na lista."

```command
id: jsc:command/mc_dos/at
```

Para um trabalho que depende do que a rede guarda, como craftar quando alguma coisa está acabando, a própria rede tem jobs, que não precisam deste computador ([](jsc:automation_jobs)).

## Minerando em segundo plano

O Minerador Blockwright minera Teracoin no prompt ou por trás dele, depois que você instala ele ([](jsc:mining)). MINER --ADDRESS com o endereço da sua carteira diz para quem ele paga; MINER mostra ele minerando até você apertar Q, MINER START minera em segundo plano sempre que o computador está ligado, e MINER STOP para com isso.

```command
id: jsc:command/mc_dos/miner
```

O Lightkeep, o cliente validador do Ethera, também roda por trás do prompt ([](jsc:staking)): LIGHTKEEP VALIDATOR START assina, sempre que o computador está ligado, por cada arquivo de chave de validador que ele tem, LIGHTKEEP VALIDATOR STATUS mostra cada validador, e LIGHTKEEP VALIDATOR STOP para com isso.

```command
id: jsc:command/mc_dos/lightkeep
```

## Se algo der errado

> [!PROBLEM] O taskkill diz "/PID recebe o número de uma tarefa".
> Escreva /PID e depois o número que o tasklist mostra para a tarefa.

> [!PROBLEM] O taskkill diz: ERRO: o processo "NOME" não foi encontrado.
> Nenhuma tarefa tem esse nome. Digite tasklist e copie o nome da lista.

> [!PROBLEM] O start diz "Memória insuficiente para iniciar outra tarefa."
> Pare uma tarefa com o taskkill, ou coloque mais memória ([](jsc:memory)).

> [!PROBLEM] O at diz "O horário não está no formato correto."
> Escreva a hora como 06:00 ou 6. Escreva os dias como M, T, W, Th, F, Sa ou Su, separados por vírgula.

> [!PROBLEM] O at diz "O ID do job não existe."
> Digite at sozinho para ver os jobs e os números deles.

> [!PROBLEM] Um job não rodou.
> O computador estava desligado nessa hora, a hora ainda não chegou, ou a agenda está desligada: o date diz a hora do mundo, e config cron on liga a agenda ([](jsc:machine_verbs)). Digite também o comando direto no prompt, para ver se ele funciona.

> [!SEE] jsc:task_manager, jsc:machine_verbs, jsc:automation_jobs
