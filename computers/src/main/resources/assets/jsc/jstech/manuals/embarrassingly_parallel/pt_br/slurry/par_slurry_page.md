---
section: par_slurry_parts
order: 610
---
# Trabalhos na fila

Um supercomputador não faz nada por conta própria. Você manda um trabalho, e o Slurry, a fila da JSC Technologies, arruma os nós para ele.

> [!DEFINE] Trabalho
> Uma tarefa para um supercomputador: o tipo dela, os nós que ela ocupa e o quanto há para fazer.

Cada trabalho pede uma quantidade de nós, e o Slurry começa quando houver essa quantidade livre, por ordem de chegada. Se um não cabe, um menor que esteja atrás passa na frente, para nenhum nó ficar parado, e desse furo de fila ninguém reclama. Já o LINPACK quer a máquina inteira: ele espera todos os nós ficarem livres e segura quem vier depois.

Você manda trabalhos de dois jeitos: no prompt de qualquer computador Linux da rede com o pacote slurry instalado, ou pelo Gerenciador de Cluster. A {{table}} mostra os comandos.

Table: O Slurry num prompt do Linux

| Comando | O que ele faz |
| --- | --- |
| sbatch weather [dias] | Manda uma previsão do tempo. |
| sbatch hpl | Manda o LINPACK para o TOP500. |
| sbatch seismic <levantamento> | Faz a imagem de um levantamento sísmico. |
| sbatch train <modelo> <dataset> | Treina um modelo em 16 nós, com as placas de vídeo deles ([](jsc:hal_uses_page)). |
| squeue | Mostra a fila. |
| scancel <trabalho> | Cancela um trabalho. |

Se a rede tiver mais de um supercomputador, termine a linha do sbatch com --on e o nome do que você quer usar.

A aba Trabalhos do Gerenciador de Cluster faz a mesma coisa com botões: Reter guarda o lugar e o progresso de um trabalho, Liberar deixa ele continuar, e Cancelar acaba com ele.

Um trabalho corre conforme os nós que você dá para ele. O dobro de nós, metade do tempo. É por isso que o problema se chama embaraçosamente paralelo.

> [!PROBLEM] O sbatch diz que o trabalho não foi aceito.
> A máquina tem menos nós prontos do que ele precisa, ou não há nada para fazer, como um levantamento com um número que não existe. Digite squeue para ver quem está ocupando os nós.

> [!SEE] jsc:slurry, jsc:cluster_manager
