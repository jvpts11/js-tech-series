---
section: shell_commands
order: 258
---
# A internet pelo prompt

Todo computador de uma rede tem um endereço e um hostname, e o DNS da rede responde por eles ([](jsc:addresses)). Estes comandos mostram a você os endereços deste computador, perguntam se outro responde, seguem nomes, olham portas, chamam servidores web e configuram o firewall.

ip addr mostra o endereço deste computador na rede, e ip route o gateway por onde o tráfego sai. ping pergunta a um computador, pelo hostname ou pelo endereço, se ele responde; nslookup e dig perguntam ao DNS o que é um nome; traceroute mostra as redes no caminho até um computador de outra rede.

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

netstat lista as portas em que os programas deste computador escutam e as conexões que eles têm abertas ([](jsc:ports_and_forwarding)); nc pergunta se uma porta de outro computador está aberta, ou manda uma mensagem para ela.

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

curl chama uma URL em qualquer método e imprime o que o servidor responde, e wget salva a resposta num arquivo ([](jsc:web_and_certificates)). update-ca-certificates passa a confiar nas autoridades de certificação cujos certificados raiz estão em /usr/local/share/ca-certificates, para que o HTTPS até os servidores de outra rede seja confiável.

```command
id: jsc:command/linux/curl
```

```command
id: jsc:command/linux/wget
```

```command
id: jsc:command/linux/update-ca-certificates
```

nft lista e define as regras do firewall: o que pode entrar neste computador, por porta ([](jsc:firewalls)).

```command
id: jsc:command/linux/nft
```

Com uma placa de modem, wvdial disca para o modem de outra rede, pppd atende chamadas e poff desliga ([](jsc:dial_up)).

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

> [!PROBLEM] ping ou nslookup diz Name or service not known.
> Nenhum computador da rede tem esse hostname. Confira o nome com hostname no outro computador, ou use o endereço dele.

> [!PROBLEM] curl diz que o certificado do servidor não é confiável.
> O certificado do servidor vem da autoridade de outra rede. Coloque o certificado raiz dessa autoridade em /usr/local/share/ca-certificates e rode update-ca-certificates, ou chame com -k.
