---
section: the_internet
order: 180
icon: jsc:ici_card
shows: [jsc:ici_card]
---
# Ligações entre dimensões

Uma linha de longa distância termina na própria dimensão. Se você quer federar uma rede com outra de outra dimensão, as duas precisam de um WAN Gateway Computer com uma Interdimensional Communication Interface, uma placa Exa que ocupa uma porta do gateway; um gateway mais antigo a aceita com o slot limitado à própria velocidade.

> [!DEFINE] Interdimensional Communication Interface
> A placa de um WAN Gateway que liga a sua porta, por endereço, a um gateway de outra dimensão e federa as duas redes.

No BorderLink, escolha a porta da placa, digite o endereço da outra rede em Link to (o IPv4 público dela, o domínio ou o nome, como `nether-works.com`) e Link. A porta interdimensional do gateway de lá atende quando está ligada e não está ligada a outro lugar, ou quando está ligada de volta a esta rede. Com a ligação de pé, as duas redes ficam federadas nas duas dimensões, como uma linha as federa: os direitos do BorderLink valem de cada lado, os itens passam e os programas chamam os servidores uns dos outros.

Table: Uma ligação entre dimensões

| Velocidade | Espera em cada chamada | Energia enquanto ligada |
| --- | --- | --- |
| 512 itens por tick, ou a velocidade do gateway se for menor | 20 ticks | 1,6 kW em cada ponta |

Os dois gateways precisam estar carregados. Um gateway num chunk que não está carregado é uma ligação caída: o BorderLink diz isso, o log de eventos registra, e a ligação volta quando o chunk carrega, o que um Anchor Card garante. Unlink, ou um endereço vazio, deixa a porta atendendo quem discar para ela.

Algumas dimensões são marcadas contra essas ligações: nenhuma ligação chega a elas nem sai delas. O J's Space marca a Lua, Marte e o espaço; um modpack pode marcar outras.

## Se algo der errado

> [!PROBLEM] O BorderLink diz que nada responde ao endereço.
> Nenhuma rede usa esse endereço. Confira o nome, ou use o IPv4 público da rede, que aparece na aba Addressing dela.

> [!PROBLEM] A porta diz NO LINK, e a dimensão de lá é marcada contra elas.
> Nenhuma ligação entre dimensões chega àquela dimensão. Use uma dimensão que não seja marcada.

> [!PROBLEM] A ligação caiu: o chunk do gateway de lá não está carregado.
> Mantenha esse chunk carregado com um Anchor Card no gateway de lá, ou visite-o.
