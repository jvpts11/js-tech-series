---
section: choosing_a_distribution
order: 286
---
# NixOS e CachyOS

O NixOS e o CachyOS abrem uma área de trabalho direto da mídia, então dá para usar o sistema antes de gravar qualquer coisa no disco. Quando decidir ficar com ele, abra o ícone "Instalador", que é o programa Calamares.

Os dois podem ocupar o disco inteiro ou ficar ao lado de um sistema que já está nele: na página Partições, escolha "Apagar disco" ou "Instalar ao lado". Nada muda no disco até você apertar Instalar na página Resumo. Quando aparecer "Tudo pronto.", escolha "Reiniciar agora" e tire a mídia.

As mídias deles você consegue como as de qualquer sistema ([](jsc:installing)).

## NixOS

> [!DEFINE] NixOS
> Uma distribuição da era Transition que constrói a máquina inteira a partir de um arquivo só. Cada mudança vira uma geração, que você pode iniciar de novo no boot.

O NixOS abre no GNOME. O nome, os programas e os serviços dele você muda num arquivo só, o /etc/nixos/configuration.nix: escreva como a máquina deve ser, digite nixos-rebuild switch, e ela fica assim ([](jsc:nixos_configuration)).

O menu de boot lista as gerações, a mais nova em cima. Se você inicia uma antiga, a máquina volta a ser o que era naquela época. Na prática, uma mudança que deu errado se desfaz reiniciando ([](jsc:nixos_generations)).

Se quiser um programa só para você, sem escrever no arquivo, use o nix-env, como em nix-env -iA nixos.vim. Refazer a máquina não tira ele.

O NixOS tem um segundo disco, que abre num terminal em vez da área de trabalho, para quem quer dividir o disco e escrever o arquivo por conta própria ([](jsc:nixos_by_hand)).

```command
id: jsc:command/linux/nix-env
```

## CachyOS

> [!DEFINE] CachyOS
> Uma distribuição da era Advanced, com os pacotes do Arch compilados para o nível da linha x86-64 que o seu processador roda.

> [!DEFINE] CachyOS Hello
> A janela que o CachyOS abre na primeira vez, para manter o sistema em dia e mostrar o que tem nele.

O CachyOS abre no KDE Plasma, e o shell dele é o fish. Ele instala com o pacman, como o Arch, só que cada nível da linha x86-64 tem o próprio repositório. Um nível mais novo roda mais rápido no processador que tem ele, e o instalador já escolhe o mais alto que o seu aguenta. Só cuidado ao trocar o disco de computador: um sistema feito para um nível novo se recusa a iniciar num processador antigo.

O CachyOS Hello tem botões para atualizar o sistema e instalar programas. Se não quiser mais ver a janela, desmarque "Mostrar isto no início".

```command
id: jsc:command/linux/pacman
```

## Se algo der errado

> [!PROBLEM] A página Área de trabalho do instalador só oferece o que o sistema traz.
> O instalador veio pela rede, de um Mirror que não tem outra. Mesmo assim o NixOS traz o GNOME, e o CachyOS traz o KDE Plasma.

> [!PROBLEM] Um programa sumiu depois que o NixOS reiniciou.
> Você iniciou uma geração antiga. Reinicie e escolha a mais nova, a primeira do menu de boot.

> [!SEE] jsc:nixos_configuration, jsc:chromo_os, jsc:droidix_pc, jsc:distributions
