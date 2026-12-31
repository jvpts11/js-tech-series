---
section: choosing_a_distribution
order: 285
---
# O que é uma distribuição e qual escolher

O Linux existe em várias versões, e cada uma delas se chama distribuição. Ela junta o kernel do Linux, os programas que rodam nele, um instalador e um gerenciador de pacotes. Como todas entendem os mesmos comandos e rodam os mesmos programas, o que você escolhe mesmo é como ela se instala, o que já vem com ela e quanto espaço ela ocupa.

A {{table}} mostra todas as que você pode instalar. Os números são do jogo, e não o que uma máquina de verdade pede.

```table
{"caption": "As distribuições", "heads": ["Distribuição", "A partir da era", "Disco que ocupa", "RAM enquanto roda", "Gerenciador de pacotes", "Abre em"], "rows": [[{"words": "Ubuntu"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}, {"literal": "apt"}, {"words": "um prompt"}], [{"words": "Debian"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 24, "unit": "MB"}, {"literal": "apt"}, {"words": "um prompt"}], [{"words": "Fedora"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}, {"literal": "dnf"}, {"words": "um prompt"}], [{"words": "Linux Mint"}, {"words": "Standard"}, {"amount": 12288, "unit": "MB"}, {"amount": 64, "unit": "MB"}, {"literal": "apt"}, {"words": "Cinnamon"}], [{"words": "ChromoOS"}, {"words": "Standard"}, {"amount": 6144, "unit": "MB"}, {"amount": 768, "unit": "MB"}, {"literal": "apt"}, {"words": "a área de trabalho dele"}], [{"words": "NixOS"}, {"words": "Transition"}, {"amount": 6144, "unit": "MB"}, {"amount": 96, "unit": "MB"}, {"literal": "nix-env"}, {"words": "GNOME"}], [{"words": "CachyOS"}, {"words": "Advanced"}, {"amount": 12288, "unit": "MB"}, {"amount": 96, "unit": "MB"}, {"literal": "pacman"}, {"words": "KDE Plasma"}], [{"words": "Arch Linux"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 12, "unit": "MB"}, {"literal": "pacman"}, {"words": "um prompt"}], [{"words": "Gentoo"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 12, "unit": "MB"}, {"literal": "emerge"}, {"words": "um prompt"}]]}
```

A era é o hardware mais antigo que aceita a distribuição, e dela em diante todos servem. O disco é o que o sistema ocupa sozinho, antes de qualquer programa ou área de trabalho, e a memória RAM é o que ele segura antes de você abrir alguma coisa. Se o disco tem menos espaço livre do que isso, o sistema não entra: veja [](jsc:installing_linux_keys).

## Qual pegar

- Quer janelas logo de cara, num computador Standard ou mais novo? Vá de Linux Mint ([](jsc:mint_overview)), ou de ChromoOS se for um notebook ([](jsc:chromo_os)).
- Para um servidor, ou um computador com pouco disco, use o Debian, que é o menor dos que têm instalador.
- Num computador Legacy, use Debian, Ubuntu ou Fedora, e acrescente uma área de trabalho se quiser.
- Para poder desfazer qualquer mudança na próxima vez que ligar, o NixOS ([](jsc:nixos_and_cachyos)).
- Para aprender como um sistema é montado por dentro, Arch Linux ou Gentoo, que você instala à mão ([](jsc:book_linux_by_hand)).

Este capítulo instala o Ubuntu, o Debian e o Fedora. Os três rodam o mesmo kernel, o 6.8-jsc, então o que muda de um para o outro é o disco, a memória e o gerenciador de pacotes.

A mídia de instalação de um sistema aparece nas construções abandonadas, e o Programador também vende ([](jsc:installing)).

## Colocando uma área de trabalho

O Ubuntu, o Debian e o Fedora abrem num console de texto, uma tela só com o prompt. A área de trabalho, aquela tela com janelas e menus, é um pacote à parte: você coloca durante a instalação ou depois. A {{table}} mostra as que o Linux aceita.

```table
{"caption": "Áreas de trabalho que você pode colocar", "heads": ["Área de trabalho", "Pacote", "A partir da era", "Disco para instalar", "RAM num computador Legacy", "RAM num computador Standard"], "rows": [[{"words": "KDE Plasma"}, {"literal": "kde-plasma"}, {"words": "Legacy"}, {"amount": 256, "unit": "MB"}, {"amount": 80, "unit": "MB"}, {"amount": 320, "unit": "MB"}], [{"words": "GNOME"}, {"literal": "gnome"}, {"words": "Legacy"}, {"amount": 192, "unit": "MB"}, {"amount": 72, "unit": "MB"}, {"amount": 288, "unit": "MB"}], [{"words": "Cinnamon"}, {"literal": "cinnamon"}, {"words": "Standard"}, {"amount": 160, "unit": "MB"}, {"words": "não roda"}, {"amount": 224, "unit": "MB"}], [{"words": "CDE"}, {"literal": "cde"}, {"words": "Legacy"}, {"amount": 32, "unit": "MB"}, {"amount": 8, "unit": "MB"}, {"amount": 32, "unit": "MB"}]]}
```

Como qualquer programa, a área de trabalho gasta mais memória num computador mais novo: o dobro num Transition em relação a um Legacy, 4 vezes num Standard, 8 num Advanced e 16 num Exa.

Ela vem do Mirror da rede. Então o computador precisa estar numa rede que tenha um, e o Mirror precisa ter aquela área de trabalho guardada ([](jsc:mirror_and_packages)). O passo a passo está em [](jsc:install_a_desktop).

> [!DEFINE] Distribuição
> Um sistema Linux completo, com o instalador, o gerenciador de pacotes e os tamanhos dele.

> [!DEFINE] Gerenciador de pacotes
> O comando que busca os programas de uma distribuição no Mirror e instala.

> [!DEFINE] Mirror
> O servidor de pacotes da rede: um computador que roda o programa Mirror Server. É dele que os instaladores e os gerenciadores de pacotes baixam tudo.

> [!DEFINE] Kernel
> O núcleo do sistema, a parte que roda os programas e conversa com a máquina. Aqui ele se chama 6.8-jsc.

## Se algo der errado

> [!PROBLEM] A página de área de trabalho do instalador só oferece "Nenhuma, somente o terminal".
> O instalador veio pela rede, de um Mirror que não tem nenhuma área de trabalho para este sistema. Instale pelo disco, ou instale sem e coloque uma depois ([](jsc:install_a_desktop)).

> [!PROBLEM] O Cinnamon não aparece na lista.
> O computador é mais antigo que a era Standard. Escolha KDE Plasma, GNOME ou CDE, ou use um computador Standard.

> [!SEE] jsc:installing_linux_keys, jsc:install_ubuntu, jsc:apt, jsc:dnf
