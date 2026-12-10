---
section: fed_lines_basics
order: 600
icon: jsc:wan_gateway
---
# Duas redes, uma linha

Uma linha de longa distância junta dois lugares que nenhum cabo juntaria: você põe um WAN Gateway Computer em cada ponta, e a linha corre entre as suas portas. O que a linha faz depende de onde estão os Mainframes.

> [!DEFINE] WAN Gateway Computer
> O computador em cada ponta de uma linha de longa distância, com uma porta para a linha para cada uma das suas WAN Interface Cards.

> [!DEFINE] Extensão
> Uma linha de longa distância com um Mainframe de um lado só: a rede alcança, pela linha, o outro lugar.

> [!DEFINE] Federação
> Uma linha de longa distância com um Mainframe de cada lado: duas redes que continuam duas, e trabalham uma com a outra até onde cada uma deixa.

Com um Mainframe de um lado só, a linha estende essa rede: os computadores, racks e cabos da outra ponta entram nela, como se um cabo corresse entre os dois lugares. Com um Mainframe de cada lado, as duas redes se federam. Cada uma fica com o seu próprio armazenamento, as suas próprias Operations e o seu próprio log; cada uma vê e move os itens da outra só até onde o gateway da outra deixa.

Uma federação nunca causa um conflito de rede: isso só vem de dois Mainframes na mesma rede.

> [!DEFINE] Nouvell BorderLink
> O serviço do próprio WAN Gateway Computer, que leva as suas linhas de longa distância e diz o que cada outro lado pode fazer aqui.

> [!SEE] jsc:fed_gateway_computer, jsc:fed_rights_table, jsc:wan_gateways
