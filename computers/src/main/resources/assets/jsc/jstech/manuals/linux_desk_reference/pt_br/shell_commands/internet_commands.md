---
section: shell_commands
order: 258
---
# A internet pelo prompt

Estes comandos descobrem por que dois computadores não estão se entendendo, e chamam os servidores web da sua rede. Todo computador de uma rede tem um endereço e um hostname, e quem responde por eles é o DNS da rede, o serviço que conhece os nomes ([](jsc:addresses)). Os comandos já vêm com o sistema, e a maioria só existe enquanto o computador está numa rede.

As páginas daqui são as do Linux. A {{table}} diz como cada um se chama nos outros sistemas.

Table: As mesmas ferramentas em cada sistema

| Para ver | Linux | Os BSDs | Solarix, PK-UX e UNIX System V |
| --- | --- | --- | --- |
| Os seus próprios endereços | `ip addr` | `ifconfig` | `ifconfig -a` |
| Se um computador responde | `ping` | `ping` | `ping` |
| O que é um nome | `nslookup, dig` | `nslookup, dig` | `nslookup, dig` |
| As portas em uso | `netstat` | `netstat` | `netstat` |
| As regras do firewall | `nft` | `pfctl`, e `ipfstat` no NetBSD | não tem |

Quando um computador não responde, vá perguntando do mais perto para o mais longe:

1. Digite ip addr. Ele mostra o endereço deste computador; se o shell não encontra o ip, o computador não está em rede nenhuma.
2. Digite ping e o hostname do outro computador, como ping vault. Se ele responde, o nome e o caminho estão certos.
3. Digite nslookup e o nome, se o ping não conhece ele. Aparece o endereço que o DNS tem para esse nome.
4. Digite nc -zv, o nome e uma porta, para saber se algum programa de lá escuta nela.

## Endereços e nomes

O ip addr mostra o endereço deste computador na rede, e o ip route, o gateway por onde o tráfego dele sai. O ping pergunta a um computador, pelo hostname ou pelo endereço, se ele responde; o nslookup e o dig perguntam ao DNS o que é um nome; e o traceroute mostra as redes no caminho até um computador de outra rede.

```command
id: jsc:command/linux/ip
```

```command
id: jsc:command/linux/ping
```

```command
id: jsc:command/linux/nslookup
```

```command
id: jsc:command/linux/dig
```

```command
id: jsc:command/linux/traceroute
```

## As portas

Uma porta é uma entrada numerada do computador, em que um programa fica escutando ([](jsc:ports_and_forwarding)). O netstat lista as portas em que os programas deste computador escutam e as conexões que eles têm abertas; o nc pergunta se uma porta de outro computador está aberta, ou manda uma mensagem só para ela.

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

## Os servidores web

O curl chama uma URL em qualquer método e mostra o que o servidor responde, e o wget salva a resposta num arquivo ([](jsc:web_and_certificates)). O UNIX System V e o PK-UX não têm nenhum dos dois. O update-ca-certificates passa a confiar nas autoridades de certificação cujos certificados raiz estão em /usr/local/share/ca-certificates, e aí o HTTPS para os servidores de outra rede funciona.

```command
id: jsc:command/linux/curl
```

```command
id: jsc:command/linux/wget
```

```command
id: jsc:command/linux/update-ca-certificates
```

## O firewall e o modem

O nft lista e define as regras do firewall: o que pode entrar neste computador, porta por porta ([](jsc:firewalls)).

```command
id: jsc:command/linux/nft
```

Com uma placa de modem no computador, o wvdial liga para o modem de outra rede, o pppd atende as chamadas, e o poff desliga. O número para discar vai antes no arquivo /etc/wvdial.conf ([](jsc:dial_up)).

```command
id: jsc:command/linux/wvdial
```

```command
id: jsc:command/linux/pppd
```

```command
id: jsc:command/linux/poff
```

## Se algo der errado

> [!PROBLEM] O shell não encontra o ip, o ping ou o netstat.
> O computador não está em rede nenhuma, ou o sistema dele chama a ferramenta por outro nome, como mostra a tabela. Digite net para ver se ele tem rede.

> [!PROBLEM] O ping diz Name or service not known, ou o nslookup diz Non-existent domain.
> Nenhum computador da rede tem esse hostname. Confira o nome digitando hostname no outro computador, ou use o endereço dele. Um computador de outra rede precisa do nome completo, com o domínio ([](jsc:names_and_domains)).

> [!PROBLEM] O ping acha o computador, mas nenhum eco volta.
> Ele está desligado, então ligue ele. Se ele responde ao ping mas não ao nc, nenhum programa escuta naquela porta, ou um firewall fecha ela ([](jsc:firewalls)).

> [!PROBLEM] O curl diz SSL certificate problem: unable to get local issuer certificate.
> O certificado do servidor vem da autoridade de outra rede. Coloque o certificado raiz dela em /usr/local/share/ca-certificates e digite update-ca-certificates, ou chame com -k para aceitar assim mesmo.

> [!SEE] jsc:network_commands, jsc:internet_tools, jsc:addresses
