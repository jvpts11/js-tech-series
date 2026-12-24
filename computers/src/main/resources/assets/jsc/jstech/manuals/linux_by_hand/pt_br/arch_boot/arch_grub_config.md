---
section: arch_boot
order: 315
icon: jsc:cd_rom
---
# Como escrever a lista de boot (grub-mkconfig)

O bootloader precisa de uma lista do que ele pode iniciar. Essa lista é um arquivo, e quem escreve ele é o grub-mkconfig: ele acha o kernel e as imagens de boot em /boot e cria uma linha de menu para eles.

> [!DEFINE] grub.cfg
> O arquivo que o bootloader lê quando inicia. Ele diz qual kernel carregar, e como.

O arquivo sai sempre em /boot/grub/grub.cfg, não importa o que você digite depois do -o. Mas o -o tem que estar lá, senão a ferramenta só mostra como se usa.

1. Confira se você está dentro do sistema novo.
2. Digite grub-mkconfig -o /boot/grub/grub.cfg e aperte [[Enter]].
3. Espere aparecer a palavra pronto, no fim.

```session
{"lines": [{"prompt": "[root@archiso /]# ", "text": "grub-mkconfig -o /boot/grub/grub.cfg", "typed": true}, {"text": "Generating grub configuration file ..."}, {"text": "Found linux image: /boot/vmlinuz-linux"}, {"text": "Found initrd image: /boot/initramfs-linux.img"}, {"text": "Warning: os-prober will not be executed to detect other bootable"}, {"text": "partitions. Systems on them will not be added to the GRUB boot"}, {"text": "configuration. Check GRUB_DISABLE_OS_PROBER documentation entry."}, {"text": "done"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

A primeira linha diz que o arquivo está sendo gerado. O aviso que vem depois é normal: o os-prober é uma ferramenta que procura outros sistemas nos outros discos, e aqui ele não roda. Na UEFI, aparece também que foi adicionada uma entrada para as configurações do firmware.

O arquivo fica com uma entrada só, chamada Arch Linux. Ela carrega o kernel e as imagens de boot, e diz ao kernel qual partição é a raiz, pelo UUID. Para ler, digite cat /boot/grub/grub.cfg.

Se os seus discos têm outros sistemas, você não perde nenhum. Eles não entram no arquivo, mas o GRUB mostra todos no menu quando o computador inicia, então dá para escolher lá ([](jsc:two_systems)).

```drawing jsc:boot_loader 97 A lista que o grub-mkconfig escreveu, do jeito que o GRUB mostra.
{"system":"jsc:arch"}
```

## Se algo der errado

> [!PROBLEM] Aparece "/usr/bin/grub-mkconfig: /boot/grub: Arquivo ou diretório inexistente".
> O bootloader ainda não foi instalado, então a pasta dele não existe. Instale antes ([](jsc:arch_bootloader)).

> [!PROBLEM] Aparece "Uso: grub-mkconfig -o /boot/grub/grub.cfg".
> Faltou o -o. Digite grub-mkconfig -o /boot/grub/grub.cfg.

> [!PROBLEM] Aparece "grub-mkconfig: comando não encontrado (é do sistema novo: entre nele primeiro)".
> Você está na mídia ao vivo. Entre antes, com arch-chroot /mnt ([](jsc:arch_chroot)).

> [!SEE] jsc:arch_reboot
