---
section: arch_system
order: 311
icon: jsc:cd_rom
---
# Como entrar no sistema novo (arch-chroot)

Até aqui você digitou tudo na mídia ao vivo, e os comandos mexiam no disco pelo lado de fora. Para terminar o sistema novo, você entra nele. A partir daí, a pasta /mnt vira o topo do sistema, e todo caminho que você digitar é um caminho de dentro dele.

A ferramenta do Arch para isso é o arch-chroot. Rodar um programa com outra pasta fazendo o papel de topo do disco se chama chroot, e o arch-chroot faz um para o sistema novo.

> [!DEFINE] chroot
> Rodar um programa com outra pasta no lugar do topo do disco, de um jeito que ele acha que aquela pasta é o sistema inteiro.

Fora do sistema novo, o prompt é root@archiso ~ #. Dentro, ele vira [root@archiso /]#, com a pasta em que você está dentro dos colchetes.

1. Digite arch-chroot /mnt e aperte [[Enter]]. Ele não responde nada.
2. Olhe o prompt: ele tem que ser [root@archiso /]#.
3. Faça lá dentro os passos deste capítulo, até a lista de boot ([](jsc:arch_grub_config)). No final, digite exit.

Se você der outra pasta, e não /mnt, ele recusa e você continua do lado de fora:

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "arch-chroot /mnt/x", "typed": true}, {"text": "chroot: cannot change root directory to '/mnt/x': No such file or directory"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Para sair, digite exit. Nada se perde: o que você fez continua lá, e arch-chroot /mnt leva você de volta. Então, se você esqueceu um passo que é do lado de fora, como montar a partição de sistema EFI, é só sair, fazer e voltar.

Table: Comandos que só funcionam dentro do sistema novo

| Comando | O que acontece na mídia ao vivo |
| --- | --- |
| `pacman` | É recusado: você ainda não é root no sistema novo. |
| `mkinitcpio` | Não é encontrado: entre antes. |
| `grub-install` | Não é encontrado: entre antes. |
| `grub-mkconfig` | Não é encontrado: entre antes. |
| `hostname` | É recusado: não dá para mudar o nome da mídia. |

## Se algo der errado

> [!PROBLEM] Aparece "chroot: não foi possível mudar o diretório raiz para '/mnt/x': Arquivo ou diretório inexistente".
> A pasta tem que ser /mnt. Digite arch-chroot /mnt.

> [!PROBLEM] Aparece "chroot: falha ao executar o comando '/bin/bash': Arquivo ou diretório inexistente".
> O sistema base ainda não está no disco, então não há um shell para abrir. Instale a base antes ([](jsc:arch_base_system)).

> [!PROBLEM] Aparece "erro: você não pode realizar esta operação a menos que seja root no novo", e depois "sistema (arch-chroot /mnt primeiro)".
> Você digitou o pacman na mídia ao vivo. Entre antes, com arch-chroot /mnt.

> [!PROBLEM] Aparece "mkinitcpio: comando não encontrado (é do sistema novo: arch-chroot /mnt primeiro)".
> Você está na mídia ao vivo. Entre antes, com arch-chroot /mnt.

> [!SEE] jsc:arch_clock_and_name
