---
section: prompt_programs_and_network
order: 245
---
# Verbos de internet: ipconfig, ping e os outros

Todo computador de uma rede tem um endereço e um hostname, e o DNS da rede responde por eles ([](jsc:addresses)). Estes verbos mostram a você os endereços deste computador, perguntam se outro responde, seguem nomes e olham portas; o MC-DOS também tem ping e nslookup.

ipconfig mostra o endereço deste computador e o gateway, ping pergunta a um computador se ele responde, nslookup pergunta ao DNS o que é um nome, e tracert mostra as redes no caminho até um computador de outra rede.

```command
id: jsc:command/frames/ipconfig
```

```command
id: jsc:command/frames/ping
```

```command
id: jsc:command/frames/nslookup
```

```command
id: jsc:command/frames/tracert
```

netstat lista as portas em que os programas deste computador escutam e as conexões que eles têm abertas ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/frames/netstat
```

sc instala um programa como serviço e o inicia, para e configura, e services.msc abre o Services, que faz o mesmo numa janela ([](jsc:services)). wf.msc abre o Frames Firewall with Advanced Security, onde as regras dizem o que pode entrar ([](jsc:firewalls)).

```command
id: jsc:command/frames/sc
```

```command
id: jsc:command/frames/services.msc
```

```command
id: jsc:command/frames/wf.msc
```

certutil -addstore Root adiciona o certificado raiz de outra rede ao repositório confiável, para que o HTTPS até os servidores dela seja confiável; o Frames 10 em diante também tem o curl, que chama uma URL e imprime a resposta ([](jsc:web_and_certificates)).

```command
id: jsc:command/frames/certutil
```

```command
id: jsc:command/frames/curl
```

## Se algo der errado

> [!PROBLEM] ping diz Ping request could not find host.
> Nenhum computador da rede tem esse nome. Confira o nome do outro computador, ou use o endereço dele, que o ipconfig mostra.
