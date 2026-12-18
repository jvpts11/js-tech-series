---
section: the_internet
order: 110
icon: jsc:mainframe
---
# Nomes e domínios

O Mainframe é o servidor de nomes da sua rede, por isso você chega a um computador pelo nome dele. Ele responde a todo computador que pergunta por um nome, como faz um servidor DNS, e as ferramentas de rede perguntam a ele: `nslookup`, `dig` e `ping` por nome ([](jsc:internet_tools)).

> [!DEFINE] Domínio
> Um nome sob o qual os computadores de uma rede são alcançados de qualquer lugar, como `ores-network.com`.

## O domínio da própria rede

Toda rede responde por `<nome>.com`, feito do nome dela: uma rede chamada Ores Network é `ores-network.com`. Uma rede ainda sem nome usa `net-` e uma forma curta da sua identidade. Cada computador é alcançado pelo seu hostname sob ele, `pc-3fa2c1.ores-network.com`, e o domínio sozinho chega ao endereço público da rede, ou ao Mainframe enquanto ela não tem um.

## Domínios próprios

Na página DNS da aba Addressing, Add domain dá outro domínio à rede. Com Name every computer in it marcado, todo computador também é alcançado sob esse domínio, pelo hostname. Add name define um nome num domínio:

Table: Os tipos de nome

| Tipo | Para onde aponta |
| --- | --- |
| A | Um endereço IPv4. |
| AAAA | Um endereço IPv6. |
| CNAME | Outro nome, que é procurado por sua vez, até oito vezes. |

`www.shop.com` definido como CNAME de `shop-server` manda para o segundo os navegadores que pedem o primeiro.

## Entre redes

Um nome curto, um hostname sozinho, chega só aos computadores da própria rede. Um nome completo chega aos computadores de toda rede que esta alcança: federada por um WAN Gateway, por discagem ou entre dimensões. Uma rede sozinha vê só os próprios nomes.

Quando duas redes que esta alcança reivindicam o mesmo domínio, nenhuma responde por ele, e o log de eventos diz isso.

## Se algo der errado

> [!PROBLEM] Um nome não resolve a partir de outra rede.
> Use o nome completo, com o domínio. Confira se as duas redes estão federadas e se o nome está definido na página DNS da rede dona dele.

> [!PROBLEM] Um domínio parou de responder.
> Duas redes que esta alcança o reivindicam. Remova-o de uma delas.
