---
section: desktop_apps
order: 81
icon: jsc:monitor
---
# O Monitor do Sistema e o Gerenciador de Tarefas

Estes dois programas mostram o que a máquina está fazendo. O Monitor do Sistema só mostra: as peças do computador, e quanto da memória, dos gráficos e do armazenamento já está em uso. Já o Gerenciador de Tarefas lista o que está rodando e deixa você encerrar um programa. Os dois vêm com a área de trabalho, então não precisa instalar nada.

## O Monitor do Sistema

O Monitor do Sistema fica entre os programas da área de trabalho. Ele acompanha a máquina enquanto ela trabalha, e os números mudam junto com a carga. É nele que você olha quando um programa reclama de falta de memória, ou antes de comprar uma peça nova.

A {{table}} mostra as partes do Monitor do Sistema.

Table: Partes do Monitor do Sistema

| Parte | O que mostra |
| --- | --- |
| Processador | O nome do processador, o conjunto de instruções e a velocidade dele. |
| Memória | Quantos megabytes estão em uso e o total, quantos estão livres, e o swap, com quanto dele já foi usado. Embaixo, quanto cada programa ocupa. |
| Gráficos | A memória de vídeo em uso e a carga da placa. Sem uma placa, aparece "sem GPU". |
| Armazenamento | Quantos programas estão instalados, e cada disco. O disco do sistema vem marcado (sistema). |
| Energia e Temperatura | Quanto as peças consomem, quanto a linha fornece e o calor do processador, cada um com um pequeno gráfico do período que você escolher no menu. |

## O Gerenciador de Tarefas

Clique com o botão direito em uma parte vazia do painel, a barra que mostra as janelas abertas, e escolha Gerenciador de Tarefas. Ele não está no Menu Iniciar nem na área de trabalho. Do Frames XP em diante, [[Ctrl]]+[[Shift]]+[[Esc]] também abre ele. Em um Quince, ele é o Forçar Encerrar..., no menu da fruta. Cada área de trabalho tem o seu próprio gerenciador, então a cara dele depende do sistema.

A {{table}} mostra o Gerenciador de Tarefas em cada área de trabalho.

Table: O Gerenciador de Tarefas por área de trabalho

| Área de trabalho | Como ele é |
| --- | --- |
| Frames 95 e os sistemas da Quince | Uma caixa pequena com os programas abertos. No Frames 95 ela se chama Fechar Programa. |
| Frames XP, Frames 7 e CDE | Cinco abas, com um menu e uma barra de status. |
| Frames 10, 11 e 12 | Uma barra do lado, gráficos e uma tabela larga. |
| Áreas de trabalho do Linux | O monitor da própria área de trabalho, chamado Monitor do Sistema. |

No Frames XP as abas são Aplicativos, Processos, Desempenho, Rede e Energia. A aba Desempenho mostra o uso do processador e da memória, em números e em um histórico, e a placa de vídeo, se tiver uma. A aba Rede diz se a máquina está Conectado ou Não conectado, e mostra a atividade do link no último minuto. A aba Energia mostra o consumo, a linha e a temperatura, cada um com o seu histórico ([](jsc:task_manager)).

A aba Desempenho do Frames XP mostra também o Uso do Arq. Pag., que é o que os programas guardam no arquivo de paginação. A barra de status mostra a Carga de confirmação: quanto de memória já foi prometido aos programas, comparado com a memória e o arquivo de paginação juntos. Do Frames 10 em diante a página Memória mostra o mesmo, e ainda diz quais programas têm uma parte no arquivo de paginação e a que velocidade essa parte roda ([](jsc:swap)).

A {{table}} mostra os botões do Gerenciador de Tarefas.

Table: Botões do Gerenciador de Tarefas

| Botão | O que faz |
| --- | --- |
| `Finalizar Tarefa` | Fecha a janela ou o programa selecionado. |
| `Finalizar Processo` | Encerra o processo selecionado, na lista de processos. |
| `Alternar Para` | Traz a janela selecionada para a frente. |

Para fechar um programa que não quer fechar sozinho:

1. Clique com o botão direito no painel e abra o Gerenciador de Tarefas.
2. Selecione a janela ou o programa na lista.
3. Se o programa ainda responde, salve antes o que você estava fazendo nele.
4. Aperte Finalizar Tarefa para uma janela, ou Finalizar Processo para um processo.

A lista de processos também mostra os do próprio sistema. Antes de encerrar um que o sistema não pode perder, o Frames pergunta, e avisa que o computador desliga na hora. Diga que não, a menos que você queira mesmo reiniciar ([](jsc:process_lists)).

## Se algo der errado

> [!PROBLEM] O botão Finalizar Tarefa continua cinza.
> Selecione antes uma janela, ou a linha de um programa.

> [!PROBLEM] Você encerrou um processo e o computador caiu.
> O sistema precisava dele. Ligue o computador de novo e, da próxima vez, encerre o programa que está aberto, e não o processo do sistema.

> [!PROBLEM] O programa fechou, e o que você fez nele sumiu.
> Encerrar um programa não salva nada. A caixa do Frames 95 até avisa: "Finalizar um programa pode causar a perda de trabalho não salvo."

> [!SEE] jsc:programs, jsc:help_on_a_computer, jsc:swap
