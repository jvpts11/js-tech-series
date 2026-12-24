---
section: arch_base
order: 309
icon: jsc:cd_rom
---
# Como instalar o sistema base (pacstrap)

O sistema base é o miolo do Arch Linux: o kernel ([](jsc:kernel_gentoo)), as ferramentas principais e o pacman, que é o gerenciador de pacotes. Quem instala tudo isso é o pacstrap, que coloca os pacotes no disco, dentro de /mnt, a pasta onde o sistema novo é construído.

Este é o primeiro passo que escreve o sistema novo, então o disco tem que estar pronto antes. A partição raiz precisa estar montada em /mnt ([](jsc:mounting)) e ter pelo menos 1.464 MB.

Os pacotes vêm do próprio CD de instalação, que traz a base inteira, como os antigos CDs core do Arch de verdade. Você não precisa de rede para este passo.

> [!DEFINE] pacman
> O gerenciador de pacotes do Arch Linux. É ele que acha, baixa e instala os pacotes.

1. Digite lsblk e confira se a partição raiz está montada em /mnt.
2. Digite pacstrap -K /mnt base linux linux-firmware e aperte [[Enter]].
3. Espere o prompt voltar. O tempo depende da sua unidade de CD e do seu disco.

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "pacstrap -K /mnt base linux linux-firmware", "typed": true}, {"text": "==> Creating install root at /mnt"}, {"text": "==> Installing packages to /mnt"}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Depois disso aparecem a lista dos pacotes, as verificações, uma linha para cada pacote instalado e os últimos passos. No meio do caminho ele escreve "Continuar com a instalação? [Y/n]", mas não espera a sua resposta: segue sozinho.

```table
{"caption": "O que vem no sistema base", "rows": [[{"words": "Pacotes instalados"}, {"words": "48"}], [{"words": "Versão do kernel"}, {"words": "6.11.5-arch1-1"}]]}
```

Entre os 48 pacotes estão base, linux, linux-firmware, pacman, systemd, bash, coreutils e mkinitcpio. As duas imagens de boot também são criadas no final, então você não precisa fazer isso de novo.

Quando ele termina, o sistema novo já tem as pastas /etc, /boot, /root, /usr, /var, /proc, /sys, /dev e /run. O kernel e as duas imagens de boot ([](jsc:arch_mkinitcpio)) ficam em /boot: digite ls /mnt/boot para ver. Só nessa hora o passo conta como feito.

Se você rodar o pacstrap outra vez, o sistema recomeça do zero. O que você fez depois dele, como a tabela de sistemas de arquivos e o bootloader, é esquecido e precisa ser refeito. Só o ajuste do relógio continua valendo.

Para parar o pacstrap no meio, use [[Ctrl]]+[[C]].

## Se algo der errado

> [!PROBLEM] Aparece "==> ERRO: /mnt não é um ponto de montagem!".
> Não tem nada montado em /mnt. Monte a partição raiz lá, depois de criar o sistema de arquivos dela ([](jsc:mounting)): mount /dev/sda2 /mnt.

> [!PROBLEM] Aparece "erro: Partição /mnt cheia demais", e depois "erro: falha ao submeter a transação (espaço livre em disco insuficiente)".
> A partição raiz é pequena demais para o sistema base. Crie uma maior ([](jsc:partitioning_with_fdisk)), ou use um disco maior.

> [!PROBLEM] Aparece "bash: pacstrap: comando não encontrado".
> Você está dentro do sistema novo, e o pacstrap é uma ferramenta da mídia. Digite exit e rode ele de novo.

> [!PROBLEM] Você parou o pacstrap com [[Ctrl]]+[[C]] antes do fim.
> O passo não conta como feito. Rode o pacstrap de novo, do começo.

> [!SEE] jsc:arch_fstab
