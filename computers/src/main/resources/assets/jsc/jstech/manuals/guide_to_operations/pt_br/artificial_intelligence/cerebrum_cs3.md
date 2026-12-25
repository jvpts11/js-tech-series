---
section: artificial_intelligence
order: 20
icon: jsc:cerebrum_cs3
---
# O Cerebrum CS-3

O Cerebrum Systems CS-3 é uma unidade do Rack de IA da era Advanced, com três baias de altura: um wafer inteiro de núcleos, que nunca foi cortado em dies, com 44 GB de memória no próprio wafer. Para um modelo que cabe nele, não existe nada mais rápido. Quem monta ele é a bancada Advanced ([](jsc:electronics_workbench)), a partir do Cerebrum WSE-3, um wafer inteiro que a Linha de Encapsulamento fecha como um motor só ([](jsc:chip_factory_machines)).

Sozinho ele não faz nada: precisa de um Servidor de IA rodando no mesmo rack, de uma CDU de Rack e da água do rack ([](jsc:ai_racks)). Tendo isso, é só colocar ele no rack, sem configurar nada.

O CS-3 empresta o wafer dele aos Servidores de IA do rack, dividido por igual entre os que estiverem rodando. Enquanto o modelo couber na memória do wafer, esses servidores treinam e geram mais rápido do que com qualquer placa. Um modelo maior tem os pesos trazidos de fora do wafer, e aí a velocidade cai para a parte dele que o wafer guarda, mas nunca abaixo de um décimo. Com dois CS-3 no rack, são dois wafers emprestados.

A refrigeração dele é a água, pelo CDU do rack: sem um CDU de rack, ele fica parado, e o Neural Manager avisa você. Enquanto algum servidor estiver usando ele, o CS-3 puxa 7.500 W da linha e solta tudo isso em calor no rack.

## Se algo der errado

> [!PROBLEM] O Neural Manager diz que o CS-3 está parado.
> O rack dele não tem uma CDU de Rack. Coloque uma, e leve água até o topo do rack.

> [!PROBLEM] Um modelo grande roda devagar nos servidores de um rack com CS-3.
> O modelo é maior que os 44 GB do wafer. Coloque um segundo CS-3, ou carregue um modelo menor.

> [!SEE] jsc:ai_racks, jsc:neural_manager
