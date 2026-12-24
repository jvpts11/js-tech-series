---
section: arch_base
order: 310
icon: jsc:cd_rom
---
# Como escrever a tabela de sistemas de arquivos (genfstab)

Toda vez que inicia, um sistema precisa saber quais discos montar, e em que pasta. Essa lista fica em um arquivo só, o /etc/fstab, que é a tabela de sistemas de arquivos. O genfstab escreve ele para você, olhando o que você montou.

A partição raiz entra na tabela pelo UUID (universally unique identifier), um identificador que o sistema de arquivos carrega no próprio disco. Se o disco trocar de letra, o UUID continua igual, então o sistema acha ele do mesmo jeito. Aqui, o mesmo disco sempre dá o mesmo UUID.

1. Confira se o sistema base está instalado e se as duas partições estão montadas.
2. Digite genfstab -U /mnt e aperte [[Enter]]. A tabela aparece na tela, e nada é gravado.
3. Digite genfstab -U /mnt >> /mnt/etc/fstab e aperte [[Enter]]. Agora ela vai para o arquivo, e nada aparece na tela.
4. Digite cat /mnt/etc/fstab e aperte [[Enter]], para ver se ela está lá.

O segundo passo é só para conferir: o que aparece na tela é exatamente o que vai para o arquivo. Se depois você montar mais alguma coisa, pode gravar de novo, que a tabela nova substitui a antiga.

A {{table}} explica cada parte dela.

Table: As partes da tabela

| Parte | O que diz |
| --- | --- |
| `# /dev/sda2` | Um comentário, com a partição de que a linha fala. |
| `UUID=` | O UUID da partição, e depois a pasta onde ela é montada. |
| `/` | A pasta onde a partição é montada: a mais alta do sistema. |
| `ext4` | O tipo do sistema de arquivos da partição. |
| `rw,relatime` | As opções: o disco é lido e gravado, e a hora de cada acesso é anotada de um jeito mais leve. |

Se você montou também a partição de boot, vem uma linha em branco e depois a linha dela. Essa partição entra pelo número de série, que é o identificador de um sistema de arquivos FAT (File Allocation Table), com a pasta em que está montada, como /boot.

> [!DEFINE] fstab
> O arquivo em /etc que diz quais partições montar, onde e como, quando o sistema inicia.

> [!DEFINE] UUID
> Um identificador comprido que o sistema de arquivos carrega no disco. Com ele, o sistema acha a partição seja qual for o nome do dispositivo.

## Se algo der errado

> [!PROBLEM] Aparece "uso: genfstab [opções] root".
> Faltou o /mnt no comando. Digite genfstab -U /mnt >> /mnt/etc/fstab.

> [!PROBLEM] Aparece "==> ERRO: /mnt/etc não existe".
> O pacstrap ainda não rodou. Instale o sistema base antes ([](jsc:arch_base_system)).

> [!PROBLEM] O reboot continua pedindo a tabela de sistemas de arquivos.
> Você só mostrou a tabela na tela, sem gravar, ou rodou o pacstrap de novo depois dela. Digite outra vez a linha do passo 3, com o >>.

> [!SEE] jsc:arch_chroot
