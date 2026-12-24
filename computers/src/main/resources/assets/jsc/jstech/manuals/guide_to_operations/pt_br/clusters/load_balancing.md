---
section: clusters
order: 66
---
# Balanceamento de carga

O balanceamento de carga decide para onde vai um item novo quando vários servidores poderiam guardar ele. Com os itens espalhados, nenhum servidor lota enquanto os outros estão vazios, e, se um servidor parar, só a parte dele fica fora de alcance.

> [!DEFINE] Balanceamento de carga
> Dividir os itens novos entre os servidores, para nenhum deles encher antes dos outros.

Para usar, você precisa de um Roteador de Servidores com pelo menos dois servidores numa das seções dele ([](jsc:datacenters)). Cada seção tem o seu modo de balanceamento ({{table}}). Racks sem roteador não têm nenhum.

Table: Modos de balanceamento

| Modo | O que aparece na tela | Para onde vai um item novo |
| --- | --- | --- |
| Rodízio | ROUND-ROBIN | Para o próximo servidor da vez. Cada face tem a sua própria vez. |
| Menos carregado | MENOS CARREGADO | Para o servidor com mais espaço livre, depois para o segundo com mais espaço, e assim por diante. |
| Manual | MANUAL | Para os servidores na ordem da lista, enchendo um de cada vez. |

Toda seção começa em ROUND-ROBIN. O roteador lembra em que servidor cada face parou, então cada gravação nova começa pelo seguinte. E cada gravação é dividida em partes iguais, uma para cada servidor da seção: se você guarda um stack, ele se espalha por todos.

O ROUND-ROBIN é bom para uma seção com servidores parecidos. Use MENOS CARREGADO quando alguns são bem maiores ou estão bem mais cheios que os outros, e MANUAL quando você quer encher um servidor antes de passar para o próximo.

## Como mudar o modo de uma seção

Abra o Roteador de Servidores e clique no modo, no fim da linha da seção ([](jsc:server_router)). Cada clique passa para o próximo: de ROUND-ROBIN para MENOS CARREGADO, depois MANUAL, e de volta para ROUND-ROBIN. O botão BALANCEAMENTO do Gerenciador de Cluster faz a mesma coisa ([](jsc:cluster_manager)).

O modo só vale para os itens novos. O que já está guardado fica onde está.

## Dentro de um servidor

Os modos escolhem o servidor. Dentro dele, os itens enchem um disco da baia depois do outro. Quem muda isso é o serviço Balanceador de Carga: com ele, cada gravação vai primeiro para o disco mais vazio. Instale ele no próprio servidor, como qualquer serviço ([](jsc:network_services)).

## Se algo der errado

> [!PROBLEM] Todos os itens vão para um servidor só.
> Se a seção está em MANUAL, ela enche primeiro o primeiro servidor da lista. Aperte o botão até aparecer ROUND-ROBIN ou MENOS CARREGADO.

> [!PROBLEM] Os discos da baia enchem um depois do outro.
> Rode o serviço Balanceador de Carga nesse servidor.

> [!SEE] jsc:server_router, jsc:network_services, jsc:programs
