---
section: supercomputing
order: 10
icon: jsc:supercomputer_rack
---
# Slurry, a fila de trabalhos

Tudo em que um supercomputador trabalha é um trabalho na fila do Slurry: uma previsão do tempo, o LINPACK para o TOP500, a imagem de um levantamento sísmico, uma consulta grande. Cada trabalho pede alguns nós; o Slurry começa-o quando houver esses nós livres.

> [!DEFINE] Trabalho
> Uma porção de trabalho para um supercomputador: o seu tipo, os nós que ocupa e quanto há para fazer.

> [!DEFINE] Preenchimento
> Começar um trabalho pequeno à frente de um grande que espera por nós, para nenhum nó ficar parado.

Os trabalhos começam pela ordem em que foram enviados. Um trabalho que não cabe deixa começar antes um menor que esteja atrás. O LINPACK ocupa a máquina toda: espera que todos os nós fiquem livres, e nada atrás dele começa até ele começar.

Um trabalho corre tão rápido quanto os seus nós: a velocidade de cada nó pronto (o seu Rpeak, vezes 0,7 pelo que de fato alcança) vezes quantos ocupa. Os nós ocupados num trabalho são contados na HBW Interface; um nó que sai da máquina atrasa o trabalho. Os nós que um trabalho ocupa trabalham a todo o vapor, por isso os seus racks aquecem: sem a refrigeração líquida do Supercomputer Rack, um rack quente atrasa os seus nós, e um que superaquece os desliga até esfriar.

Table: O que um trabalho pode ser

| Tipo | O que faz | Nós |
| --- | --- | --- |
| WEATHER | Calcula o tempo vários dias à frente ([](jsc:weather_forecasts)) | os que forem pedidos |
| HPL | O LINPACK, que põe a máquina no TOP500 ([](jsc:top500)) | a máquina toda |
| SEISMIC | Faz a imagem de um levantamento sísmico, camada a camada ([](jsc:seismic_survey_station)) | pelo quadrado: 4 a 48 |
| IQL | Uma consulta de um milhão de linhas ou mais, repartida pelos nós ([](jsc:parallel_queries)) | até 32 |

Você envia e acompanha trabalhos de duas maneiras. No Gerenciador de Cluster, a aba Trabalhos lista a fila, retém, libera e cancela um trabalho, e envia um novo ([](jsc:server_groups)). Num prompt Linux com o pacote slurry instalado, os comandos abaixo fazem o mesmo.

Table: O Slurry no prompt

| Comando | O que faz |
| --- | --- |
| sbatch weather [dias] [--on nome] | Envia uma previsão do tempo. |
| sbatch hpl [--on nome] | Envia o LINPACK. |
| sbatch seismic <levantamento> [--on nome] | Faz a imagem de um levantamento pelo seu número. |
| squeue | Lista todos os trabalhos: o seu número, tipo, nós, estado, tempo e o que fazem. |
| scancel <trabalho> | Cancela um trabalho. |

Um trabalho retido guarda o seu lugar e o seu progresso; liberado, continua de onde parou.

> [!PROBLEM] O sbatch diz "o trabalho não foi aceite".
> A máquina tem menos nós prontos do que o trabalho precisa, ou não há nada em que trabalhar (não existe esse levantamento).

> [!SEE] jsc:supercomputers, jsc:hbw_interface, jsc:server_groups
