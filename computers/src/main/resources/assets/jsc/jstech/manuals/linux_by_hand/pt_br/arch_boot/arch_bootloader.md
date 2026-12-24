---
section: arch_boot
order: 314
icon: jsc:cd_rom
---
# Como instalar o bootloader

Quando o firmware inicia um disco, ele roda o primeiro programa que está lá: o bootloader. É ele que carrega o kernel, junto com as imagens de boot. No Arch, quem faz esse trabalho é o GRUB: ele mostra um menu, espera 5 segundos pela sua escolha e carrega o kernel.

> [!DEFINE] Firmware
> O programa da placa-mãe que liga o computador, antes de qualquer sistema rodar.

> [!DEFINE] Bootloader
> O programa que o firmware roda primeiro, e que por sua vez inicia o kernel.

> [!DEFINE] GRUB
> O bootloader que o Arch usa.

O bootloader vem em dois pacotes, e você instala os dois com o pacman. Eles também estão no CD, então nem aqui você precisa de rede. O efibootmgr é a ferramenta que conta ao firmware onde o bootloader está. Sem o pacote grub instalado, o comando grub-install é recusado.

Table: Os pacotes do bootloader

| Pacote | Tamanho |
| --- | --- |
| `grub` | 7,8 MiB |
| `efibootmgr` | 0,1 MiB |

1. Confira se você está dentro do sistema novo.
2. Digite pacman -S grub efibootmgr e aperte [[Enter]].
3. Quando ele perguntar, aperte [[Enter]] ou digite Y, e espere a instalação acabar.
4. Digite o grub-install do seu firmware, que está na {{table}}, e aperte [[Enter]].

```session
{"lines": [{"prompt": "[root@archiso /]# ", "text": "pacman -S grub efibootmgr", "typed": true}, {"text": ":: Proceed with installation? [Y/n]"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Como dito antes, existem dois tipos de firmware: a BIOS (basic input/output system), mais antiga, e a UEFI (Unified Extensible Firmware Interface), mais nova. O comando muda de uma para a outra.

A {{table}} mostra o de cada uma.

Table: O comando de cada firmware

| Firmware | Comando | Plataforma que ele informa |
| --- | --- | --- |
| UEFI, da era Standard em diante | `grub-install --efi-directory=/boot` | `x86_64-efi` |
| BIOS, nas eras Legacy e Transition | `grub-install /dev/sda` | `i386-pc` |

Qual dos dois é o seu depende do firmware do computador ([](jsc:firmware_for_install)). Na BIOS, o bootloader vai no disco inteiro, e não em uma partição. Na UEFI, a partição de sistema EFI precisa ter sido montada em /mnt/boot antes de você entrar ([](jsc:mounting)), porque aí o /boot de dentro do sistema novo é ela. No passo a passo, o comando também traz --target=x86_64-efi, que você pode digitar ou deixar de fora.

Na UEFI aparece "Instalando para a plataforma x86_64-efi.", e na BIOS, "Instalando para a plataforma i386-pc.". As duas terminam em "Instalação concluída. Nenhum erro relatado." Só que isso ainda não cria a lista do que iniciar, que é o próximo passo ([](jsc:arch_grub_config)).

## Se algo der errado

> [!PROBLEM] Aparece "zsh: comando não encontrado: grub-install", com uma linha dizendo que o bootloader é um pacote.
> O pacote do GRUB ainda não foi instalado. Instale antes: pacman -S grub efibootmgr.

> [!PROBLEM] Aparece "grub-install: comando não encontrado (é do sistema novo: entre nele primeiro)".
> Você está na mídia ao vivo. Entre antes, com arch-chroot /mnt ([](jsc:arch_chroot)).

> [!PROBLEM] Aparece "grub-install: erro: /boot/efi não parece ser uma partição EFI."
> A partição de sistema EFI não está onde o comando procurou, que é em /boot/efi quando você não diz nada. Se você montou ela em /mnt/boot, digite grub-install --efi-directory=/boot. Se não montou, digite exit, monte a partição ([](jsc:mounting)) e entre de novo.

> [!PROBLEM] Aparece "grub-install: erro: o dispositivo de instalação não foi especificado."
> Na BIOS, é preciso dizer o disco: grub-install /dev/sda.

> [!PROBLEM] Aparece "grub-install: erro: não foi possível encontrar um dispositivo para" e o nome de uma partição, como /dev/sda2.
> O bootloader vai no disco, e não em uma partição. Diga o disco: grub-install /dev/sda.

> [!SEE] jsc:arch_grub_config
