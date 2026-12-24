---
section: arch_system
order: 312
icon: jsc:cd_rom
---
# O relógio e o nome da máquina

Falta deixar o sistema novo com a sua cara, e são só duas coisas: acertar o relógio e dar um nome à máquina. Você pode pular as duas, porque o reboot só cobra elas quando a configuração Todos os passos do Arch está ligada no servidor ([](jsc:installing)). Mas o nome vale a pena, já que é por ele que os outros computadores da rede vão conhecer este.

O comando hwclock --systohc copia a hora do sistema para o relógio de hardware, então a hora continua certa com o computador desligado.

> [!DEFINE] Relógio de hardware
> O relógio da placa-mãe, que continua contando a hora com o computador desligado.

1. Digite hwclock --systohc e aperte [[Enter]]. Ele não responde nada.
2. Digite echo jarch > /etc/hostname, com o nome que você quiser no lugar de jarch, e aperte [[Enter]].
3. Digite hostname e aperte [[Enter]]. Ele mostra o nome que você escolheu.

Também dá para fazer de uma vez, com hostname e o nome depois: hostname jarch.

Table: As regras do nome da máquina

| Regra | O que ela diz |
| --- | --- |
| Tamanho | No máximo 15 caracteres. |
| Primeiro caractere | Uma letra ou um número. |
| Os outros caracteres | Letras, números e hífens. |
| Não pode | Ponto, sublinhado e espaço. |

Quando a instalação termina, o nome vai junto com o sistema novo. A máquina fica com ele, e a rede mostra ele para os outros. Ele também aparece no prompt: com o nome do exemplo, seria player@jarch ~ %.

## Se algo der errado

> [!PROBLEM] Aparece "hostname: não dá para trocar o hostname da mídia ao vivo".
> Você está na mídia ao vivo, e não no sistema novo. Entre antes, com arch-chroot /mnt ([](jsc:arch_chroot)).

> [!PROBLEM] Aparece "hostname: o hostname especificado é inválido".
> O nome quebra uma regra da tabela, ou tem mais de uma palavra. Use só letras, números e hífens, até 15 caracteres, começando por uma letra ou um número.

> [!PROBLEM] Você gravou o /etc/hostname, mas o hostname continua mostrando archiso.
> O nome que está no arquivo quebra uma regra da tabela, ou você gravou ele fora do sistema novo. O echo não confere nada, então escreva de novo, dentro do sistema novo e seguindo as regras.

> [!SEE] jsc:arch_mkinitcpio
