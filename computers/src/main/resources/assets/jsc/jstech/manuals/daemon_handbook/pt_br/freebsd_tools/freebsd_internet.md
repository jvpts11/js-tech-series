---
section: freebsd_tools
order: 341
---
# A internet pelo prompt

Todo computador de uma rede tem um endereço e um hostname, e o DNS da rede responde por eles ([](jsc:addresses)). O FreeBSD lhe dá estas ferramentas para isso, e o NetBSD, o Quince e os outros Unix deste livro têm as que os originais tinham: cada página diz quais sistemas a rodam.

ping pergunta a um computador, pelo hostname ou pelo endereço, se ele responde; nslookup e dig perguntam ao DNS o que é um nome; traceroute mostra as redes no caminho até um computador de outra rede.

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

netstat lista as portas em que os programas deste computador escutam e as conexões que eles têm abertas; nc pergunta se uma porta de outro computador está aberta, ou manda uma mensagem para ela ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/freebsd/netstat
```

```command
id: jsc:command/freebsd/nc
```

curl chama uma URL em qualquer método e imprime a resposta, e wget a salva num arquivo. certctl trust adiciona o certificado raiz de outra rede ao repositório de confiança, para que o HTTPS até os servidores dela seja confiável ([](jsc:web_and_certificates)).

```command
id: jsc:command/freebsd/curl
```

```command
id: jsc:command/freebsd/wget
```

```command
id: jsc:command/freebsd/certctl
```

pfctl carrega e mostra as regras do firewall, as do pf, como o do OpenBSD ([](jsc:firewalls)).

```command
id: jsc:command/freebsd/pfctl
```

Com uma placa de modem, ppp disca para o modem de outra rede com um rótulo de /etc/ppp/ppp.conf, e pppctl desliga ou diz com quem o modem está falando ([](jsc:dial_up)).

```command
id: jsc:command/freebsd/ppp
```

```command
id: jsc:command/freebsd/pppctl
```
