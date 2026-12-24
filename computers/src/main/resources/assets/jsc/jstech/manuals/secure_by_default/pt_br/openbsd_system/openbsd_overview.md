---
section: openbsd_basics
order: 400
---
# O OpenBSD neste computador

O OpenBSD é um sistema do tipo UNIX, feito pela Blowfish Project, e é seguro por padrão: ele liga direto no terminal, só com o necessário funcionando, e todo o resto fica esperando você ligar. O mascote dele é o Puffy, um baiacu.

Por que escolher ele? Porque é pequeno, roda em máquina velha e não faz nada que você não tenha mandado, que é justamente o que se quer de um servidor em que a rede dos outros vai mexer. Já para um primeiro computador, com área de trabalho, outro sistema dá menos trabalho ([](jsc:the_systems)).

> [!DEFINE] Seguro por padrão
> Um sistema que liga com o mínimo possível rodando, para que nada funcione sem você ter pedido.

O OpenBSD precisa de hardware da era Legacy ou mais novo. Ele ocupa 1.024 MB de disco, ou menos, se você deixar sets de fora no instalador, e 12 MB de memória enquanto roda.

```table
{"caption": "O OpenBSD em resumo", "rows": [[{"words": "Era mínima de hardware"}, {"words": "Legacy"}], [{"words": "Espaço em disco do sistema instalado"}, {"amount": 1024, "unit": "MB"}], [{"words": "Memória enquanto roda"}, {"amount": 12, "unit": "MB"}], [{"words": "Versão"}, {"words": "OpenBSD 7.5"}], [{"words": "Kernel"}, {"words": "GENERIC#79"}], [{"words": "Shell"}, {"words": "ksh"}], [{"words": "Gerenciador de pacotes"}, {"words": "pkg_add"}], [{"words": "Console"}, {"words": "ttyC0"}]]}
```

## Como este livro anda

Os capítulos seguem a ordem do que você faz com uma máquina OpenBSD nova: achar o CD, instalar, ver ela ligar pela primeira vez, ligar o que ela deve rodar, acrescentar programas e patches, e aprender as ferramentas que cuidam dela. O último é para o dia em que o kernel parar.

> [!SEE] jsc:the_systems, jsc:openbsd_getting_it, jsc:openbsd_installer
