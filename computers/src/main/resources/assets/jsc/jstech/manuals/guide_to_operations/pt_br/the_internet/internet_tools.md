---
section: the_internet
order: 160
icon: jsc:mainframe
---
# As ferramentas de internet

Cada sistema tem as ferramentas de rede que o original tinha, com as palavras delas. O livro de cada sistema traz a página de cada uma, então você as encontra onde lê sobre aquele sistema.

Table: As ferramentas

| Ferramenta | O que faz | Onde |
| --- | --- | --- |
| `ipconfig`, `ip addr`, `ifconfig` | Mostram os endereços do computador, o gateway e o servidor de nomes. | Frames; Linux; os BSDs, Solarix, PK-UX |
| `ping` | Envia quatro ecos a um computador e mede o tempo deles. | Todo sistema com rede |
| `nslookup`, `dig` | Perguntam um nome ao servidor de nomes. | Todo sistema; o dig nos sistemas Unix |
| `tracert`, `traceroute` | Mostram cada rede que uma conexão atravessa até chegar a um computador. | Frames; os sistemas Unix |
| `netstat` | Lista as portas em que os programas escutam e as conexões abertas. | Frames, Linux, FreeBSD, NetBSD, Solarix, PK-UX |
| `nc` | Confere uma porta, ou envia uma mensagem só a ela. | Linux, os BSDs, Solarix, PK-UX |
| `curl`, `wget` | Chamam uma URL, ou salvam o que ela responde. | Veja [](jsc:web_and_certificates) |

Uma chamada leva cerca de 0,4 ms dentro de uma rede, 18 ms a mais por fronteira que atravessa, e uma chamada telefônica acrescenta o atraso dos modems ([](jsc:dial_up)).

## Se algo der errado

> [!PROBLEM] O ping diz que o host não foi encontrado.
> O nome não é conhecido nesta rede. Use o nome completo de um computador de outra rede, com o domínio dele.

> [!PROBLEM] O traceroute para numa fronteira.
> A rede de lá não dá caminho a esta: não há federação, ou não há direito na porta do gateway dela.
