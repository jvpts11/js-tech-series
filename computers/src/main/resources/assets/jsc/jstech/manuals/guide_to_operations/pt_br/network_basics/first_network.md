---
section: network_basics
order: 96
icon: jsc:mainframe
shows: [jsc:mainframe, jsc:server_rack, jsc:server, jsc:standard_router, jsc:fibre_cable, jsc:gigabit_cable, jsc:personal_computer]
---
# Sua primeira rede

Esta é a menor rede que já serve para alguma coisa: você guarda itens nela por um computador, os servidores tomam conta deles, e você pede de volta quando precisar.

```scene
{"balloons": [{"detail": "É ele que comanda a rede. O cabo de backbone entra por qualquer lado dele.", "number": 1, "part": {"x": 1, "y": 0, "z": 1}, "text": "O Mainframe"}, {"detail": "Vai do roteador até o Mainframe.", "number": 2, "part": {"x": 3, "y": 0, "z": 1}, "text": "O cabo de backbone"}, {"detail": "Recebe o cabo de acesso de um lado e o de backbone do outro.", "number": 3, "part": {"x": 5, "y": 0, "z": 1}, "text": "O roteador"}, {"detail": "Vai do computador até o roteador.", "number": 4, "part": {"x": 6, "y": 0, "z": 1}, "text": "O cabo de acesso"}, {"detail": "O cabo de acesso entra na parte de trás dele.", "number": 5, "part": {"x": 6, "y": 0, "z": 2}, "text": "O Computador Pessoal"}], "blocks": [{"data": "{VisualFlags:7}", "state": "jsc:mainframe[facing=south,optical=true]", "x": 1, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,4144,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 3, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:fibre_cable\"}],Links:[I;0,8240,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 4, "y": 0, "z": 1}, {"state": "jsc:standard_router", "x": 5, "y": 0, "z": 1}, {"data": "{Wires:[{cable:\"jsc:gigabit_cable\"}],Links:[I;6168,0,0,0,0,0,0,0,0]}", "state": "jscore:cable", "x": 6, "y": 0, "z": 1}, {"state": "jsc:personal_computer[facing=south]", "x": 6, "y": 0, "z": 2}], "caption": "Um Mainframe, um roteador, cabos de dados e um Computador Pessoal: a menor rede possível. Arraste para ver por trás.", "height": 120}
```

## O que você precisa ter

1. Um Mainframe e as peças dele: uma placa-mãe MTX, uma fonte, processadores, memória, um disco e uma placa de vídeo ([](jsc:mainframes)).
2. Um Rack de Servidores e pelo menos um servidor montado, com discos para as baias dele ([](jsc:server_racks)).
3. Um computador para você usar: um Computador Pessoal já funcionando, com sistema e monitor ([](jsc:first_computer)).
4. Um roteador, o cabo de backbone e o cabo de acesso, todos da mesma era ([](jsc:data_cables)).
5. A mídia de instalação de um sistema para o Mainframe, como o MC-NET, e dois módulos da era dele: um Módulo de E/S, com uma unidade que leia essa mídia, e um Módulo de Console, que é a tela dele ([](jsc:mainframe_modules)). Os discos dos sistemas aparecem em construções abandonadas ([](jsc:abandoned_buildings)), e o Programador também vende ([](jsc:computer_villagers)).
6. Energia para o Mainframe, para o rack e para o computador ([](jsc:power_supplies)).

## Montando a rede

