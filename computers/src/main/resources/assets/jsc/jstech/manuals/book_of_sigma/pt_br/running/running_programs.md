---
section: running
order: 479
---
# Programas e processos

Um programa é um arquivo que o computador roda para você. Você escreve ele em Sigma ou Sigma#, e o compilador transforma em uma listagem, um arquivo que termina em .asm e que o computador consegue rodar. Uma listagem grande demais para um arquivo só é guardada compactada: você não consegue ler, mas o computador roda ela como qualquer outra ([](jsc:sigma_compile)).

Enquanto está rodando, o programa vira um processo: uma linha na lista de programas em execução do computador, com um número, um nome e a memória que ele recebeu. Essa lista é do computador, e não dos discos dele. Um programa instalado fica parado em um disco e não faz nada até alguém iniciar ele. E, se você iniciar o mesmo arquivo duas vezes, são dois processos, cada um com a própria memória.

Quando acaba, o processo sai da lista. Desligar o computador para todos. O que acontece com eles quando o mundo é salvo está em [Programas e o save do mundo](jsc:saved_with_world).

## O número e o nome

Todo processo tem um número, o id, e é por ele que você diz qual quer parar, ou para qual vai mandar uma mensagem. Os seus programas começam no número 1000, porque os números abaixo dele são dos processos e serviços do próprio sistema. Daí o computador vai contando para cima, e pula os números que ainda estão em uso.

O processo também tem um nome, que o programa se dá com o Program.SetName. Se ele nunca fizer isso e tiver sido compilado para um .exe, aparece com o nome do arquivo. Se não, o sigma ps mostra o arquivo dele, como Scores.asm, e as listas do próprio sistema mostram sigma, que é o nome do runtime. Por isso, dê um nome aos seus programas: um Gerenciador de Tarefas com cinco linhas chamadas sigma não ajuda ninguém.

## Iniciando um programa pelo prompt

Com o runtime instalado ([Instalando os compiladores e o runtime](jsc:sigma_installing)), o prompt passa a ter o comando sigma, que faz isto:

Table: Comandos no prompt

| Comando | O que faz |
| --- | --- |
| `sigma run <file>` | Inicia o programa desse arquivo, e passa para ele, como argumentos, as palavras que vierem depois do nome. |
| `sigma run <file> --heap 16M` | Diz quanta memória o programa recebe, em megabytes: tanto faz escrever 16M ou 16. |
| `sigma ps` | Lista os programas que estão rodando. O sigma list faz a mesma coisa, e digitar só sigma também. |
| `sigma log <id>` | Mostra as últimas linhas que esse programa escreveu, até 200, mesmo as que saíram sem ninguém no monitor. |
| `sigma stop <id>` | Para o programa que tem esse número. O sigma kill faz a mesma coisa. |

1. Digite sigma run, o nome do arquivo e os argumentos, se tiver, e aperte [[Enter]].
2. Digite sigma ps para ver o número do programa e o que ele está fazendo.

Um computador sem o runtime, como todo Vintage, roda o programa pelo nome: hello no MC-DOS, ./hello em um sistema Unix ([](jsc:sigma_run)).

Um programa que fica rodando em segundo plano é um serviço. O prompt não espera por ele, e só diz com que número ele começou, como em "Monitor.asm iniciado como 1000". Mesmo assim, o que ele escreve continua saindo no terminal em que você iniciou ele. Já qualquer outro programa fica com o prompt até acabar, e tudo o que você digita vai para ele. Para parar, aperte [[Ctrl]]+[[C]].

A lista tem uma linha para cada processo. Quando nada está rodando, o prompt avisa.

A {{table}} explica as colunas do sigma ps:

Table: As colunas do sigma ps

| Coluna | O que mostra |
| --- | --- |
| id | O número do programa, que é o que você passa para o sigma stop. |
| nome | O nome do programa, cortado em 20 caracteres. Se foi cortado, termina com um til (~). |
| estado | O que o processo está fazendo, como explica a próxima tabela. |
| memória | Quanto ele está usando da memória que recebeu: em bytes até um quilobyte (KB), e em quilobytes daí para cima. |

O estado de cada processo é uma destas palavras:

Table: Os estados de um processo

| Estado | O que quer dizer |
| --- | --- |
| `input` | Está esperando você digitar uma linha. |
| `running` | Ainda tem instruções para rodar. |
| `parked` | Está esperando alguma coisa fora dele, e não gasta nada até ela acontecer. Um script entre um tick e outro também aparece assim. |
| `finished` | Rodou até o fim. |
| `halted` | Parou por causa de um erro, e a mensagem ficou no console dele. |

Um halt é uma parada por causa de um erro em algum passo do próprio programa. Cada motivo está explicado em [Quando um programa para no meio](jsc:sigma_runtime_stops).

As ferramentas do próprio sistema mostram os mesmos processos: o Gerenciador de Tarefas no Frames, e o ps, o top e o kill em um sistema Unix.

