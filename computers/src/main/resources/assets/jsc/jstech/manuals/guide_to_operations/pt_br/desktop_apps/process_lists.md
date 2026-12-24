---
section: desktop_apps
order: 89
icon: jsc:monitor
---
# Os processos e o que os programas pedem

Um processo é uma coisa que o computador está rodando agora. Todo sistema tem a lista dos seus: os do próprio sistema, os que ficam em segundo plano, e um para cada janela que você abriu. Cada processo usa um pouco dos processadores, da memória, do disco e da rede. A lista serve para descobrir o que está deixando o computador lento, e para encerrar o que não quer fechar.

Cada programa pede uma coisa diferente. Um jogo ocupa o chip gráfico, um estúdio ocupa o disco, e um minerador ocupa o motor de Computação do chip gráfico. Se a máquina não dá conta de tudo o que está aberto, todas as janelas ficam lentas. Alguns programas profissionais, como o de desenhar litografia e o AutodeckCAD, só instalam se o computador tiver dois núcleos de processador.

## Onde ver a lista

O Gerenciador de Tarefas do Frames 10 em diante separa os processos em aplicativos, processos em segundo plano e processos do Frames, com o uso de energia de cada um. Clique em um processo e aperte Finalizar tarefa para encerrar ele. O botão direito tem mais opções: Finalizar árvore de processos encerra também tudo o que ele abriu, e Definir prioridade muda quanto do processador ele recebe. As páginas de Desempenho mostram os motores 3D, Cópia, Decodificação de Vídeo e Computação do chip gráfico, o tempo ativo e o tempo de resposta do disco, e a memória em cache. As outras áreas de trabalho têm um gerenciador próprio ([](jsc:system_monitor_and_task_manager)).

Em um prompt Unix, você usa comandos:

Table: Comandos para processos

| Comando | O que faz | Onde existe |
| --- | --- | --- |
| `htop` | Mostra um medidor para cada núcleo do processador, e depois os processos em árvore. | Linux e os BSDs |
| `pstree` | Mostra só a árvore. | Linux |
| `renice 10 -p 812` | Muda a prioridade do processo 812. Vai de -20 a 19, e quanto menor o número, mais processador ele recebe. | Todo sistema Unix |
| `killall nome` | Encerra todos os processos com esse nome. | Linux e os BSDs |
| `top -S` | Mostra também os processos do próprio sistema. | FreeBSD |
| `rc-status` | Mostra os serviços, e se cada um está iniciado. | Gentoo |

A referência de Linux explica estes e os outros comandos em detalhe ([](jsc:process_tools)).

## Se algo der errado

> [!PROBLEM] Todas as janelas estão lentas.
> O que está aberto pede mais do que os processadores conseguem dar. Feche algum programa, ou use uma máquina com mais núcleos.

> [!PROBLEM] O computador cai quando você encerra um processo.
> Era um processo sem o qual o sistema não funciona. O Frames pergunta antes de encerrar um desses: aperte Cancelar, e deixe em paz os processos do próprio sistema.

> [!PROBLEM] A instalação diz que o programa precisa de 2 núcleos de processador.
> O computador só tem um. Instale o programa em um com mais núcleos, ou com dois processadores ([](jsc:workstation_computers)).

> [!SEE] jsc:programs
