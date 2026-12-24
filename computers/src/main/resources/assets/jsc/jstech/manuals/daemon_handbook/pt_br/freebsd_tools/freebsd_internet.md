---
section: freebsd_tools
order: 341
---
# A internet pelo prompt

Todo computador de uma rede tem um endereço e um hostname, e quem responde por eles é o DNS da rede ([](jsc:addresses)). O FreeBSD traz estas ferramentas para isso. O NetBSD, os sistemas da Quince e os outros Unix deste livro têm as que os originais deles tinham, e a página de cada comando diz em quais sistemas ele roda.

O ping pergunta se um computador responde, pelo hostname ou pelo endereço. O nslookup e o dig perguntam ao DNS quem é um nome. E o traceroute mostra por quais redes você passa até chegar a um computador de outra rede.

```command
id: jsc:command/freebsd/ping
```

```command
id: jsc:command/freebsd/nslookup
```

```command
id: jsc:command/freebsd/dig
```

```command
id: jsc:command/freebsd/traceroute
```

O netstat lista as portas em que os programas deste computador escutam, e as conexões abertas. O nc pergunta se uma porta de outro computador está aberta, ou manda uma mensagem para ela ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/freebsd/netstat
```

```command
id: jsc:command/freebsd/nc
```

O curl chama uma URL com qualquer método e escreve a resposta, e o wget salva ela num arquivo. O certctl trust acrescenta o certificado raiz de outra rede aos confiáveis, para o HTTPS dos servidores dela ser aceito ([](jsc:web_and_certificates)).

```command
id: jsc:command/freebsd/curl
```

```command
id: jsc:command/freebsd/wget
```

```command
id: jsc:command/freebsd/certctl
```

O pfctl carrega e mostra as regras do firewall, que é o pf, o mesmo do OpenBSD ([](jsc:firewalls)).

```command
id: jsc:command/freebsd/pfctl
```

Com uma placa de modem, o ppp disca para o modem de outra rede usando um rótulo de /etc/ppp/ppp.conf, e o pppctl desliga ou diz com quem o modem está falando ([](jsc:dial_up)).

```command
id: jsc:command/freebsd/ppp
```

```command
id: jsc:command/freebsd/pppctl
```

## Se algo der errado

> [!PROBLEM] O ping não tem resposta de um computador que você sabe que está ligado.
> Os dois não estão na mesma rede, ou um firewall no caminho está barrando. Pergunte o nome ao DNS com nslookup, e veja as regras com pfctl -sr ([](jsc:firewalls)).

> [!PROBLEM] Os comandos dizem que este computador não está em nenhuma rede.
> Nem cabo nem wi-fi ligam ele à rede de um Mainframe. Faça isso primeiro ([](jsc:first_network), [](jsc:freebsd_wifi)).

> [!SEE] jsc:internet_tools, jsc:internet_commands
