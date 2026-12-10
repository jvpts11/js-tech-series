---
section: fed_program_parts
order: 604
---
# O comando borderlink

No prompt do gateway, o comando borderlink faz o que a janela faz. Toda forma começa com a palavra borderlink.

Table: As formas do comando

| Digitado | O que faz |
| --- | --- |
| `borderlink` | Lista as quatro portas e como estão as suas linhas; borderlink ports faz o mesmo. |
| `borderlink port 2` | Mostra a porta 2: a sua linha e velocidade, o seu estado, a rede do outro lado, e o que ela permite. |
| `borderlink port 2 fill on` | Liga uma chave da porta 2; off a desliga. |
| `borderlink log` | Mostra as linhas do próprio gateway no log da rede. |

As chaves que você nomeia são see, take, send (ou receive), craft, fill, craftfor, store, relay e on.

```command
id: jsc:command/mc_net/borderlink
```

## Se algo der errado

> [!PROBLEM] O comando diz this machine is not a WAN Gateway Computer.
> Digite-o no próprio prompt do gateway.

> [!PROBLEM] O comando diz que não existe essa porta.
> Um gateway tem quatro portas, numeradas de 1 a 4: nomeie uma delas.

> [!PROBLEM] O comando diz que a porta não tem placa.
> Ponha uma WAN Interface Card no gateway: a primeira opera a porta 1, a segunda a porta 2.

> [!SEE] jsc:fed_borderlink_window, jsc:fed_rights_table
