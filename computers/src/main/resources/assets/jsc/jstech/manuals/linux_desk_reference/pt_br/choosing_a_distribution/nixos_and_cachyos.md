---
section: choosing_a_distribution
order: 286
---
# NixOS, CachyOS e Droidix

O NixOS e o CachyOS abrem uma área de trabalho direto da mídia, então dá para usar o sistema antes de gravar qualquer coisa no disco. Quando decidir ficar com ele, abra o ícone "Instalador", que é o programa Calamares. E o Droidix, o sistema de telefone da Doodle, também roda em computador.

Os dois podem ocupar o disco inteiro ou ficar ao lado de um sistema que já está nele: na página Partições, escolha "Apagar disco" ou "Instalar ao lado". Nada muda no disco até você apertar Instalar na página Resumo. Quando aparecer "Tudo pronto.", escolha "Reiniciar agora" e tire a mídia.

As mídias deles você consegue como as de qualquer sistema ([](jsc:installing)).

## NixOS

> [!DEFINE] NixOS
> Uma distribuição da era Transition que constrói a máquina inteira a partir de um arquivo só. Cada mudança vira uma geração, que você pode iniciar de novo no boot.

O NixOS abre no GNOME, e o arquivo que descreve a máquina é o /etc/nixos/configuration.nix.

Para instalar um programa, use o nix-env, como em nix-env -iA nixos.vim. Depois, o nixos-rebuild switch guarda a máquina do jeito que ela está, com os programas que tem, como uma geração nova, e responde com o número dela.

O menu de boot lista as gerações, a mais nova em cima. Se você inicia uma antiga, a máquina volta aos programas daquela época, e iniciando a mais nova eles voltam também. Na prática, uma mudança que deu errado se desfaz reiniciando.

```command
id: jsc:command/linux/nix-env
```

```command
id: jsc:command/linux/nixos-rebuild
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

## O Droidix num computador

> [!DEFINE] Droidix
> O sistema de telefone da Doodle, que também roda em computadores da era Exa, com uma barra de apps embaixo e um lançador com todos eles.

> [!DEFINE] O seu telefone
> O programa que mostra, no computador com Droidix, o telefone Droidix que você carrega: o nome, a bateria e se ele está na rede. O Messenger e a Carteira dele abrem ali mesmo.

O Droidix ocupa 16.384 MB de disco e segura 4.096 MB de memória. Os programas dele são os apps da Droidix Store, os mesmos dos telefones ([](jsc:portable_apps)), então o que é feito para os outros Linux não roda nele. Ele também não tem prompt.

## Se algo der errado

> [!PROBLEM] A página Área de trabalho do instalador só oferece o que o sistema traz.
> Nenhum Mirror responde na rede. Mesmo assim o NixOS traz o GNOME, e o CachyOS traz o KDE Plasma.

> [!PROBLEM] Um programa sumiu depois que o NixOS reiniciou.
> Você iniciou uma geração antiga. Reinicie e escolha a mais nova, a primeira do menu de boot.

> [!SEE] jsc:chromo_os, jsc:distributions
