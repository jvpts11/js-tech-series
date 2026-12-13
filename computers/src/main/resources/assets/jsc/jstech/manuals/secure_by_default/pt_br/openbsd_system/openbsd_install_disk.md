---
section: openbsd_install_steps
order: 403
---
# O disco e como ele é dividido

O instalador lista os discos que encontrou, wd0, wd1 para discos IDE e sd0, sd1 para os SATA, e pergunta Which disk is the root disk?: o disco de onde o sistema vai iniciar.

```drawing jsc:installer 97 O disco raiz pedido, com os discos encontrados listados acima da pergunta.
{"system":"jsc:openbsd","page":"disk","zoom":2,"zoom_y":45}
```

## O disco inteiro, ou ao lado do que ele guarda

Use (W)hole disk or (E)dit the MBR? decide o que acontece com o que o disco já guarda. w usa o disco inteiro para o OpenBSD e o apaga. e mantém o que está lá e põe o OpenBSD no espaço livre ao lado, por isso o disco precisa ter 1.024 MB livres.

> [!WARNING]
> w apaga todo sistema e todo arquivo do disco.

## A divisão

O instalador então divide o disco ele mesmo e mostra a divisão automática. O Enter a aceita, a.

Table: A divisão automática

| Partição | O que guarda |
| --- | --- |
| `a` | O sistema, montado em /, no sistema de arquivos FFS. |
| `b` | O swap: tanto quanto a memória, mas nunca mais de um quarto do disco. |
| `c` | O disco inteiro, que nenhum sistema de arquivos usa. |

> [!DEFINE] Partição
> Uma parte de um disco separada para um uso, como o sistema ou o swap. O OpenBSD dá a cada uma uma letra depois do nome do disco: wd0a é a do sistema.

Quando o computador tem mais discos, o instalador pergunta Which disk do you wish to initialize? para cada um: done, o padrão, os deixa como estão.

> [!SEE] jsc:openbsd_installer, jsc:openbsd_disks, jsc:disks_and_partitions
