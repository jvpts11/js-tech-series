---
section: the_internet
order: 160
icon: jsc:mainframe
---
# As ferramentas de internet

São os comandos que mostram por que dois computadores não estão se entendendo. Cada sistema tem as ferramentas de rede que o original tinha, com os nomes de lá, e você não precisa instalar nenhuma. É só digitar no prompt do computador que está com problema. A página completa de cada uma está no livro do sistema dela ([](jsc:library)).

Table: As ferramentas

| Ferramenta | O que faz | Onde existe |
| --- | --- | --- |
| `ipconfig`, `ip addr`, `ifconfig` | Mostram os endereços do computador, o gateway e o servidor de nomes. | Frames; Linux; os BSDs, Solarix, PK-UX, UNIX System V |
| `ping` | Manda quatro ecos para um computador e mede o tempo de cada um. | Todo sistema com rede |
| `nslookup`, `dig` | Perguntam por um nome ao servidor de nomes. | Todo sistema; o dig, nos sistemas Unix |
| `tracert`, `traceroute` | Mostram todas as redes por onde uma conexão passa até chegar a um computador. | Frames; os sistemas Unix |
| `netstat` | Lista as portas em que os programas escutam e as conexões abertas. | Frames, Linux, os BSDs, Solarix, PK-UX, UNIX System V |
| `nc` | Testa uma porta, ou manda uma mensagem só para ela. | Linux, os BSDs, Solarix, PK-UX |
| `curl`, `wget` | Chamam uma URL, ou salvam o que ela responde. | Veja [](jsc:web_and_certificates) |

## Como achar um problema, passo a passo

Imagine que uma página do computador `web01` não abre. Faça uma pergunta por vez, começando pelo que está mais perto:

1. Digite `ipconfig`, `ip addr` ou `ifconfig -a`. Este computador tem um endereço? Se não tem, ele não está em nenhuma rede.
2. Digite `ping web01`. Se ele responde, o nome existe e o computador está ligado.
3. Digite `nslookup web01`, se o ping não achar o nome. Ele diz qual endereço o servidor de nomes tem para ele.
4. Digite `nc -zv web01 80`. Ele diz se a porta 80 está aberta. Se está fechada, nenhum programa escuta ali, ou tem um firewall no meio do caminho ([](jsc:firewalls)).
5. No próprio web01, digite `netstat`. Ele lista as portas em que os programas de lá escutam.

Uma chamada leva cerca de 0,4 ms dentro da rede, mais 18 ms para cada fronteira entre redes que ela atravessa, e uma ligação de telefone soma o atraso dos modems ([](jsc:dial_up)).

## Se algo der errado

> [!PROBLEM] O prompt não conhece o comando.
> Algumas ferramentas só existem enquanto o computador está em uma rede, e cada sistema usa os próprios nomes. Confira o cabo, e depois a tabela acima.

> [!PROBLEM] O ping diz que não encontrou o host.
> Esta rede não conhece esse nome. Para um computador de outra rede, use o nome completo, com o domínio.

> [!PROBLEM] O traceroute para em uma fronteira.
> A rede de lá não deixa a sua entrar: elas não estão federadas, ou falta um direito na porta do gateway dela.

> [!SEE] jsc:addresses, jsc:names_and_domains, jsc:ports_and_forwarding
