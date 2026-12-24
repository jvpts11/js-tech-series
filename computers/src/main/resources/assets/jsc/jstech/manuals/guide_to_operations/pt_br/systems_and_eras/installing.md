---
section: systems_and_eras
order: 12
icon: jsc:usb_flash_drive
covers_family: jsc:installing
---
# Instalando um sistema

Um computador sem sistema é só uma caixa que mostra o firmware. O sistema é o que você usa de verdade, com os seus arquivos e programas. Para instalar um, você liga o computador pela mídia de instalação dele e segue o instalador.

## O que você precisa ter

- Um computador que liga, com um monitor ([](jsc:first_computer)).
- Um disco nele com espaço para o sistema. A página dos sistemas diz quanto cada um ocupa, e ajuda você a escolher ([](jsc:the_systems)).
- A mídia de instalação do sistema, e uma unidade que leia ela. A unidade precisa estar ligada ao computador, como qualquer outro dispositivo ([](jsc:drives)).

As mídias de instalação estão nos baús das construções abandonadas, e o baú principal de cada uma sempre tem um sistema com janelas ([](jsc:abandoned_buildings)). O Programador vende os sistemas de cada era ([](jsc:computer_villagers)), e o Easy Disc Creator copia as que você já tem ([](jsc:easy_disc_creator)). No criativo, elas ficam na aba da era delas. Não existe receita para fazer uma.

Cada era tem a sua mídia, que vai em uma unidade que leia ela:

```table
{"caption": "As mídias de instalação de cada era", "rows": [[{"words": "Vintage"}, {"words": "Disquete, em uma Unidade de Disquete"}], [{"words": "Legacy"}, {"words": "CD-ROM, em uma Unidade de CD"}], [{"words": "Transition"}, {"words": "DVD-ROM, em uma Unidade de DVD"}], [{"words": "Standard, Advanced e Exa"}, {"words": "Pen drive, em uma Dock Station ou na porta USB do gabinete"}]]}
```

Já os programas vêm em mídias próprias. Na era Standard eles vêm em DVD-ROM, na Advanced e na Exa em Blu-ray, e nas três os serviços em segundo plano vêm em pen drive.

## Passo a passo

1. Coloque a mídia de instalação em uma unidade ligada ao computador.
2. Ligue o computador e olhe o monitor ([](jsc:turning_on)). Se o disco não tem nenhum sistema, o Setup abre sozinho. Se já tem um, aperte [[DEL]] para abrir o Setup, ou [[F12]] para o Menu de Inicialização, enquanto ele faz o teste.
3. Escolha a mídia na página Boot do Setup ([](jsc:setup_utility)), ou no Menu de Inicialização ([](jsc:boot_menu)), e inicie por ela.
4. Siga as páginas do instalador até o fim. Ele pergunta em qual disco instalar, e quase todos perguntam também o hostname do computador ([](jsc:addresses)).
5. Tire a mídia, se o instalador pedir, e deixe o computador reiniciar.

Deu certo quando o computador abre o sistema pelo próprio disco. A mídia não se gasta na instalação, então guarde ela para o próximo computador.

Da era Legacy em diante, dá até para instalar sem mídia nenhuma: um computador em uma rede com um Mirror abre o instalador pelo cabo ([](jsc:network_boot)).

Nem todo sistema leva você pela mão. O Arch Linux e o Gentoo abrem um sistema provisório direto da mídia, e quem coloca o sistema no disco é você, comando por comando ([](jsc:book_linux_by_hand)). O Gentoo ainda compila os programas dele a partir do código.

Uma configuração do servidor pode fazer os dois pedirem todos os passos. No arquivo jscomputers-server, install_by_hand.arch_every_step e install_by_hand.gentoo_every_step vêm desligadas. Com a primeira ligada, o Arch pede o guia inteiro, mais o relógio de hardware e um nome para a máquina. Com a segunda, o Gentoo pede o manual inteiro.

Todo sistema precisa de hardware da era dele ou mais novo. O Frames 10, por exemplo, não entra em um computador Legacy, e o instalador avisa ([](jsc:the_systems)). Para ter dois sistemas no mesmo computador, dê a cada um a sua partição, ou o seu disco ([](jsc:two_systems_on_a_disk)).

## Se algo der errado

> [!PROBLEM] O disco não aceitou o sistema.
> Não tem espaço para ele no disco. Use um disco maior, ou um de uma era mais nova, que guarda mais ([](jsc:items_as_data)).

> [!PROBLEM] A instalação não pôde ser gravada no disco (sem espaço ou sem disco).
> O disco está cheio, ou não está ligado ao computador. Confira o disco e o espaço dele.

> [!PROBLEM] A mídia foi retirada antes que o sistema fosse gravado.
> Deixe a mídia na unidade até o instalador terminar.

> [!PROBLEM] Não há instalador nessa mídia.
> Ela não é a mídia de instalação de um sistema. Use a do sistema que você quer.

> [!PROBLEM] Nenhum sistema instalável em uma unidade conectada.
> Coloque a mídia de instalação em uma unidade ligada ao computador ([](jsc:drives)).

> [!PROBLEM] O instalador pede o disco de instalação em uma unidade conectada.
> Coloque a mídia de instalação daquele sistema em uma unidade ligada ao computador ([](jsc:drives)).

> [!PROBLEM] O instalador diz que o sistema precisa de outro hardware.
> Instale em um computador que tenha o hardware que ele pede ([](jsc:eras)).

> [!PROBLEM] O computador abre o sistema antigo, e não o instalador.
> Ele sempre liga pelo disco, e nunca pela mídia sozinho. Aperte [[F12]] durante o teste, e escolha a mídia no Menu de Inicialização ([](jsc:boot_menu)).

> [!SEE] jsc:the_systems, jsc:drives, jsc:firmware
