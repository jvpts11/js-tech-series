---
section: gentoo_system
order: 324
---
# O fstab escrito à mão

A tabela de sistemas de arquivos, /etc/fstab, diz ao sistema quais partições montar quando ele inicia ([](jsc:arch_fstab)). A da base só tem o cabeçalho, então a linha da raiz é você quem escreve.

Nessa linha, a raiz entra pelo UUID (universally unique identifier), que é só dela e continua igual se os discos mudarem de ordem ([](jsc:filesystems_and_mkfs)). Ele é comprido demais para copiar no olho. Por isso o truque é mandar o blkid, a ferramenta que lista os identificadores, escrever tudo no arquivo, e depois limpar a linha no editor. Faça isso dentro do sistema novo.

```steps
{"steps": ["Digite blkid >> /etc/fstab e aperte [[Enter]].", "Digite nano /etc/fstab e aperte [[Enter]].", "Ache a linha da partição raiz, e deixe ela assim: UUID=<uuid dela>  /  ext4  noatime  0 1.", "Salve o arquivo e feche o nano."]}
```

A linha que o blkid escreve começa com o nome da partição, como /dev/sda2:, depois traz o UUID entre aspas, e depois outros campos. Apague o nome do começo e tudo o que vem depois do UUID, e escreva o resto da linha no lugar, com espaço entre um campo e outro. A linha que começa com /dev/sda1: é a da partição de sistema EFI, e pode ser apagada com [[Ctrl]]+[[K]].

A {{table}} explica cada campo da linha da raiz.

Table: Os campos da linha da raiz

| Campo | Valor | O que quer dizer |
| --- | --- | --- |
| Sistema de arquivos | `UUID=<uuid dela>` | A partição raiz, pelo identificador. |
| Ponto de montagem | `/` | A pasta raiz do sistema. |
| Tipo | `ext4` | O sistema de arquivos que está na partição. |
| Opções | `noatime` | Não anotar quando cada arquivo foi lido. |
| Dump | `0` | A ferramenta dump não faz backup dela. |
| Pass | `1` | É a primeira a ser verificada quando o sistema inicia. |

Na hora do reboot, a máquina procura uma linha com ponto de montagem /, e que não comece com #. É por ela que o sistema acha a raiz, então sem ela o reboot nem começa. Antes de seguir, digite cat /etc/fstab e leia o arquivo mais uma vez.

## Se algo der errado

> [!PROBLEM] O reboot diz "nenhum sistema de arquivos raiz em /etc/fstab".
> Nenhuma linha do arquivo monta a /. Escreva a linha da raiz como mostrado acima, e tente o reboot de novo ([](jsc:gentoo_reboot)).

> [!PROBLEM] O reboot também diz "/etc/fstab diz:", e mostra a sua linha.
> Isso é o que ele leu no arquivo. A / tem que estar sozinha no segundo campo, e quase sempre o que falta é um espaço antes ou depois dela.

> [!SEE] jsc:arch_fstab, jsc:gentoo_reboot
