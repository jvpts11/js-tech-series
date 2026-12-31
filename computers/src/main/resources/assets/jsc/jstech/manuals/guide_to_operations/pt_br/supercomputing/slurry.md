---
section: supercomputing
order: 10
icon: jsc:supercomputer_rack
---
# Slurry, a fila de trabalhos

Tudo o que um supercomputador faz é um trabalho na fila do Slurry: uma previsão do tempo, o LINPACK para o TOP500, a imagem de um levantamento sísmico, uma consulta gigante. Você manda o trabalho, e o Slurry cuida do resto: separa os nós, começa quando eles ficam livres e mostra o quanto já andou. Então, antes de tudo, você precisa de um supercomputador na rede, com os nós ligados ([](jsc:supercomputers)).

> [!DEFINE] Trabalho
> Uma tarefa para um supercomputador: o tipo dela, os nós que ela usa e quanto há para fazer.

> [!DEFINE] Preenchimento de lacunas
> Começar um trabalho pequeno antes de um grande que ainda espera nós, para nenhum nó ficar parado.

## Mandando um trabalho

Alguns programas mandam sozinhos: o Weather, a Estação de Levantamento Sísmico e as consultas gigantes colocam o trabalho na fila por você. Para mandar e acompanhar por conta própria, existem dois jeitos:

1. No Gerenciador de Cluster, em um Computador de Gerenciamento de Cluster ([](jsc:cluster_manager)). A aba Trabalhos mostra a fila, retém, libera e cancela um trabalho, e o botão Enviar trabalho... manda um novo.
2. No prompt de qualquer computador da rede com Linux e com o pacote slurry instalado ([](jsc:programs)). Os comandos da {{table}} fazem a mesma coisa, menos reter um trabalho.

Table: O Slurry no prompt

| Comando | O que faz |
| --- | --- |
| sbatch weather [dias] [--on nome] | Manda uma previsão do tempo para esse tanto de dias. Sem o número, são cinco dias, com 8 nós ([](jsc:weather_forecasts)). |
| sbatch hpl [--on nome] | Manda o LINPACK. |
| sbatch seismic <survey> [--on nome] | Faz a imagem de um levantamento, pelo número dele. |
| sbatch train <model> <dataset> [nodes] [--on nome] | Treina um modelo com um dataset, em 16 nós, se você não disser outro número. O modelo vai pelo nome, esteja o arquivo dele onde estiver na rede, e o dataset pelo caminho do arquivo no computador em que você digita. |
| squeue | Lista todos os trabalhos: o número, o tipo, os nós, o estado, o tempo e no que cada um trabalha. |
| scancel <job> | Cancela um trabalho. |

O nome depois de --on é o do supercomputador, como SC-1. Sem ele, o trabalho vai para o primeiro da rede. O sbatch responde "Trabalho em lote" e o número do trabalho, e a partir daí ele aparece no squeue.

## Os tipos de trabalho

Table: O que um trabalho pode ser

| Tipo | O que faz | Nós |
| --- | --- | --- |
| WEATHER | Calcula o tempo dos próximos dias ([](jsc:weather_forecasts)) | quantos você pedir, até 48 |
| HPL | O LINPACK, que põe a máquina no TOP500 ([](jsc:top500)) | a máquina toda |
| SEISMIC | Faz a imagem de um levantamento sísmico, camada por camada ([](jsc:seismic_survey_station)) | conforme o quadrado: de 4 a 48 |
| IQL | Uma consulta de um milhão de linhas ou mais, dividida entre os nós ([](jsc:parallel_queries)) | até 32 |
| TRAIN | Treina um modelo de inteligência artificial nos nós e nas placas de vídeo deles ([](jsc:ai_datasets)) | quantos você pedir |

## Como a fila anda

Os trabalhos começam na ordem em que chegaram. Se um não cabe nos nós livres, um menor que esteja atrás dele pode passar na frente. A exceção é o LINPACK, que quer a máquina inteira: ele espera todos os nós ficarem livres, e ninguém que está atrás começa antes dele.

Quem dá a velocidade de um trabalho são os nós: a de cada nó pronto (o Rpeak dele, vezes 0,7, que é o que ele alcança de verdade) vezes quantos ele usa. A Interface HBW mostra quantos nós estão ocupados, e um nó que sai da máquina deixa o trabalho mais lento. Os nós ocupados trabalham no máximo, então os racks esquentam. Sem a refrigeração líquida do Rack de Supercomputador, um rack quente deixa os nós mais lentos, e um que superaquece desliga eles até esfriar.

Um trabalho retido guarda o lugar e o que já fez, e quando é liberado continua de onde parou. A fila fica salva com o mundo, e mostra também os últimos 20 trabalhos que terminaram.

## Se algo der errado

Quando um trabalho não é aceito, o sbatch diz que o envio falhou e por quê, e o Gerenciador de Cluster dá o mesmo motivo.

> [!PROBLEM] O motivo começa com "Nós necessários".
> A máquina tem menos nós do que o trabalho precisa, ou menos nós ligados, e a linha mostra quantos são de cada. Mande para uma máquina maior com --on, coloque mais nós, ou peça menos: uma previsão com menos dias, um treino em menos nós.

> [!PROBLEM] O motivo é que nenhum nó da máquina está no ar.
> O LINPACK mede a máquina como ela está, e não há nada rodando nela. Ligue os nós, e confira se cada um tem um sistema.

> [!PROBLEM] Um treino não é aceito.
> Não há um modelo com esse nome na rede, ou não há um dataset nesse caminho do seu computador. Também pode ser que o modelo já tenha aprendido esse dataset inteiro, e aí faltam amostras novas nele. E o mesmo modelo com o mesmo dataset não entra duas vezes enquanto o primeiro trabalho espera ou roda.

> [!PROBLEM] O comando não existe.
> O computador não roda Linux, ou está sem o pacote slurry. Instale pelo Mirror, ou pelo pendrive dele ([](jsc:programs)).

> [!PROBLEM] Um trabalho fica esperando, e o squeue diz quantos dos nós dele estão prontos.
> Há menos nós ligados do que ele pediu. Ligue os outros, ou cancele e mande um menor.

> [!PROBLEM] Um trabalho aparece como FALHOU.
> A Interface HBW do supercomputador dele foi quebrada. Colocada de novo, ela vira outra máquina, então mande o trabalho mais uma vez.

> [!SEE] jsc:supercomputers, jsc:hbw_interface, jsc:server_groups
