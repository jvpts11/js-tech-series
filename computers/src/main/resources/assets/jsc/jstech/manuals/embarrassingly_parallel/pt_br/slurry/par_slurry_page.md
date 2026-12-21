---
section: par_slurry_parts
order: 610
---
# Trabalhos na fila

Um trabalho pede nós; o Slurry começa-o quando houver esses nós livres, pela ordem em que os trabalhos chegaram. Um trabalho que não cabe deixa um menor que esteja atrás ir primeiro, para nenhum nó ficar parado. O LINPACK quer a máquina toda: espera por todos os nós, e segura o que vem depois dele.

Table: O Slurry num prompt Linux

| Comando | O que faz |
| --- | --- |
| sbatch weather [dias] | Envia uma previsão do tempo. |
| sbatch hpl | Envia o LINPACK para o TOP500. |
| sbatch seismic <levantamento> | Faz a imagem de um levantamento sísmico. |
| squeue | Lista a fila. |
| scancel <trabalho> | Cancela um trabalho. |

A aba Trabalhos do Gerenciador de Cluster faz o mesmo com botões: Reter guarda o lugar e o progresso de um trabalho, Liberar deixa-o continuar, Cancelar acaba com ele.

Um trabalho corre tão rápido quanto os nós que você lhe dá. O dobro dos nós, metade do tempo: é por isso que o problema se chama embaraçosamente paralelo.
