---
section: mc_net_terminal
order: 111
icon: jsc:monitor
---
# MC-NET, o terminal de rede

O MC-NET é o sistema operacional do terminal de rede. Ele não tem área de trabalho: no lugar dela, mostra a rede na tela inteira. É um sistema da era Vintage, feito pela Nouvell ([](jsc:eras)), que ocupa 8 MB no disco e precisa de só 2 MB de RAM, então roda até no menor dos computadores. Por isso ele costuma ser a escolha para o primeiro Mainframe, que não trabalha sem um sistema ([](jsc:mainframes)), e para os servidores de um rack.

Em troca, você fica sem uma área de trabalho e sem os programas dela. O Gerenciador de Rede, por exemplo, só roda em um sistema com janelas ([](jsc:network_manager)). No MC-NET, quem faz esse papel é o prompt.

Ele só pode ser instalado por uma mídia de instalação, como o MC-DOS e o UNIX System V ([](jsc:installing)). A mídia é um disquete, então o computador precisa de uma Unidade de Disquete ([](jsc:drives)). Quem vende é o Programador, desde o primeiro nível, o Novato ([](jsc:computer_villagers)). E os Mainframes das construções abandonadas e das Aldeias em Rede já rodam o MC-NET ([](jsc:abandoned_buildings)).

O MC-NET já vem com o Interactor, que ocupa a tela toda com o armazenamento da rede, o trabalho dela e o prompt ([](jsc:interactor_screen)). Sem o Interactor, sobra só o prompt, como em um Linux sem área de trabalho.

> [!DEFINE] MC-NET
> O sistema operacional Vintage do terminal de rede, que mostra o Interactor na tela inteira.

> [!DEFINE] espaço operacional
> A tela cheia que um sistema desenha em volta do prompt, com o armazenamento e o trabalho dele. Um sistema sem um espaço desses é só um prompt.

Num Computador Gateway WAN, o Nouvell BorderLink traz o espaço operacional dele, que fica no lugar do Interactor, com Portas, Log e Console no menu lateral ([](jsc:wan_gateways)).

## Se algo der errado

> [!PROBLEM] A tela mostra só um prompt.
> Falta o Interactor, e a tela avisa: "Nenhum espaço operacional está instalado." Coloque o disco do Interactor em uma unidade ligada ao computador, digite install interactor e aperte [[Enter]].

> [!PROBLEM] O computador roda o MC-NET, mas diz que não está em nenhuma rede.
> Ligue ele a um roteador com o cabo de acesso, ou, se ele for o Mainframe, ligue ao backbone ([](jsc:first_network)).

> [!SEE] jsc:interactor_screen, jsc:mc_net_commands
