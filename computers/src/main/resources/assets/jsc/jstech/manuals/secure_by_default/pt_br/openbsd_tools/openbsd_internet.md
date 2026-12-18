---
section: openbsd_tools
order: 415
---
# ping, dig, curl, nc e ppp

Todo computador de uma rede tem um endereço e um hostname, e o DNS da rede responde por eles ([](jsc:addresses)). No OpenBSD você pergunta por eles com estes comandos.

ping pergunta a um computador, pelo hostname ou pelo endereço, se ele responde; nslookup e dig perguntam ao DNS o que é um nome; traceroute mostra as redes no caminho até um computador de outra rede.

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

nc pergunta se uma porta de outro computador está aberta, ou manda uma mensagem para ela ([](jsc:ports_and_forwarding)); curl chama uma URL em qualquer método e imprime a resposta ([](jsc:web_and_certificates)).

```command
id: jsc:command/openbsd/nc
```

```command
id: jsc:command/openbsd/curl
```

Com uma placa de modem, ppp disca para o modem de outra rede com um rótulo de /etc/ppp/ppp.conf, e pppctl desliga ou diz com quem o modem está falando ([](jsc:dial_up)).

```command
id: jsc:command/openbsd/ppp
```

```command
id: jsc:command/openbsd/pppctl
```
