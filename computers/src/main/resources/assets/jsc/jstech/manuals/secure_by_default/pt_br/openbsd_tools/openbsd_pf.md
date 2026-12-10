---
section: openbsd_guards
order: 412
---
# O pf, o firewall

O pf é o firewall do OpenBSD: a parte do sistema que decide o que a rede pode trazer para dentro e mandar para fora. Ele roda sempre, você encontra as suas regras em /etc/pf.conf, e as regras instaladas bloqueiam o que chega sem ser pedido e deixam o resto passar.

```conf /etc/pf.conf
# See pf.conf(5) and /etc/examples/pf.conf

set skip on lo

block return    # block stateless traffic
pass            # establish keep-state
```

> [!DEFINE] Firewall
> O que decide, conexão a conexão, o que um computador deixa entrar da sua rede e deixa sair.

O pfctl -si diz há quanto tempo o pf roda e o que a sua tabela de estados guarda: quantas conexões mantém, e quantas buscou, acrescentou e tirou. O que as suas regras deixam passar e o que barram vem com a segurança da própria rede.

```command
id: jsc:command/openbsd/pfctl
```

> [!SEE] jsc:openbsd_doas, jsc:openbsd_daemons
