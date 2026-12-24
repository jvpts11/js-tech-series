---
section: the_internet
order: 110
icon: jsc:mainframe
---
# Nomes e domínios

Na sua rede você chama um computador pelo nome, e quem sabe qual endereço é de cada nome é o Mainframe. Ele responde a qualquer computador que pergunta, como faz um servidor DNS (Domain Name System), e é para ele que as ferramentas de rede perguntam: `nslookup`, `dig` e o `ping` por nome ([](jsc:internet_tools)). Isso já funciona sozinho desde o começo. Você só precisa vir aqui quando quiser nomes seus, como um endereço para um site.

> [!DEFINE] Domínio
> Um nome pelo qual os computadores de uma rede são achados de qualquer lugar, como `ores-network.com`.

## O domínio da própria rede

Toda rede responde por `<nome>.com`, tirado do nome dela: a rede Ores Network é `ores-network.com`. Uma rede que ainda não tem nome usa `net-` e um pedaço da identidade dela. O nome da rede você escolhe no Gerenciador de Rede ([](jsc:network_identity)).

Cada computador é achado pelo hostname dele junto com o domínio, como em `pc-3fa2c1.ores-network.com`. O domínio sozinho leva ao endereço público da rede ou, se ela ainda não tem um, ao Mainframe.

## Domínios seus

A página DNS, na aba Endereçamento do Gerenciador de Rede, é onde a rede ganha outros domínios e nomes:

1. Aperte Adicionar domínio... e digite o nome que quiser, com o final que quiser, menos o `.com` que já é o nome de outra rede. Não custa nada.
2. Marque Nomear também cada computador sob este domínio, se quiser que todos os computadores sejam achados por ele, pelo hostname de cada um.
3. Escolha o domínio na lista e aperte Adicionar nome... para criar um nome dentro dele.
4. Escreva o nome, o tipo e para onde ele aponta:

Table: Os tipos de nome

| Tipo | Para onde aponta |
| --- | --- |
| A | Um endereço IPv4. |
| AAAA | Um endereço IPv6. |
| CNAME | Outro nome, que por sua vez também é procurado, até oito vezes. |

Por exemplo, se `www.shop.com` é um CNAME de `shop-server`, o navegador que pedir o primeiro vai parar no segundo. Para saber se um nome responde, digite `nslookup` e o nome em qualquer prompt da rede.

## Entre redes

Um nome curto, só com o hostname, só vale dentro da própria rede. Com o nome completo você chega aos computadores de todas as redes que a sua alcança, por um Gateway WAN, por internet discada ou entre dimensões. Uma rede sozinha só enxerga os próprios nomes.

Se duas redes que a sua alcança usam o mesmo domínio, nenhuma das duas responde por ele, e o log de eventos avisa.

## Se algo der errado

> [!PROBLEM] Um nome não responde a partir de outra rede.
> Use o nome completo, com o domínio. Confira se as duas redes estão federadas, e se o nome existe na página DNS da rede que é dona dele.

> [!PROBLEM] Adicionar domínio responde que o domínio vem com o nome de outra rede.
> Aquele `.com` já é da outra rede. Escolha outro nome, ou o mesmo com outro final.

> [!PROBLEM] Um domínio parou de responder.
> Duas redes que a sua alcança dizem que ele é delas. Tire o domínio de uma das duas.

> [!SEE] jsc:addresses, jsc:websites, jsc:browsers
