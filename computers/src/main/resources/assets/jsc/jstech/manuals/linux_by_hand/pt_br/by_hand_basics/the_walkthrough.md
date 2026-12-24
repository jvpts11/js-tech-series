---
section: by_hand_basics
order: 302
---
# O passo a passo que vem na mídia

A própria mídia traz um passo a passo: um arquivo de texto com todos os comandos da instalação, na ordem certa, como no guia oficial da distribuição. Você não precisa sair do jogo para procurar um tutorial.

> [!DEFINE] Ferramenta
> Um comando que demora e segura o terminal até acabar, como o pacstrap, ou o emerge no Gentoo.

O arquivo é o /root/install.txt. Ele fica na mídia, e não no seu disco, então está sempre lá. O texto dele é em inglês, qualquer que seja o idioma do seu jogo. Para ler:

1. Digite help e aperte [[Enter]].
2. Digite less /root/install.txt e aperte [[Enter]]. O arquivo inteiro aparece de uma vez, com um (END) embaixo.
3. Suba a tela com a roda do mouse até o passo em que você está, e digite ele no prompt.
4. Veja o que o shell respondeu, e só então passe para o próximo.

Alguns passos têm uma marca, e a tabela explica cada uma.

Table: As marcas do passo a passo

| Marca | O que ela quer dizer |
| --- | --- |
| `*` | O sistema não inicia sem este passo. |
| `modern firmware only` | Aparece embaixo de um passo que é só para computadores Standard ou mais novos. No firmware antigo, você pula ele. |

Quando a mídia inicia, ela avisa: "Digite 'help' para o passo a passo da instalação." Ela já entra como root sozinha, sem pedir nome nem senha.

## Os passos neste livro

O arquivo diz o que digitar. Este livro diz por quê, e o que fazer quando um passo é recusado. A {{table}} leva de cada passo até a página dele.

Table: Os passos, e a página de cada um

| Passo | Arch Linux | Gentoo |
| --- | --- | --- |
| Dividir o disco (só com UEFI) | [](jsc:partitioning_with_fdisk) | [](jsc:partitioning_with_fdisk) |
| Criar os sistemas de arquivos | [](jsc:filesystems_and_mkfs) | [](jsc:filesystems_and_mkfs) |
| Montar os discos | [](jsc:mounting) | [](jsc:mounting) |
| Colocar o sistema base no disco | [](jsc:arch_base_system) | [](jsc:stage_three) |
| Escrever a tabela do que montar | [](jsc:arch_fstab) | [](jsc:fstab_by_hand) |
| Entrar no sistema novo | [](jsc:arch_chroot) | [](jsc:mounts_and_chroot) |
| Preparar a árvore de pacotes | Não tem | [](jsc:package_tree_and_world) |
| Compilar o kernel | Não tem: ele vem com a base | [](jsc:kernel_gentoo) |
| Instalar o bootloader e escrever a lista dele | [](jsc:arch_bootloader), [](jsc:arch_grub_config) | [](jsc:gentoo_bootloader) |
| Reiniciar | [](jsc:arch_reboot) | [](jsc:gentoo_reboot) |

No Gentoo, você entra no sistema novo antes de escrever a tabela do que montar. No Arch Linux é o contrário: a tabela vem primeiro.

## O que o help mostra

```session
{"lines": [{"prompt": "root@archiso ~ # ", "text": "help", "typed": true}, {"text": "This is the Arch Linux installation medium."}, {"text": "Nothing here installs itself: the steps are typed by hand, in"}, {"text": "order, and every tool is the real one."}, {"text": ""}, {"text": "The whole walkthrough is in /root/install.txt"}, {"text": "    less /root/install.txt"}, {"text": "A tool that is running can be stopped with CTRL+C."}], "look": "jsc:guide/terminal/zsh", "title": "Arch Linux"}
```

Os terminais deste livro estão em inglês. Com o jogo em português, as respostas saem em português, mas os comandos são os mesmos. No Gentoo, o help fala do Gentoo, e o prompt é livecd em vez de root@archiso.

## As configurações de todos os passos

O dono do servidor pode exigir mais antes do reboot. Cada distribuição tem uma configuração para isso no arquivo jscomputers-server.toml, e as duas vêm desligadas.

A {{table}} mostra o que cada uma acrescenta.

Table: As configurações de todos os passos

| Configuração | Padrão | Ligada, o reboot também pede |
| --- | --- | --- |
| Todos os passos do Arch (`install_by_hand.arch_every_step`) | Desligada | O relógio de hardware ajustado e um nome para a máquina. |
| Todos os passos do Gentoo (`install_by_hand.gentoo_every_step`) | Desligada | Os bind mounts, um perfil, a atualização do @world, o link do kernel e um nome para a máquina. |

Elas só mudam o que o reboot recusa. Os comandos respondem do mesmo jeito com elas ligadas ou não, então o que você digita não muda. A lista básica, que o reboot sempre confere, está em [Quando a reinicialização é recusada](jsc:when_reboot_refuses).

## Se algo der errado

> [!PROBLEM] O reboot responde "O sistema novo não vai inicializar:", com uma lista embaixo.
> Cada linha diz o que falta e, entre parênteses, o passo que resolve. Faça esse passo e digite reboot de novo.

> [!PROBLEM] O reboot responde "reboot: você está dentro do sistema novo. saia primeiro."
> Digite exit para sair do sistema novo, e depois reboot.

> [!SEE] jsc:installing, jsc:the_systems
