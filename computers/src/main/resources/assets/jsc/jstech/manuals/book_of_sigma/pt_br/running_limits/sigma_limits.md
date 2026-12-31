---
section: running_limits
order: 482
---
# Os limites de um programa rodando

Todo programa tem limites enquanto roda. É por causa deles que um programa só não toma toda a memória nem todo o tempo de um computador, e que um computador só não deixa o servidor inteiro lento. A maioria dos programas nunca chega perto deles, então esta página é para o dia em que um dos seus chegar. Quase todos são fixos. Só dois, os de tempo, podem ser mudados nas configurações do servidor.

O primeiro limite é a memória. Cada programa tem um heap, que é a memória em que ficam os objetos que ele cria, como textos e lists. Tudo o que ele cria conta nessa memória, até ele soltar com o dispose ([](jsc:sigma_dispose)). Sem o --heap, o programa recebe o que o computador dá, de 1 MB num Vintage a 32 MB num Exa ([](jsc:sigma_compile)). O máximo que você pode dar são 64 MB.

A {{table}} mostra os limites de memória.

Table: Memória

| Limite | Valor | O que acontece quando passa |
| --- | --- | --- |
| Memória dada a um programa com --heap | De 1 a 32 MB por padrão, conforme a era do computador, e 64 MB no máximo | Um número maior vira 64 MB. |
| O que um processo ocupa além do heap | Nada em um Vintage ou em um Legacy; 2 MB em um Transition, 4 MB em um Standard, 8 MB em um Advanced, 16 MB em um Exa | Conta na memória livre do computador. |
| Memória livre no computador | A memória do computador, menos a que está em uso | Depende do sistema, como explicado abaixo. |
| Um texto no heap | 16 bytes, mais 2 bytes por caractere | Conta no heap. |
| Um objeto no heap | 16 bytes, mais os campos dele: 1 byte para um byte, 4 bytes para um int, um float, um bool ou um char, 8 bytes para um long, um double ou uma ligação com outro objeto | Conta no heap. |
| Uma list | 16 bytes, mais 8 bytes por elemento | Conta no heap. |
| Um map | 16 bytes, mais 16 bytes por chave | Conta no heap. |
| Uma mensagem ou um clique | 40 bytes, mais o texto | Conta no heap do programa que recebe. |

Quando um programa pede mais memória do que o computador tem livre, quem decide o que acontece é o sistema. O MC-DOS, o MC-NET e os sistemas Quince clássicos recusam o programa, e o prompt diz que ele não cabe. Um sistema Unix encerra o programa que ocupa mais memória, até sobrar espaço. O Quince OS X e os que vieram depois param e perguntam qual programa você quer encerrar. Já o Frames cai na tela azul, então, no Frames, olhe a memória livre antes de iniciar algo grande ([](jsc:memory)).

Os dois limites de tempo que um servidor pode mudar ficam no jscomputers-server.toml, na pasta config do servidor, ou na pasta serverconfig de um mundo, para valer só nele: balance.program_machine_micros, para um computador, e balance.program_server_micros, para todos os computadores juntos. Os dois são em microssegundos. No mesmo arquivo fica um limite de memória, programs.player_system_memory_mb, em megabytes: o máximo que um sistema operacional escrito por você pode ocupar, 64 se o servidor não disser outra coisa. Ele usa até um quarto da memória do computador e para nesse limite. Tudo o que ele ocupa é salvo junto com o mundo; então, se o seu sistema ficar sem memória, procure o que ele guarda e nunca solta.

A {{table}} mostra os limites de tempo:

Table: Tempo e vez de cada um

| Limite | Valor | O que acontece quando passa |
| --- | --- | --- |
| Instruções seguidas de uma thread | 64 | A vez passa para a próxima thread, e isso não é um erro. |
| Créditos em uma rodada do tick | 64 | A vez passa para o próximo programa, e isso não é um erro. |
| Trabalho entre duas olhadas no relógio | 512 instruções | O tick acaba antes quando o tempo dele termina. |
| Tempo por tick, para um computador | 1.000 microssegundos (1 milissegundo) por padrão; de 50 a 1.000.000 de microssegundos nas configurações | O computador para os programas dele até o fim daquele tick, e no seguinte começa pelo programa que ficou sem a vez. |
| Tempo por tick, para todos os computadores juntos | 8.000 microssegundos (8 milissegundos) por padrão; de 100 a 10.000.000 de microssegundos nas configurações | Um computador que chega depois de o tempo acabar não roda nada naquele tick, mas tem a vez garantida no seguinte. |
| Limite da despedida por tick | 4.096 instruções, divididas | Um programa que passa da parte dele é parado onde estiver. |
| Chamadas uma dentro da outra | 1.024 | O programa para, e a mensagem diz que um método pode estar chamando a si mesmo sem parar. |
| Threads de um programa | 64 ao mesmo tempo, contando a principal | O programa para, e a mensagem diz quantas threads um programa pode ter. |
| Texto que uma chamada lê ou cria, e posições de uma list que ela percorre | 64 para cada instrução | A chamada custa mais instruções, conforme o tamanho do texto. E uma que faria trabalho demais de uma vez para o programa. |
| Leituras que um Regex faz do texto | 256 para cada caractere | O programa para, dizendo que o padrão leu o texto vezes demais. |

