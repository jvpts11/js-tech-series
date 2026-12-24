---
section: after_the_reboot
order: 332
---
# A internet em um sistema feito à mão

Um sistema instalado à mão entra na rede igual a qualquer outro: ligado em um cabo de dados, ele ganha um endereço e um hostname, e o DNS da rede responde por ele ([](jsc:addresses)). Não tem nada para configurar, e as ferramentas daqui já vêm com o sistema. São as mesmas de todo Linux, e servem para descobrir por que dois computadores não se falam ([](jsc:internet_tools)).

O ip addr e o ip route mostram o endereço e o gateway. O ping pergunta a um computador se ele responde. O nslookup e o dig consultam o DNS, e o traceroute mostra o caminho até outra rede. Comece pelo ip addr: um computador sem endereço não está em rede nenhuma.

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

O netstat lista as portas que os programas estão escutando e as conexões abertas, e o nc testa uma porta de outro computador ([](jsc:ports_and_forwarding)).

```command
id: jsc:command/linux/netstat
```

```command
id: jsc:command/linux/nc
```

O curl e o wget acessam servidores web. O update-ca-certificates faz o computador confiar na autoridade certificadora de outra rede ([](jsc:web_and_certificates)), e o nft configura o firewall ([](jsc:firewalls)).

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

Com uma placa de modem, o wvdial disca, o pppd atende e o poff desliga ([](jsc:dial_up)).

```command
id: jsc:command/linux/wvdial
```

```command
id: jsc:command/linux/pppd
```

```command
id: jsc:command/linux/poff
```
