---
section: the_internet
order: 120
icon: jsc:mainframe
---
# Portas e redirecionamento de portas

Os programas conversam entre si pela rede por portas, e você os escreve em Σ#. Um programa Σ# escuta numa porta, um número de 1 a 65535, e outros programas se conectam a ele ali, pelo nome ou endereço do computador e esse número. Os tipos Port, Connection e Datagram da biblioteca fazem isso ([](jsc:sigma_reference_library)). Só um programa de uma máquina pode ter uma porta de cada vez.

> [!DEFINE] Porta
> Um número num computador em que um dos seus programas escuta, para os outros se conectarem.

Uma conexão leva valores nos dois sentidos até uma das pontas fechá-la. Um datagrama é uma mensagem enviada a uma porta sem conexão; ninguém responde a ele, e ele pode se perder.

## Entre redes

Dentro de uma rede todo computador alcança todos os outros. Entre redes, duas coisas ficam no caminho.

Os endereços IPv4 da rede são só dela. Na saída, o gateway os traduz para o endereço público da rede, então um computador de outra rede não alcança um deles pelo endereço particular. Uma regra de redirecionamento de porta o deixa entrar: na página Port forwarding da aba Addressing, uma regra diz uma porta de fora e o protocolo dela (TCP ou UDP), e o computador e a porta de dentro para onde ela vai. Quem chama de fora se conecta ao endereço público da rede e a essa porta.

> [!DEFINE] Redirecionamento de porta
> Uma regra do gateway de uma rede que manda as chamadas a uma das suas portas de fora para um computador de dentro.

Os endereços IPv6 são globais: um computador é alcançado pelo seu endereço IPv6 sem regra, e só o firewall dele decide ([](jsc:firewalls)).

Numa federação, a rede do outro lado também precisa deixar esta chamar. O direito Call do BorderLink, na porta do gateway de lá, permite isso; sem ele, toda chamada é recusada. Uma chamada entre redes leva um tick a mais por fronteira que atravessa, e uma chamada telefônica acrescenta o atraso dos modems.

## As ferramentas

`netstat` lista as portas em que os programas de um computador escutam e as conexões abertas com eles. `nc` confere se uma porta está aberta (`nc -zv nome porta`) e envia uma mensagem só (`nc -u nome porta palavras`).

## Se algo der errado

> [!PROBLEM] Uma conexão com outra rede é recusada.
> A rede de lá não dá o direito Call na porta do gateway dela, ou não redireciona nada nessa porta. Defina os dois, ou conecte pelo endereço IPv6 do computador.

> [!PROBLEM] Um programa não consegue escutar na sua porta.
> Outro programa da máquina já a tem. Pare esse, ou escolha outra porta.
