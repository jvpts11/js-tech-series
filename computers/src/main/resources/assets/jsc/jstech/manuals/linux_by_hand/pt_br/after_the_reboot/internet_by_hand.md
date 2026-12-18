---
section: after_the_reboot
order: 332
---
# A internet num sistema montado à mão

Um sistema instalado à mão entra na rede como qualquer outro: num cabo de dados ele tem um endereço e um hostname, e o DNS da rede responde por ele ([](jsc:addresses)). As ferramentas que você usa são as que todo Linux tem.

ip addr e ip route mostram o endereço e o gateway; ping pergunta a um computador se ele responde; nslookup e dig perguntam ao DNS; traceroute mostra o caminho até outra rede.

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

netstat lista as portas em escuta e as conexões abertas, e nc testa uma porta de outro computador ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

curl e wget chamam servidores web; update-ca-certificates passa a confiar na autoridade de certificação de outra rede ([](jsc:web_and_certificates)). nft configura o firewall ([](jsc:firewalls)).

```command
id: jsc:command/linux/curl
```

```command
id: jsc:command/linux/wget
```

```command
id: jsc:command/linux/update-ca-certificates
```

```command
id: jsc:command/linux/nft
```

Com uma placa de modem, wvdial disca, pppd atende e poff desliga ([](jsc:dial_up)).

```command
id: jsc:command/linux/wvdial
```

```command
id: jsc:command/linux/pppd
```

```command
id: jsc:command/linux/poff
```
