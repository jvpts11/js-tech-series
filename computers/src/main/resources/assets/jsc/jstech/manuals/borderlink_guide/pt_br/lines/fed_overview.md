---
section: fed_lines_basics
order: 600
icon: jsc:wan_gateway
---
# Duas redes, uma linha

Uma linha de longa distância liga dois lugares que nenhum cabo comum alcançaria. Você coloca um Computador Gateway WAN em cada ponta, e a linha corre entre as portas deles. O que ela faz depende de onde estão os Mainframes.

> [!DEFINE] Computador Gateway WAN
> O computador que fica em cada ponta de uma linha de longa distância, com uma porta para a linha em cada Placa de Interface WAN dele.

> [!DEFINE] Extensão
> Uma linha de longa distância com Mainframe de um lado só: a rede se estica pela linha até o outro lugar.

> [!DEFINE] Federação
> Uma linha de longa distância com um Mainframe de cada lado: duas redes que continuam sendo duas, e trabalham juntas até onde cada uma deixar.

Se só um dos lados tem Mainframe, a linha estica a rede dele: os computadores, racks e cabos da outra ponta passam a fazer parte dela, como se um cabo só ligasse os dois lugares. Já com um Mainframe de cada lado, as duas redes se federam. Cada uma continua com o seu armazenamento, as suas Operations e o seu log, e só vê e mexe nos itens da outra até onde o gateway da outra deixar.

> [!DEFINE] Nouvell BorderLink
> O serviço do Computador Gateway WAN, que cuida das linhas de longa distância dele e diz o que cada outra ponta pode fazer aqui.

## Ligando dois lugares, passo a passo

1. Coloque um Computador Gateway WAN em cada lugar, com as peças e a energia dele ([](jsc:fed_gateway_computer)). Ligue cada um ao backbone da rede em que ele está.
2. Coloque em cada um uma Placa de Interface WAN para a mesma linha ([](jsc:fed_wan_lines)).
3. Instale um sistema em cada um, e depois o Nouvell BorderLink ([](jsc:fed_borderlink_window)).
4. Passe o cabo de longa distância de uma porta de um gateway até uma porta do outro. A primeira placa cuida da porta 1, que é a mais à esquerda quando você olha o gateway por trás.
5. Olhe o BorderLink em qualquer um dos dois: a porta deve aparecer ATIVA e, do lado, Extensão ou Federação. A luz em cima da porta também fica verde.
6. Numa federação, diga em cada lado o que o outro pode fazer ([](jsc:fed_rights_table)). Antes disso, um só enxerga o que o outro guarda, e mais nada.

## Quando um Mainframe está desligado

Um Mainframe desligado continua tendo a rede dele. A linha segue no ar como federação, com os mesmos direitos de cada lado, e a outra rede nunca pega os servidores dessa para si. Só que tudo que você pedir a essa rede fica esperando até o Mainframe dela voltar.

Uma federação nunca causa conflito de rede: isso só acontece com dois Mainframes na mesma rede.

Também dá para federar redes sem linha nenhuma, de dois jeitos: com um modem e um número de telefone, que é o jeito antigo e lento ([](jsc:dial_up)), e com uma placa da era Exa que alcança outra dimensão ([](jsc:interdimensional_links)).

> [!SEE] jsc:fed_gateway_computer, jsc:fed_rights_table, jsc:wan_gateways
