---
section: arch_system
order: 313
icon: jsc:cd_rom
---
# Como refazer as imagens de boot (mkinitcpio)

Este passo você pode pular: o pacstrap já criou as imagens de boot, e o reboot não pede para refazer. A página é para quem quer criar elas de novo, ou só entender o que elas são.

Antes de o sistema de verdade iniciar, o kernel precisa de um sisteminha temporário que carregue os drivers dos discos. Ele se chama initramfs. O Arch cria dois, que são as imagens de boot: a normal, e uma reserva, para o dia em que a normal não iniciar.

> [!DEFINE] initramfs
> Um sistema pequeno e temporário que inicia antes do de verdade, só para carregar os drivers dos discos.

Quem cria as duas é o mkinitcpio, com o comando mkinitcpio -P. Ele trabalha no sistema novo, então você precisa estar dentro dele.

1. Confira se você está dentro do sistema novo.
2. Digite mkinitcpio -P e aperte [[Enter]].
3. Espere o prompt voltar.

```session
{"lines": [{"prompt": "[root@archiso /]# ", "text": "mkinitcpio -P", "typed": true}, {"text": "==> Building image from preset: /etc/mkinitcpio.d/linux.preset: 'default'"}, {"text": "==> Using default configuration file: '/etc/mkinitcpio.conf'"}, {"text": "  -> -k /boot/vmlinuz-linux -g /boot/initramfs-linux.img"}, {"text": "==> Starting build: '6.11.5-arch1-1'"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Cada imagem é montada em etapas chamadas hooks. São doze: base, udev, autodetect, microcode, modconf, kms, keyboard, keymap, consolefont, block, filesystems e fsck.

> [!DEFINE] hook
> Uma das etapas da montagem de uma imagem de boot.

A imagem reserva pula o autodetect, que é o hook que deixa só o que esta máquina usa. Por isso ela leva tudo. Deu certo quando aparece "Geração da imagem initcpio bem-sucedida", uma vez para cada imagem. Em um processador lento, demora mais.

## Se algo der errado

> [!PROBLEM] Aparece "mkinitcpio: comando não encontrado (é do sistema novo: arch-chroot /mnt primeiro)".
> Você está na mídia ao vivo. Entre antes, com arch-chroot /mnt ([](jsc:arch_chroot)).
