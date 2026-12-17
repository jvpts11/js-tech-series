---
section: desktop_apps
order: 89
icon: jsc:monitor
---
# Os processos e o que os programas pedem

Cada sistema lista os seus próprios processos: os do sistema, os que estão em segundo plano, e um processo para cada janela que você abriu. Cada um tem a sua parcela dos processadores, a sua memória, o seu disco e a sua rede.

Cada programa pede a sua parcela. Um jogo mantém o chip gráfico ocupado, um estúdio o disco, um minerador o motor de Computação do chip gráfico. Uma máquina com pouco para o que está aberto deixa cada janela mais lenta; um programa profissional, como o desenhador de litografia, pede dois núcleos de processador antes de instalar.

## Onde vê-los

- O Gerenciador de Tarefas do Frames 10 e do 11 agrupa os processos em aplicativos, processos em segundo plano e processos do Frames, com o seu uso de energia. Finalizar tarefa encerra um, Finalizar árvore de processos o encerra com o que ele iniciou, Definir prioridade muda a sua parcela. As suas páginas de Desempenho mostram os motores 3D, Cópia, Decodificação de Vídeo e Computação do chip gráfico, o tempo ativo e de resposta do disco, e a memória em cache.
- Num prompt Unix, `htop` mostra um medidor para cada núcleo do processador e os processos em árvore; `pstree` a árvore sozinha; `renice` muda a prioridade de um processo; `killall` encerra cada processo de um nome. O `top -S` do FreeBSD mostra também os processos do próprio sistema, e o `rc-status` do Gentoo os seus serviços.

> [!PROBLEM] Todas as janelas estão lentas.
> O que está aberto pede mais do que os processadores dão: feche um programa, ou use uma máquina com mais núcleos.

> [!SEE] jsc:programs
