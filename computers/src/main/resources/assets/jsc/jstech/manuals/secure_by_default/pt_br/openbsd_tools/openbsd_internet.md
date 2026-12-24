---
section: openbsd_tools
order: 415
---
# ping, dig, curl, nc e ppp

Todo computador de uma rede tem um endereço e um hostname, e quem responde por eles é o DNS da rede ([](jsc:addresses)). No OpenBSD, é com estes comandos que você pergunta.

O ping pergunta a um computador, pelo hostname ou pelo endereço, se ele está lá. O nslookup e o dig perguntam ao DNS o que é um nome. E o traceroute mostra as redes que ficam no caminho até um computador de outra rede.

```command
id: jsc:command/openbsd/ping
```

```command
id: jsc:command/openbsd/nslookup
```

```command
id: jsc:command/openbsd/dig
```

```command
id: jsc:command/openbsd/traceroute
```

O nc verifica se uma porta de outro computador está aberta, ou manda uma mensagem para ela ([](jsc:ports_and_forwarding)). Já o curl chama uma URL, com o método que você quiser, e mostra a resposta ([](jsc:web_and_certificates)).

```command
id: jsc:command/openbsd/nc
```

```command
id: jsc:command/openbsd/curl
```

Com uma placa de modem, o ppp disca para o modem de outra rede, usando um dos rótulos de /etc/ppp/ppp.conf, e o pppctl desliga a chamada ou diz com quem o modem está falando ([](jsc:dial_up)).

```command
id: jsc:command/openbsd/ppp
```

```command
id: jsc:command/openbsd/pppctl
```

> [!SEE] jsc:addresses, jsc:names_and_domains, jsc:openbsd_pf
