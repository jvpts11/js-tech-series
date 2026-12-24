---
section: the_internet
order: 180
icon: jsc:ici_card
shows: [jsc:ici_card]
---
# Ligações entre dimensões

Uma linha de longa distância não sai da dimensão em que está. Para federar a sua rede com uma de outra dimensão, como a base no Overworld com a fazenda no Nether, as duas precisam de um Computador Gateway WAN com uma Interdimensional Communication Interface. É uma placa da era Exa que ocupa uma porta do gateway. Um gateway mais antigo também aceita ela, só que na velocidade do slot dele ([](jsc:wan_gateways)).

> [!DEFINE] Interdimensional Communication Interface
> A placa de um Gateway WAN que liga uma porta dele, pelo endereço, a um gateway de outra dimensão, e federa as duas redes.

## Como ligar duas redes

Cada lado precisa ter a sua própria rede, com um Mainframe, e um Computador Gateway WAN com a placa e o BorderLink rodando ([](jsc:fed_borderlink_window)).

1. Coloque a placa em um slot de expansão de cada gateway.
2. Em um dos dois, abra o BorderLink e escolha a porta da placa.
3. Em Ligar a, digite o endereço da outra rede: o IPv4 público, o domínio ou o nome dela, como `nether-works.com`.
4. Aperte Ligar. Aparecem os números da ligação, com Ligado a e o nome da outra rede.

A porta do outro gateway atende se estiver ligada e livre, ou se já estiver apontando de volta para esta rede, então só um dos dois precisa chamar. Com a ligação no ar, as duas redes ficam federadas, como se fosse por uma linha: os direitos do BorderLink valem em cada lado, os itens passam, e os programas de uma chamam os servidores da outra.

Table: Uma ligação entre dimensões

| Velocidade | Espera em cada chamada | Energia enquanto está ligada |
| --- | --- | --- |
| 512 itens por tick, ou a velocidade do gateway, se for menor | 20 ticks | 1,6 kW em cada ponta |

Os dois gateways precisam estar carregados. Se o chunk de um deles descarrega, a ligação cai: o BorderLink avisa, o log de eventos registra, e ela volta quando o chunk carrega. Uma Placa de Ancoragem de Rede mantém o chunk sempre carregado. Se você apertar Desligar, ou deixar o endereço vazio, a porta fica livre para atender quem chamar.

Algumas dimensões são marcadas contra essas ligações, e nenhuma entra nem sai delas. O J's Space marca a Lua, Marte e o espaço, e um modpack pode marcar outras.

## Como fazer

A placa é feita na bancada Exa ([](jsc:electronics_workbench)).

```recipes
type: jsc:exa_electronics
making: jsc:ici_card
```

## Se algo der errado

> [!PROBLEM] O BorderLink diz que nada responde ao endereço.
> Nenhuma rede tem esse endereço. Confira o nome, ou use o IPv4 público da rede, que está na aba Endereçamento dela.

> [!PROBLEM] A porta mostra SEM LINK, e a outra dimensão é marcada contra elas.
> Nenhuma ligação chega àquela dimensão. Use uma que não seja marcada.

> [!PROBLEM] A ligação caiu porque o chunk do outro gateway não está carregado.
> Coloque uma Placa de Ancoragem de Rede naquele gateway para manter o chunk carregado, ou vá até lá.

> [!PROBLEM] A ligação caiu porque o outro gateway não responde.
> A porta interdimensional dele está desligada ou ocupada, ou o BorderLink não está rodando lá. Vá conferir.

> [!PROBLEM] Ele diz que a outra rede está nesta dimensão.
> Esta placa só liga dimensões diferentes. Junte as duas redes com uma linha de longa distância.

> [!SEE] jsc:wan_gateways, jsc:addresses
