---
section: frames_machine_tools
order: 223
---
# O Gerenciador de Tarefas

O Gerenciador de Tarefas mostra tudo o que está rodando na máquina e quanto cada coisa gasta: as janelas abertas, os processos, o processador (CPU), a memória e os discos. É por ele que você encerra um programa que não quer fechar, e descobre o que está deixando a máquina lenta.

```drawing jsc:desktop 97 O Gerenciador de Tarefas no Frames 10, na página Processos.
{"system":"jsc:frames_10","windows":[{"program":"jsc:task_manager","x":6,"y":6,"w":340,"h":210,"example":"machine"}],"zoom":1.5,"zoom_x":0,"zoom_y":0}
```

Ele se abre pela barra de tarefas ([](jsc:taskbar)): clique nela com o botão direito e escolha Gerenciador de Tarefas. Do Frames XP em diante, [[Ctrl]]+[[Shift]]+[[Esc]] também abre, não importa em que programa você esteja. O Frames 95 não tem essa tecla. Ele não aparece na área de trabalho nem no menu Iniciar.

## Como ele é em cada edição

Table: O Gerenciador de Tarefas em cada edição

| Edição | Como é | Páginas |
| --- | --- | --- |
| Frames 95 | Uma caixa chamada Fechar Programa, com dois avisos | Nenhuma: a caixa não tem páginas |
| Frames XP e Frames 7 | Uma janela com barra de menus e barra de status | Aplicativos, Processos, Desempenho, Rede e Energia |
| Frames 10, Frames 11 e Frames 12 | Uma janela com as páginas do lado e gráficos | Processos, Desempenho, Detalhes, Inicializar, Usuários, Memória, Serviços, Armazenamento, Rede, o processador gráfico (GPU) e Energia |

## Encerrando um programa ou um processo

1. Clicar na linha do programa ou do processo.
2. Apertar Finalizar Tarefa, ou a tecla [[Delete]]. Na lista de processos do Frames XP e do 7, o botão se chama Finalizar Processo.
3. Olhar a lista: a linha sumiu.

Encerrar uma janela fecha o programa, e o que não foi salvo nele se perde. Encerrar um processo para o script ou o serviço daquele nome. Enquanto nenhuma linha dessas está escolhida, Finalizar Tarefa fica cinza.

Os processos do próprio sistema também estão na lista, e sem alguns deles o sistema não funciona. Por isso o Frames pergunta antes: "Deseja encerrar o processo do sistema", e o nome dele. Aperte Cancelar. Se você marcar "Abandonar os dados não salvos e desligar." e apertar Desligar, o computador desliga na hora.

No Frames XP e no 7, o botão Alternar Para, na página Aplicativos, traz para a frente a janela escolhida, e o Nova Tarefa abre um programa.

## A lista de processos

A {{table}} mostra o que cada edição conta de um processo.

Table: As colunas da lista de processos

| Página | Colunas |
| --- | --- |
| Processos, no Frames XP e no 7 | Nome da Imagem, Nome de usuário, CPU e Uso de Mem. Marque "Mostrar processos de todos os usuários" para ver também os do sistema. |
| Processos, do Frames 10 em diante | Nome, Status, CPU, Memória, Disco, Rede, GPU e Uso de energia. As linhas vêm em três grupos: Aplicativos, Processos em segundo plano e Processos do Frames. |
| Detalhes, do Frames 10 em diante | Nome, PID, Status, Nome de usuário, CPU, Memória e Descrição. |

O PID é o número do processo, que alguns comandos pedem. Se um processo deixa uma dessas colunas sempre alta, é ele que está atrasando os outros ([](jsc:process_lists)).

O botão direito num processo abre um menu. Finalizar árvore de processos encerra ele e tudo o que ele abriu. Definir prioridade dá a ele uma parte maior ou menor do processador, de Tempo real até Baixa.

## Desempenho

A página Desempenho mostra o Uso da CPU e o Uso de Memória, em números e em histórico. O Uso da CPU é quanto a máquina inteira trabalhou mais ou menos no último segundo, então até um craft ou uma transferência bem rápidos aparecem.

No Frames XP e no 7, a página traz também o gráfico Uso do Arq. Pag., que é a memória e o arquivo de paginação juntos ([](jsc:swap)), com Em uso, Arquivo de paginação e Limite embaixo. A barra de status mostra a Carga de confirmação, que é o que já foi prometido aos programas, e o limite.

Do Frames 10 em diante, a página Memória conta mais. Ela desenha a memória em uso e a confirmada, e lista Em uso, Disponível, Confirmada perto do limite dela, e o Arquivo de paginação, com o tamanho e quanto dele está em uso, ou nenhum. Embaixo vem a lista No arquivo de paginação: cada programa que tem uma parte ali, e a que velocidade essa parte roda.

A página GPU, do Frames 10 em diante, mostra a carga da placa de vídeo, os quatro motores dela (3D, Cópia, Decodificação de Vídeo e Computação), a memória de vídeo e quem está usando. Cada janela ocupa um pouco dessa memória, um jogo ou um programa que desenha ocupa mais, e um modelo sendo servido é o que mais ocupa. Num computador sem gráficos aparece "Este computador não tem gráficos."

## Rede e energia

A página Rede diz se a máquina está Conectada ou não, e mostra o movimento do cabo no último minuto.

A página Energia mostra quanto as peças consomem perto do que a fonte aguenta, quanto vem da linha, em watts e em FE por tick, a temperatura do processador, e a energia que a máquina tirou da linha hoje. Cada um tem o histórico da última hora, do último dia ou dos últimos 7 dias do jogo. No Frames XP e no 7, clique na barra de status para trocar o período. Do Frames 10 em diante, os botões da página trocam.

> [!DEFINE] Processo
> Uma coisa que a máquina está rodando: um programa, um script, um serviço ou uma parte do sistema.

As Operações da rede não aparecem aqui. Quem mostra elas é o Gerenciador de Rede ([](jsc:network_manager)), e os oito estados em que uma Operação pode estar têm uma página só deles ([](jsc:operation_states)).

## Se algo der errado

> [!PROBLEM] Finalizar Tarefa está cinza.
> Antes de apertar, clique na linha de uma janela ou de um processo.

> [!PROBLEM] A caixa Fechar Programa diz "Finalizar um programa pode causar a perda de trabalho não salvo."
> Salve primeiro o seu trabalho naquele programa, e só depois encerre ele.

> [!PROBLEM] A caixa Fechar Programa diz "Finalizar o sistema reinicia a máquina."
> Escolha Cancelar, a não ser que você queira mesmo reiniciar.

> [!PROBLEM] Você encerrou um processo e o computador desligou.
> O sistema não funciona sem aquele processo. Ligue o computador de novo e não mexa nos Processos do Frames.

> [!PROBLEM] Você procurou aqui uma tarefa da rede e não achou.
> Ela está no Gerenciador de Rede ([](jsc:network_manager)).

> [!SEE] jsc:taskbar, jsc:network_manager, jsc:process_lists
