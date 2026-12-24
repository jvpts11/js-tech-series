---
section: the_internet
order: 120
icon: jsc:mainframe
---
# Portas e encaminhamento de portas

Um computador roda muitos programas ao mesmo tempo, e a porta diz com qual deles alguém quer falar: o endereço é o prédio, e a porta é o apartamento. É por portas que os programas conversam pela rede, e você escreve eles em Sigma#. Um programa escuta em uma porta, um número de 1 a 65535, e os outros se conectam a ele pelo nome ou endereço do computador mais esse número. Na biblioteca, quem faz isso são os tipos Port, Connection e Datagram ([](jsc:sigma_reference_library)). Em cada máquina, uma porta só pode ser de um programa por vez.

> [!DEFINE] Porta
> Um número em um computador, no qual um programa dele escuta, para os outros se conectarem.

Uma conexão leva valores para os dois lados, até alguém fechar. Já um datagrama é uma mensagem só, mandada para uma porta sem conexão: ninguém responde, e ela pode se perder no caminho.

Você vai precisar desta página em dois casos: quando escrever um programa que os outros chamam, e quando quiser que jogadores de outra rede cheguem em um site ou programa seu.

## Entre redes

Dentro da rede, qualquer computador alcança qualquer outro. De uma rede para outra, duas coisas ficam no caminho.

A primeira é que os endereços IPv4 são só da própria rede. Na saída, o gateway troca eles pelo endereço público, então quem está em outra rede não chega em um computador seu pelo endereço particular. Para deixar entrar, você cria uma regra de encaminhamento: ela diz a porta de fora e o protocolo (TCP ou UDP), e para qual computador e porta de dentro a chamada vai. Quem está fora se conecta no endereço público da rede, naquela porta.

> [!DEFINE] Encaminhamento de portas
> Uma regra do gateway da rede, que manda para um computador de dentro as chamadas que chegam em uma porta de fora.

Para outras redes abrirem um site do seu servidor `web01`:

1. Abra o Gerenciador de Rede, a aba Endereçamento, e nela a página Encaminhamento de portas.
2. Aperte Adicionar regra... e dê um nome para a regra.
3. Defina a porta de fora, 80 para um site, e o protocolo, TCP.
4. Defina o hostname de dentro, `web01`, e a porta dele, 80.
5. Deixe marcado Em vigor, e aperte OK.

Deu certo quando um computador da outra rede abre o seu domínio, como `ores-network.com`, e vê o site.

Com IPv6 é diferente. Os endereços valem em todo lugar, então dá para chegar em um computador pelo IPv6 dele sem regra nenhuma, e quem decide é só o firewall dele ([](jsc:firewalls)).

A segunda coisa é a permissão. A outra rede precisa deixar a sua chamar, com o direito Chamar nossos servidores do BorderLink, na porta do gateway de lá. Sem ele, toda chamada é recusada ([](jsc:wan_gateways)). Cada fronteira entre redes atrasa a chamada em um tick, e uma ligação de telefone soma o atraso dos modems.

## As ferramentas

O `netstat` lista as portas em que os programas de um computador escutam, e as conexões abertas com eles. O `nc` testa se uma porta está aberta (`nc -zv nome porta`) e também manda uma mensagem só (`nc -u nome porta palavras`). Nem todo sistema tem os dois ([](jsc:internet_tools)).

## Se algo der errado

> [!PROBLEM] Uma conexão com outra rede é recusada.
> A outra rede não dá o direito Chamar nossos servidores na porta do gateway dela, ou não encaminha essa porta para ninguém. Peça os dois, ou se conecte pelo IPv6 do computador.

> [!PROBLEM] A página Encaminhamento de portas não mostra nenhum endereço público.
> A rede ainda não tem um Gateway WAN, então ninguém de fora chega nela ([](jsc:wan_gateways)).

> [!PROBLEM] Um programa não consegue escutar na porta dele.
> Outro programa da máquina já está com ela. Pare o outro, ou escolha uma porta diferente.

> [!SEE] jsc:addresses, jsc:firewalls, jsc:web_and_certificates