As chamadas e mensagens que esperam a vez de um programa, o console e os arquivos têm estes limites:

Table: Chamadas, console e arquivos

| Limite | Valor | O que acontece quando passa |
| --- | --- | --- |
| Chamadas esperando por um programa | 256 chamadas | Um clique ou aviso novo é descartado, e o Program.DroppedEvents conta ele. Uma mensagem nova é recusada, e quem mandou fica sabendo. Fechar uma janela sempre funciona. |
| Texto das chamadas que estão esperando | 64 KB (65.536 bytes) | A mesma coisa. |
| Coisas que um programa vigia ao mesmo tempo | 64 itens e arquivos | O programa para, dizendo quantas coisas um programa pode vigiar. |
| Linhas digitadas antes de o programa pedir | 16 linhas | A linha digitada se perde. |
| Linhas guardadas em um console | 200 linhas | As mais antigas somem. |
| Caracteres guardados em um console | 64.000 caracteres | As linhas mais antigas somem. |
| Tamanho de uma linha do console | 4.096 caracteres | A linha é cortada, e o corte é marcado com reticências. |
| Arquivos que um programa mantém abertos com File.Open | 8 em um Vintage, 20 em um Legacy, 64 do Transition em diante | O File.Open devolve null, e o Program.LastError diz por quê. |
| Tamanho de um arquivo | 1.048.576 caracteres | A gravação falha e devolve false. |
| Um valor enviado por um canal | 32 KB | O programa para, dizendo quanto o valor pode pesar. |
| Pastas que um computador compartilha | 16 pastas | O prompt diz que o computador já compartilha essa quantidade de pastas. |

As janelas que o seu programa abre têm estes limites. Na maioria deles, passar do limite para o programa, com uma mensagem que diz qual é:

Table: Janelas

| Limite | O máximo | O que acontece quando passa |
| --- | --- | --- |
| Janelas abertas por um programa | 8 | O programa para. |
| Widgets em uma janela, contando linhas e colunas | 256 | O programa para. |
| Linhas em uma lista, uma tabela, uma árvore ou uma escolha | 1.024 | O programa para. |
| Colunas em uma tabela | 8 | O programa para. |
| Páginas em uma vista de abas | 64 | O programa para. |
| Entradas em um menu | 64 | O programa para. |
| Seções em uma barra de status | 4 | O programa para. |
| Traços em um canvas | 4.096 | O programa para. Limpe o canvas antes de desenhar tudo de novo. |
| Pontos em um gráfico | 120 | Os mais antigos somem, então dá para colocar um a cada tick para sempre. |
| Linhas em um log | 256 | As mais antigas somem. |
| Caracteres que o jogador digita em uma caixa de texto | 256 | A caixa não aceita mais. |
| Caracteres que o jogador digita em uma área de texto | 4.096 | A área não aceita mais. |
| Tamanho de uma janela | 640 de largura e 360 de altura no máximo; cada lado com pelo menos 60 | A janela fica com o tamanho permitido mais próximo. |

> [!DEFINE] Heap
> A memória que um programa rodando usa para guardar os objetos que cria, como textos e lists. O tamanho dele é a memória que o programa recebeu.

## Se algo der errado

> [!PROBLEM] O prompt diz que o programa não cabe na memória livre.
> Feche um programa ou uma janela, coloque mais memória no computador ([Memória](jsc:memory)), ou inicie o programa com um --heap menor.

> [!PROBLEM] O Frames caiu na tela azul quando você iniciou um programa.
> A memória do computador acabou. Ligue ele de novo, abra menos coisas e dê um --heap menor ao programa, ou coloque mais memória no computador.

> [!PROBLEM] O programa para com uma mensagem que começa com "sem memória:" e mostra as linhas que mais ocupam memória.
> Ele guarda coisa demais de uma vez. Faça ele guardar menos, use dispose no que não precisa mais, ou dê mais memória com --heap, até 64 MB.

> [!PROBLEM] O console perde as linhas mais antigas.
> Um console guarda 200 linhas ou 64.000 caracteres. Escreva menos nele, ou grave o que importa em um arquivo.

> [!PROBLEM] O programa para e diz que pode ter 8 janelas abertas ao mesmo tempo.
> Feche uma das janelas antes de abrir outra.

> [!PROBLEM] Um programa fica parado por alguns ticks em um servidor cheio.
> O tempo de cada tick acabou. Quem cuida do servidor pode aumentar as duas chaves balance no jscomputers-server.toml, se ele aguentar.

> [!SEE] jsc:memory, jsc:credits_per_tick, jsc:sigma_runtime_stops
