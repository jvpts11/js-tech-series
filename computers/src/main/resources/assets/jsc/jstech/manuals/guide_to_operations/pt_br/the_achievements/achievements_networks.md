---
section: the_achievements
order: 172
icon: jsc:mainframe
---
# Conquistas de Redes e Operações

A aba Redes e Operações acompanha a vida de uma rede: o Mainframe entrando nela, os computadores chegando, as Operações e a IQL (a linguagem de consulta da rede), o autocrafting, os portáteis e as confusões em que uma rede pode se meter. A tabela diz o que cada uma pede e o que o jogo confere. As duas primeiras você ganha só de montar a sua primeira rede, que tem uma página própria ([](jsc:first_network)).

Table: As conquistas de Redes e Operações

| Conquista | O que pede | Quando você ganha |
| --- | --- | --- |
| Redes e Operações (raiz) | Coloque um Mainframe em uma rede. | Um Mainframe entra numa rede pela primeira vez. |
| Uma Série de Tubos (tarefa) | Ligue um computador à rede de um Mainframe. | Um computador entra numa rede que tem um Mainframe. |
| SELECT \* FROM chest (tarefa) | Retire itens do armazenamento da rede com uma Operação. | Uma Operação SELECT termina. |
| DROP DATABASE production_database (tarefa) | Execute uma instrução IQL. | Uma instrução IQL que você digitou termina sem erro. |
| Configure e Esqueça (meta) | Faça um JOB de IQL rodar sozinho. | Um job de IQL roda sozinho, e a conquista vai para o operador do Mainframe. |
| Dois em Três Não É Ruim (segredo) | Faça uma Operação terminar apenas parcialmente concluída. | Uma Operação termina como PARCIAL no terminal. |
| Deadlock (segredo) | Faça uma Operação desistir de esperar por um recurso travado. | Uma Operação termina como RECURSO BLOQUEADO no terminal. |
| Receita de Sucesso (tarefa) | Codifique um padrão de crafting. | Um Codificador de Padrões codifica um padrão. |
| A Fábrica Deve Crescer (tarefa) | Termine um autocrafting. | Um autocrafting termina. |
| Machine Learning (meta) | Termine um autocrafting feito por uma máquina. | Uma máquina termina um passo de um autocrafting, ou um autocrafting faz um dos passos dele numa máquina. |
| Problemas na Cadeia de Suprimentos (desafio) | Termine um autocrafting de dez etapas ou mais. | Um autocrafting com dez etapas ou mais termina. |
| Just-in-Time (tarefa) | Coloque um Barramento de Importação e um Barramento de Exportação na mesma rede. | Você coloca um dos dois numa rede que já tem o outro. |
| Thin Client (tarefa) | Inicie um computador pela rede. | Um computador inicia um sistema que o Mirror oferece, por PXE ou HTTP Boot ([](jsc:network_boot)). |
| a/s/l? (tarefa) | Envie uma mensagem no Messenger. | Você fala alguma coisa numa sala do Messenger, num computador ou num portátil. |
| Quem Desligou o Servidor? (segredo) | Corte o último cabo entre um computador em funcionamento e seu Mainframe. | Um computador ligado perde o último caminho até um Mainframe. |
| Só Pode Haver Um (segredo) | Coloque dois Mainframes em uma rede. | Começa um conflito de rede. O chat também avisa. |
| Colapso do Modelo (desafio) | Treine um modelo que colapse, em um dataset com metade ou mais sintética. | Um treino termina com o modelo mais da metade sintético ([](jsc:ai_datasets)). |
| Pretty Fly for a Wi-Fi (tarefa) | Ligue um computador ou um portátil a um ponto de acesso. | Um computador ou um portátil se conecta por um Access Point Sem Fio. |
| Trabalho Remoto (tarefa) | Peça itens à rede num portátil. | O app de rede de um portátil pede itens à rede. |
| Foto ou Não Aconteceu (tarefa) | Tire uma foto num portátil e envie-a a um computador. | Uma foto da galeria de um portátil é gravada num computador. |
| Mineração de Dados (tarefa) | Ache um veio com o app de prospecção. | O app de prospecção acha um veio perto de você. |
| There's an App for That (tarefa) | Instale um app que um jogador fez pela loja de um portátil. | Um portátil instala um app da loja do Mirror. |
| Developers, Developers, Developers (tarefa) | Rode um app num portátil pelo Virtual Studio. | Um app mandado pelo Virtual Studio abre num portátil. |
| The Future's So Bright (tarefa) | Use óculos AR diante de uma máquina da sua rede. | Os óculos que você está usando mostram o cartão de uma máquina. |
| Look, Ma, No Monitor (tarefa) | Abra a área de trabalho de um computador no ar com os óculos AR. | Uma área de trabalho abre no ar, na sua frente. |
| Superestrada da Informação (meta) | Junte duas redes pelos seus Gateways WAN. | Dois Computadores Gateway WAN colocam a linha entre eles no ar, em federação. |
| Conversando com os Vizinhos (meta, só com ComputerCraft) | Ouça um computador do ComputerCraft por meio de um Gateway de Rede. | Um Gateway de Rede recebe uma mensagem de um computador do ComputerCraft. |

Uma Operação que você pediu conta para você. Uma Operação agendada conta para o operador do Mainframe ([](jsc:mainframes)), e um job de IQL que roda sozinho também.

A Dois em Três Não É Ruim e a Deadlock falam de duas das maneiras de uma Operação terminar. Todas elas estão em [os oito estados de uma Operação](jsc:operation_states).

A Mineração de Dados só dá para ganhar num mundo em que os minérios ficam em veios, porque o app de prospecção não acha mais nada além deles ([](jscore:veins)).

Já a Conversando com os Vizinhos só aparece com o mod ComputerCraft instalado junto com o J's Computers, e precisa de um [Gateway de Rede](jsc:network_gateway).

## Se algo der errado

> [!PROBLEM] Meus autocraftings terminam, mas a Machine Learning não aparece.
> Ela pede que uma máquina faça um passo do craft. A que vale para qualquer autocrafting é A Fábrica Deve Crescer.

> [!PROBLEM] Coloquei um barramento e a Just-in-Time não apareceu.
> Falta o outro. Ela pede um Barramento de Importação e um Barramento de Exportação na mesma rede.

> [!PROBLEM] A Conversando com os Vizinhos nem está na lista.
> Ela precisa do ComputerCraft, e de um Gateway de Rede que ouça um computador dele.

> [!SEE] jsc:what_a_network_is, jsc:what_operations_are, jsc:how_autocrafting_works