## Como um programa termina

Um programa termina de três jeitos: o método em que ele começou acaba, ele chama Program.Exit com um número, ou você para ele. O número com que ele termina é o código de saída, e serve para contar a quem iniciou ele como foi: 0 quer dizer que deu tudo certo, e qualquer outro, que alguma coisa deu errado. Um programa que acaba sozinho sai com 0, a não ser que o Main devolva outro código ou que ele tenha definido um. Já um que parou por causa de um erro sai com 1.

Quando você para um programa, ele ainda pode se despedir, ou seja, rodar os últimos passos dele antes de sair da lista. Se foi outro programa que iniciou ele, esse outro fica sabendo que ele acabou. A despedida tem um limite, explicado em [Quanto uma máquina roda a cada tick](jsc:credits_per_tick).

Um processo que terminou sai da lista assim que ninguém mais precisa dele. Se foi outro programa que iniciou ele, a saída e o código de saída ficam guardados até esse outro acabar. E um script que parou por causa de um erro continua na lista como halted, para você ver que ele caiu, até você parar ele.

## Console e script

Todo programa é de um destes dois tipos: console ou script. Um programa de console começa no método de entrada, fica com o prompt enquanto roda, escreve no terminal em que foi iniciado e some quando acaba.

Já um script fica rodando. Ele se prepara uma vez, é chamado de novo a cada tick enquanto o computador está ligado, e é avisado quando alguém para ele. Se o último tick ainda não terminou, ele perde o próximo, porque os ticks nunca se acumulam. O tipo depende de como você escreve o programa ([](jsc:sigma_entry_points)).

## Threads

Todo processo começa com uma thread, a principal, que é sempre a de número 1. O programa cria outras com o Thread.Start, e cada uma recebe o número seguinte: thread 2, thread 3 e assim por diante, até 64 threads ao mesmo tempo. Elas dividem a memória do processo, mas cada uma segue o próprio caminho pelas chamadas. Em um programa de console, quando o Main acaba, as outras threads acabam junto.

O computador dá a vez ao processo, e o processo divide ela entre as threads que têm o que fazer. Cada vez é uma fatia de no máximo 64 instruções. Uma thread que está esperando alguma coisa fica de fora até poder continuar.

Criar uma thread custa 49 instruções além da chamada, porque cada uma precisa da própria pilha de chamadas.

Table: Chamadas de thread

| Chamada | O que faz |
| --- | --- |
| `Thread.Start(action)` | Cria outra thread, que roda a ação que você passar. |
| `Thread.Sleep(ticks)` | Espera essa quantidade de ticks e continua. |
| `Thread.Yield()` | Abre mão do resto da vez dela. |
| `Thread.Join()` | Espera a thread terminar. |
| `Thread.Join(ticks)` | Espera no máximo essa quantidade de ticks, e devolve false se a thread não terminou até lá. |
| `Thread.Stop()` | Acaba com a thread. |
| `Thread.Id` | O número da thread, que na principal é 1. |

Todo objeto pode ter um lock, e soltar um lock que não é seu para o programa. Como pegar e soltar um está em [Threads e lock](jsc:threads_and_locks).

> [!DEFINE] Processo
> Um programa rodando em um computador, com número, nome e memória próprios.

> [!DEFINE] Tick
> Uma batida do relógio do jogo. Um segundo tem vinte ticks.

> [!DEFINE] Instrução
> Um passo simples do trabalho de um programa. Cada passo que ele dá custa uma instrução.

## Se algo der errado

> [!PROBLEM] O prompt não conhece o comando sigma.
> O runtime não está instalado neste computador, ou ele é um Vintage, que não aceita o runtime. Instale ele ([](jsc:sigma_installing)), ou rode o programa pelo nome.

> [!PROBLEM] O sigma run responde com uma linha de erro que tem um código, como S2001.
> Você mandou rodar um arquivo-fonte, e ele não compila. O prompt só mostra o primeiro erro, então compile o arquivo com o sgsc ou o scc para ver todos. [Lendo uma linha de erro](jsc:sigma_reading_an_error) explica como ler cada um.

> [!PROBLEM] Aparece "hello.txt não é um programa Σ#".
> O sigma run só inicia arquivos que terminam em .asm, .sgs ou .sg. Já um programa feito com o sigma build, como hello.exe, roda pelo próprio nome.

> [!PROBLEM] Aparece "sigma: nada está em execução como 1004".
> O número está errado, ou esse programa já acabou. Digite sigma ps para ver os números que estão rodando.

> [!PROBLEM] Um script parou de trabalhar, e o sigma ps mostra ele como halted.
> Ele parou por causa de um erro, e a mensagem está no que ele escreveu: digite sigma log e o número dele para ler. Pare ele com sigma stop, corrija o código, compile e inicie de novo.

> [!SEE] jsc:sigma_run, jsc:sigma_entry_points
