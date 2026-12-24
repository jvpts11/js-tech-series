---
section: gentoo_system
order: 325
---
# O GRUB no Gentoo

Agora falta quem inicie o kernel que você compilou, e mostre o menu dos sistemas do disco: o bootloader. No Gentoo, ele também é o GRUB ([](jsc:arch_bootloader)). Como aqui ele é um pacote igual aos outros, você também compila ele do código-fonte, que já veio no CD, então não precisa de rede.

Onde o GRUB fica depende do firmware. A UEFI (Unified Extensible Firmware Interface) lê ele na partição de sistema EFI. A BIOS (basic input/output system) acha ele no próprio disco.

1. Dentro do sistema novo, digite emerge --ask sys-boot/grub e aperte [[Enter]]. Na pergunta, aperte Enter.
2. Digite o comando do seu firmware, que está na {{table}}, e aperte [[Enter]].
3. Digite grub-mkconfig -o /boot/grub/grub.cfg e aperte [[Enter]].

A {{table}} mostra o comando de cada firmware.

Table: O comando de cada firmware

| Firmware | Comando |
| --- | --- |
| UEFI | `grub-install --efi-directory=/efi` |
| BIOS (firmware antigo) | `grub-install /dev/sda` |

O --efi-directory=/efi diz onde a partição de sistema EFI está montada dentro do sistema novo. Você montou ela em /mnt/gentoo/efi, que lá de dentro é /efi.

O grub-install deu certo se terminou com "Instalação concluída. Nenhum erro relatado.", e o grub-mkconfig, se terminou com a palavra pronto.

O arquivo que o grub-mkconfig escreve tem uma entrada só, chamada Gentoo Linux. Ela inicia o kernel que você compilou, e diz a ele qual é a partição raiz, pelo UUID. Quando o computador inicia, o GRUB mostra também os outros sistemas dos seus discos ([](jsc:two_systems)).

```drawing jsc:boot_loader 97 O GRUB do Gentoo, da próxima vez que o computador iniciar.
{"system":"jsc:gentoo"}
```

## Se algo der errado

> [!PROBLEM] O bash diz "grub-install: comando não encontrado".
> O GRUB ainda não foi compilado. Digite antes emerge --ask sys-boot/grub.

> [!PROBLEM] O grub-install diz "comando não encontrado", e que ele é do sistema novo.
> Entre antes no sistema novo, com chroot /mnt/gentoo /bin/bash, e rode o comando lá.

> [!PROBLEM] O grub-install diz "aviso: nenhuma imagem de kernel encontrada em /boot."
> Compile o kernel antes: genkernel all, ou make em /usr/src/linux ([](jsc:kernel_gentoo)).

> [!PROBLEM] O grub-install diz "erro: /boot/efi não parece ser uma partição EFI."
> A partição de sistema EFI não está onde ele procurou. Monte ela, e diga onde está com --efi-directory=/efi, como no passo a passo.

> [!PROBLEM] O grub-install diz "erro: o dispositivo de instalação não foi especificado."
> Na BIOS, é preciso dizer o disco. Digite grub-install /dev/sda.

> [!PROBLEM] O grub-install diz "erro: não foi possível encontrar um dispositivo para /dev/<dev>."
> O GRUB vai no disco, e não em uma partição. Digite grub-install /dev/sda.

> [!PROBLEM] O grub-mkconfig diz "/boot/grub: Arquivo ou diretório inexistente".
> O GRUB ainda não foi instalado no disco. Rode o grub-install antes.

> [!SEE] jsc:arch_bootloader, jsc:arch_grub_config, jsc:gentoo_reboot
