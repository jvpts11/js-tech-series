---
section: fed_program_parts
order: 604
---
# O comando borderlink

No prompt do gateway, o comando borderlink faz tudo que a janela faz. Todas as formas dele começam com a palavra borderlink.

Table: As formas do comando

| Você digita | O que ele faz |
| --- | --- |
| `borderlink` | Lista as quatro portas e como está a linha de cada uma; borderlink ports faz a mesma coisa. |
| `borderlink port 2` | Mostra a porta 2: a linha e a velocidade dela, o estado, a rede da outra ponta e o que a porta permite. |
| `borderlink port 2 fill on` | Liga uma das chaves da porta 2; com off, desliga. |
| `borderlink log` | Mostra o que o log da rede tem sobre este gateway. |

As chaves que você pode usar são see, take, send (ou receive), craft, fill, craftfor, store, call, relay e on. O que cada uma libera está na tabela dos direitos ([](jsc:fed_rights_table)).

```command
id: jsc:command/mc_net/borderlink
```

## Se algo der errado

> [!PROBLEM] O comando diz que esta máquina não é um Computador Gateway WAN.
> Digite ele no prompt do próprio gateway.

> [!PROBLEM] O comando diz que essa porta não existe.
> Um gateway tem quatro portas, numeradas de 1 a 4: use uma delas.

> [!PROBLEM] O comando diz que a porta não tem placa.
> Coloque uma Placa de Interface WAN no gateway: a primeira cuida da porta 1, a segunda da porta 2.

> [!SEE] jsc:fed_borderlink_window, jsc:fed_rights_table
