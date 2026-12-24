---
section: fed_train_parts
order: 611
---
# Trens e a logística do Create

Com o Create instalado, duas Interfaces Computacionais Portáteis, quando se acoplam, juntam o que trazem ligado atrás. Leve um cabo de longa distância da porta de um gateway até a traseira de cada uma e, enquanto elas ficarem acopladas, os dois cabos viram uma linha só. Os gateways se ligam como se fosse um cabo direto, e o BorderLink de cada porta decide o que a outra rede pode fazer.

> [!DEFINE] Interface Computacional Portátil
> Um conector para as estruturas móveis do Create: duas delas, frente a frente e a até dois blocos uma da outra, se acoplam e juntam os cabos de dados que estão atrás.

Então um trem que leva um gateway federa a rede dele com a da estação enquanto está parado na plataforma, e as duas se separam quando ele parte. Uma rede a bordo, com o seu próprio Mainframe, trabalha com a rede de cada estação, dentro do que cada porta permite. Só cuidado na hora da partida: o que ainda estiver atravessando quando o trem sair tem o mesmo fim de qualquer coisa numa linha que cai ([](jsc:fed_line_lost)).

O Uplink Logístico também enxerga o que as redes federadas deixam a sua ver, e um pacote do Create tira delas o que elas deixam a sua pegar, passando pela linha na mesma hora. As duas coisas se configuram na porta do BorderLink da rede em que os itens estão.

> [!SEE] jsc:create, jsc:fed_rights_table
