---
section: choosing_a_distribution
order: 286
---
# NixOS, CachyOS e Droidix

Mais duas distribuições se instalam a partir de uma área de trabalho live com o instalador Calamares, e o sistema de telefone da Doodle também roda num computador.

> [!DEFINE] NixOS
> Uma distribuição da era Transition que constrói a máquina inteira a partir de um arquivo. Cada mudança que ela faz vira uma geração que você pode iniciar de novo no boot.

Você acrescenta um programa para si com o nix-env, e muda a máquina com o nixos-rebuild switch, que constrói a geração seguinte e a inicia.

```command
id: jsc:command/linux/nix-env
```

```command
id: jsc:command/linux/nixos-rebuild
```

> [!DEFINE] CachyOS
> Uma distribuição da era Advanced, sobre os pacotes do Arch, compilada para o nível da linha x86-64 que o seu processador roda.

> [!DEFINE] CachyOS Hello
> A janela que o CachyOS abre no seu primeiro início, para mantê-lo atualizado e mostrar a você como ele funciona.

O CachyOS instala com o pacman, como o Arch, a partir de repositórios compilados para cada nível da linha x86-64.

```command
id: jsc:command/linux/pacman
```

## O Droidix num computador

> [!DEFINE] Droidix
> O sistema de telefone da Doodle, que também roda num computador da era Exa: uma prateleira de apps embaixo e um lançador de todos os apps.

> [!DEFINE] Your phone
> O programa do Droidix num computador que mostra o telefone Droidix que você carrega: o seu nome, a sua bateria e se está na rede, e o seu Messenger e a sua Carteira, que abrem no computador.

> [!SEE] jsc:distributions
