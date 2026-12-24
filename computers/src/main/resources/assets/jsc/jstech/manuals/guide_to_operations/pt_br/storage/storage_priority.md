---
section: storage
order: 120
icon: jsc:disk_vaultis_trench_20m
---
# Prioridade de armazenamento

Quando a rede vai guardar itens, ela precisa decidir onde. É para isso que serve a prioridade de armazenamento: o lugar de maior prioridade enche primeiro. Você só precisa se preocupar com ela se tiver um Barramento de Armazenamento Externo na rede ([](jsc:external_storage_bus)), porque é com ela que você diz se aquele baú enche antes ou depois dos discos. E não confunda com a prioridade de uma Operação ([](jsc:states_and_queues)), que serve para colocar os trabalhos em ordem.

> [!DEFINE] Prioridade de armazenamento
> O número que diz em que ordem os armazenamentos enchem. O maior enche primeiro, e o armazenamento da própria rede conta como prioridade 0.

## Quando os itens entram

É isto o que a rede faz:

1. Olha o espaço livre de cada armazenamento, e pula os que não aceitam aquele item.
2. Coloca os itens no de maior prioridade, até o espaço dele acabar.
3. Se dois tiverem a mesma prioridade, escolhe o mais rápido, e depois o que tiver mais espaço.
4. Manda o que sobrou para o próximo da ordem, e grava tudo.

Alguns itens voltam primeiro para o servidor de onde saíram, se couberem lá. É assim com o resultado de um craft ([](jsc:asking_for_a_craft)).

## Quando os itens saem

Para tirar itens a ordem é outra: primeiro o armazenamento mais rápido e, entre os iguais, o mais cheio.

Table: Latência de leitura dos discos da rede

| Disco | Latência de leitura |
| --- | --- |
| Disco rígido (HDD) | 10 ticks |
| SSD | 3 ticks |
| NVMe (non-volatile memory express) | 1 tick |

> [!DEFINE] Latência de leitura
> Quantos ticks um armazenamento demora para começar a entregar os itens. Quanto menos, mais rápido.

Esses são os valores de fábrica, e dá para mudar eles na configuração do mod.

## A prioridade nos barramentos

O único que tem prioridade de armazenamento é o Barramento de Armazenamento Externo, e só da Standard em diante. Os seus servidores contam sempre como 0, e a rede de armazenamento de outro mod, quando está ligada à sua, conta como -1 ([](jsc:ae2_and_refined_storage)). No barramento você escolhe um valor de -99 a 99, na linha PRIORIDADE da janela dele ([](jsc:bus_window)). O mesmo número também decide qual barramento pega um item primeiro, quando mais de um quer ([](jsc:bus_keep_max_and_priority)).

Com prioridade negativa, o barramento enche depois do armazenamento da rede. Com positiva, enche antes. E em 0 ele também acaba ficando para depois, porque qualquer disco é mais rápido que um barramento.

## Lendo e gravando mais rápido

Uma placa de cache de leitura, a Vaultis Cache da era, num slot de expansão do servidor, diminui a latência de leitura dos discos dele, e quanto mais nova a era, maior o corte ([](jsc:raid_arrays)). O serviço Cache Preditivo corta mais 15%, ou 20% se tiver um modelo de previsão. Os dois se somam.

Já dentro de um servidor, o serviço Balanceador de Carga muda a ordem em que os discos são gravados: os itens novos vão para o disco mais vazio, em vez de encher um disco de cada vez ([](jsc:network_services)).

## Se algo der errado

> [!PROBLEM] O barramento não tem opção de prioridade.
> A prioridade só existe da Standard em diante. Use um Barramento de Armazenamento Externo da Standard ou mais novo.

> [!SEE] jsc:external_storage_bus, jsc:states_and_queues, jsc:network_services
