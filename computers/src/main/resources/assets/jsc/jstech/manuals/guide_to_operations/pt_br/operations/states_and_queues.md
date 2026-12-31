---
section: operations
order: 135
icon: jsc:mainframe
---
# Filas e placas de vídeo

Uma fila é uma pista por onde passa uma Operação de cada vez. Então o número de filas diz quantas Operações a sua rede consegue tocar ao mesmo tempo. O Mainframe tem uma fila para os processadores dele, todos juntos, e mais uma para cada placa de vídeo. Com três placas de vídeo, por exemplo, são quatro filas trabalhando ao mesmo tempo.

É por isso que uma placa de vídeo vale o espaço que ocupa num Mainframe, mesmo sem desenhar nada na tela. Se muita gente, muitos barramentos e muitos crafts usam a sua rede ao mesmo tempo, coloque mais placas de vídeo. Já se o que demora é um pedido só, bem grande, o que ajuda é um processador mais rápido ([](jsc:mainframes)).

> [!DEFINE] motor
> O programa do Mainframe que lê o IQL e planeja o trabalho da rede.

Os Subframes da mesma rede também emprestam as filas das placas de vídeo deles, mas só se rodarem o mesmo motor que o Mainframe. Com um motor diferente, eles não emprestam nenhuma ([](jsc:subframes)).

> [!DEFINE] itens por tick (it/t)
> Quantos itens uma fila, ou o Mainframe inteiro, move em um tick do jogo.

Cada fila tem a sua velocidade, medida em itens por tick (it/t). A dos processadores anda na capacidade deles. A de uma placa de vídeo anda na menor entre duas velocidades: a capacidade dos processadores e a da própria placa. Uma placa fraca, ou encaixada em um slot antigo, deixa a fila dela mais lenta.

A {{table}} mostra a velocidade de cada fila.

Table: A velocidade de cada fila

| Fila | Velocidade |
| --- | --- |
| A dos processadores | A capacidade dos processadores. |
| A de cada placa de vídeo | A menor entre a capacidade dos processadores e a velocidade da placa. |

Uma fila não tira velocidade da outra. Uma segunda placa de vídeo abre mais uma pista, só que não deixa a primeira mais rápida.

O ritmo do Mainframe inteiro também é o menor entre dois números. Um é a capacidade de orquestração, que é quantos itens por tick o Mainframe consegue mover junto com os Subframes dele. O outro é o buffer da memória RAM, que é quanto ele consegue ter em mãos ao mesmo tempo, também em itens por tick ([](jsc:memory)).

Na página Operations do Gerenciador de Rede, você vê cada fila e o que ela está fazendo, e na página Hardware, a capacidade de orquestração, em itens por tick ([](jsc:network_manager)). Alguns trabalhos não ocupam fila nenhuma, porque o Mainframe só espera por eles: o passo de uma máquina no autocrafting ([](jsc:how_autocrafting_works)), e o treino e o uso de um modelo de IA ([](jsc:ai_statements)).

Dá para trocar uma placa de vídeo com o Mainframe ligado, sem perder trabalho nenhum. O número de filas muda na hora, e as Operações continuam rodando.

## Se algo der errado

> [!PROBLEM] A rede parece lenta.
> Olhe primeiro para o Mainframe. As placas de vídeo dele decidem quantas Operações rodam ao mesmo tempo, e os processadores e a memória decidem com que velocidade ([](jsc:mainframes)). Se a aba Processos mostra Operações na fila, faltam filas. Se mostra uma só, rodando há muito tempo, falta velocidade.

> [!PROBLEM] Você colocou uma placa de vídeo, e nada ficou mais rápido.
> A placa abre mais uma fila, e não acelera as outras. A diferença só aparece quando várias Operações rodam ao mesmo tempo.

> [!SEE] jsc:operation_states, jsc:priorities