1. Montar o Mainframe e colocar as peças nele.
2. Levar energia até ele: basta encostar em qualquer face um cabo que traga energia, seja J's Energy ou FE. O Rack de Servidores e o seu Computador Pessoal recebem energia do mesmo jeito, por qualquer face. Já o roteador e o repetidor não precisam de energia.
3. Encaixar os dois módulos num lado do Mainframe, primeiro o Módulo de E/S, e usar um Cabo Periférico no Módulo de Console, que liga um ao outro. Para a tela funcionar, o Mainframe precisa de uma placa de vídeo.
4. Ligar o Mainframe pelo botão de energia, que fica na soleira dele, no meio da frente. Depois, colocar a mídia de instalação no Módulo de E/S, sentar no Módulo de Console e instalar o sistema como em qualquer computador ([](jsc:installing)). Sem sistema, o Mainframe não roda nada.
5. Colocar o Rack de Servidores no chão, montar um servidor nele e colocar os discos nas baias do servidor. Instalar um sistema no servidor também: sem um, ele não guarda nada ([](jsc:storage_servers)).
6. Ligar o Mainframe ao rack com o cabo de backbone da era deles: HBW na Legacy, Fibra Óptica na Standard. No rack, o backbone entra por trás. E a fibra tem duas exigências: ela só entra no Mainframe se ele tiver uma Placa de Rede Óptica ([](jsc:expansion_cards)), e só entra no rack se houver uma Interface de Fibra Óptica montada nele ([](jsc:rack_equipment)).
7. Colocar um roteador e ligar seu Computador Pessoal a ele com o cabo de acesso, Ethernet ou Gigabit ([](jsc:routers)). Esse cabo entra na parte de trás do computador, e em nenhuma outra face. Depois, passar o backbone do roteador até o Mainframe: dos cabos de dados, o Mainframe só aceita o backbone, por isso um computador pequeno sempre chega até ele por um roteador.
8. No computador, abrir o programa Rede ([](jsc:network_interactor)). Os itens que você colocar vão para os discos dos servidores, e os que você pedir voltam para você.

O Mainframe se liga a qualquer cabo de backbone que encoste em qualquer lado dele, então leve o cabo até o lado que estiver mais perto. A única exceção é a fibra, que precisa da placa, como dito antes.

E como saber se deu certo? A tela de montagem do Mainframe mostra ONLINE e VINCULADO ([](jsc:network_identity)), e o comando net, no prompt do seu computador, diz que o mainframe está presente e conta os seus servidores.

É só isso. Daqui para a frente, o resto é mais do mesmo: mais racks para guardar mais coisa, mais computadores na linha de acesso, e um Computador de Crafting quando você quiser autocrafting ([](jsc:crafting_computers)).

## Se algo der errado

> [!PROBLEM] Um computador não está na rede.
> O cabo dele passou do alcance, ou é de uma era que o roteador não aceita. Coloque um repetidor no caminho, ou um roteador da era mais nova.

> [!PROBLEM] O programa Rede diz "○ Mainframe offline".
> Não há nenhum Mainframe na rede do computador. Siga os cabos do computador até o Mainframe ([](jsc:data_cables)) e veja se o Mainframe está ligado.

> [!PROBLEM] Nada entra no armazenamento, e toda Operação é recusada.
> O Mainframe está sem sistema, e sem sistema ele não aceita Operação nenhuma. Instale um ([](jsc:installing)).

> [!PROBLEM] A rede funciona, mas não tem espaço para os seus itens.
> Nenhum servidor dela tem disco, ou o rack está fora da rede. Coloque discos nas baias do servidor, veja se a chave da baia dele está ligada e se o backbone chega na parte de trás do rack ([](jsc:server_racks)).

> [!PROBLEM] A fibra não se liga ao Mainframe nem ao rack.
> Coloque uma Placa de Rede Óptica nos slots de placa do Mainframe ([](jsc:expansion_cards)) e monte uma Interface de Fibra Óptica no rack ([](jsc:rack_equipment)).

> [!PROBLEM] O Mainframe não liga quando você aperta o botão.
> Ou ele está sem energia, ou a montagem dele não é válida. Encoste um cabo de energia em qualquer face dele ([](jsc:power_supplies)), depois clique no gabinete, longe do botão, e confira as peças na tela de montagem ([](jsc:mainframes)).

> [!PROBLEM] O cabo de acesso encosta no computador, mas não se liga a ele.
> Um Computador Pessoal só recebe esse cabo na parte de trás. Leve o cabo até a face oposta à frente dele.
