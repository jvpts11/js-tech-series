---
section: wifi_start_basics
order: 500
icon: jsc:standard_access_point
---
# O que é o Wi-Fi aqui

O Wi-Fi é a sua própria rede, só que pelo ar: com ele, um computador ou um celular entra na rede sem precisar de cabo. Quem faz isso é um access point ligado na rede por cabo, que leva ela a todo computador com placa Wi-Fi, a todo Quince com Wi-Fi na placa lógica, a todo notebook da era Legacy em diante, e a todo celular, PDA e tablet que estiver ao alcance dele. E quem entra na rede assim faz tudo o que faria por cabo: pega itens do armazenamento, roda Operações, lê a ajuda e instala programas do Mirror ([](jsc:mirror)).

> [!DEFINE] Wi-Fi
> A conexão da rede pelo ar, que sai de um access point ligado por cabo e chega aos aparelhos que estão ao alcance dele.

> [!DEFINE] Access Point Sem Fio
> O aparelho que distribui a rede dele para os computadores com placa Wi-Fi e os portáteis ao alcance.

> [!DEFINE] Placa Wi-Fi
> Uma placa de expansão que coloca um computador pequeno na rede por um access point, no lugar do cabo.

O Wi-Fi é a conexão de uma rede só, e nada além disso. Ele nunca junta duas redes: para isso existe um gateway WAN, com uma linha própria ([](jsc:wan_gateways)). O Mainframe e os racks continuam no cabo, e o próprio access point só entra na rede pelo cabo dele.

O Wi-Fi chegou na era Legacy. Na Vintage não existe nada disso: nem access point, nem placa, nem portátil.

A {{table}} mostra os cinco padrões.

Table: Os cinco padrões

| Era | Padrão | Alcance | Velocidade |
| --- | --- | --- | --- |
| Legacy | 802.11b/g | 24 blocos | 4 itens por tick |
| Transition | 802.11n | 32 blocos | 16 itens por tick |
| Standard | 802.11ac | 48 blocos | 64 itens por tick |
| Advanced | Wi-Fi 6 | 64 blocos | 128 itens por tick |
| Exa | Wi-Fi 8 | 80 blocos | 256 itens por tick |

## Como este livrinho anda

Antes de tudo, você precisa de uma rede funcionando ([](jsc:first_network)). Depois, você deve:

1. Fazer um access point na bancada da era dele, e instalar no cabo da rede ([](jsc:wifi_mounting)).
2. Dar um nome e uma senha para o Wi-Fi da rede, se não quiser deixar ele aberto ([](jsc:wifi_name_and_password)).
3. Colocar uma placa em cada computador que vai entrar e que não tem Wi-Fi próprio ([](jsc:wifi_card_list)).
4. Escolher o Wi-Fi uma vez em cada computador e em cada portátil. Daí em diante eles entram sozinhos.

Os capítulos seguintes mostram como cada sistema e cada portátil se conecta, com cada tela desenhada do jeito que ela aparece para você.

> [!SEE] jsc:wireless, jsc:wifi_four_points, jsc:wifi_name_and_password
