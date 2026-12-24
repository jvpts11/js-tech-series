---
section: openbsd_install_steps
order: 403
---
# O disco, e como ele é dividido

O instalador lista os discos que achou, wd0 e wd1 para os IDE, sd0 e sd1 para os SATA, e pergunta Qual disco é o disco raiz?, ou seja, por qual deles o sistema vai ligar.

```drawing jsc:installer 97 A pergunta do disco raiz, com os discos encontrados listados em cima dela.
{"system":"jsc:openbsd","page":"disk","zoom":2,"zoom_y":45}
```

## O disco inteiro, ou do lado do que já existe

A pergunta Usar o disco inteiro, (W)hole, ou (E)ditar o MBR? decide o que acontece com o que já está no disco. Com w, o OpenBSD fica com o disco inteiro e apaga tudo. Com e, o que está lá continua, e o OpenBSD vai para o espaço livre do lado, então o disco precisa ter 1.024 MB livres.

> [!WARNING]
> Responder w apaga todos os sistemas e todos os arquivos do disco.

## A divisão

Depois disso, o próprio instalador divide o disco e mostra como ficou. Aperte Enter para aceitar, que é a opção a.

Table: A divisão automática

| Partição | O que fica nela |
| --- | --- |
| `a` | O sistema, montado em /, no sistema de arquivos FFS. |
| `b` | O swap: do tamanho da memória, mas nunca mais de um quarto do disco. |
| `c` | O disco inteiro, que nenhum sistema de arquivos usa. |

> [!DEFINE] Partição
> Um pedaço de um disco reservado para um uso, como o sistema ou o swap. O OpenBSD chama cada uma por uma letra depois do nome do disco: wd0a é a do sistema.

Se o computador tiver mais discos, o instalador pergunta também Qual disco você quer inicializar?. A resposta padrão, done, deixa os outros como estão.

> [!SEE] jsc:openbsd_installer, jsc:openbsd_disks, jsc:disks_and_partitions
