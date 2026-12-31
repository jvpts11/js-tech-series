---
section: systems_and_eras
order: 11
icon: jsc:floppy_disk
---
# Sistemas operacionais

O sistema operacional é o que aparece quando o computador termina de ligar, e é nele que todo programa roda. Sem um, o computador só mostra o firmware. Você escolhe o sistema na hora de instalar ([](jsc:installing)), e pode trocar depois, instalando outro.

Cada sistema pede hardware da era dele ou mais novo, ocupa espaço no disco em que é instalado, e gasta memória enquanto roda. Os programas também são de cada um: um programa de Frames não roda no Linux, a não ser que o Framer rode ele ([](jsc:framer)).

## Qual escolher

Table: Um sistema para cada caso

| Você quer | Use |
| --- | --- |
| Um primeiro computador, na era Vintage | O MC-DOS, que é o mais leve. Para ter janelas, o UNIX System V com o CDE, que vem em um disco à parte |
| Um primeiro Mainframe, ou um servidor da Vintage | O MC-NET, que mostra a rede na tela inteira ([](jsc:mc_net)) |
| Janelas, ícones e a maior quantidade de programas | O Frames da era do seu computador |
| Um servidor que seja só servidor | Debian, FreeBSD ou OpenBSD, que gastam pouca memória |
| Um Linux que já venha com área de trabalho | O Linux Mint ou o ChromoOS. O Ubuntu, o Debian e o Fedora ficam só no prompt até você colocar uma ([](jsc:distributions)) |
| Aprender como um sistema é montado | Arch Linux ou Gentoo |
| Usar um Quince | O sistema da Quince da era dele: na maioria deles nenhum outro serve ([](jsc:quince_systems)) |

A próxima tabela tem todos os sistemas, com o hardware mais antigo em que cada um roda e o espaço que ele ocupa.

```table
{"caption": "Os sistemas", "heads": ["Sistema", "Era mais antiga", "Espaço no disco", "Memória durante a execução"], "rows": [[{"words": "MC-DOS"}, {"words": "Vintage"}, {"amount": 4, "unit": "MB"}, {"amount": 1, "unit": "MB"}], [{"words": "MC-NET"}, {"words": "Vintage"}, {"amount": 8, "unit": "MB"}, {"amount": 2, "unit": "MB"}], [{"words": "UNIX System V"}, {"words": "Vintage"}, {"amount": 10, "unit": "MB"}, {"amount": 2, "unit": "MB"}], [{"words": "Frames 95"}, {"words": "Legacy"}, {"amount": 48, "unit": "MB"}, {"amount": 32, "unit": "MB"}], [{"words": "Frames XP"}, {"words": "Legacy"}, {"amount": 1536, "unit": "MB"}, {"amount": 128, "unit": "MB"}], [{"words": "Frames 7"}, {"words": "Transition"}, {"amount": 16384, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Frames 10"}, {"words": "Standard"}, {"amount": 16384, "unit": "MB"}, {"amount": 3072, "unit": "MB"}], [{"words": "Frames 11"}, {"words": "Advanced"}, {"amount": 20480, "unit": "MB"}, {"amount": 8192, "unit": "MB"}], [{"words": "Ubuntu"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}], [{"words": "Debian"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 24, "unit": "MB"}], [{"words": "Fedora"}, {"words": "Legacy"}, {"amount": 8192, "unit": "MB"}, {"amount": 48, "unit": "MB"}], [{"words": "Arch Linux"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 12, "unit": "MB"}], [{"words": "Gentoo"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 12, "unit": "MB"}], [{"words": "FreeBSD"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 16, "unit": "MB"}], [{"words": "OpenBSD"}, {"words": "Legacy"}, {"amount": 1024, "unit": "MB"}, {"amount": 12, "unit": "MB"}], [{"words": "Linux Mint"}, {"words": "Standard"}, {"amount": 12288, "unit": "MB"}, {"amount": 64, "unit": "MB"}], [{"words": "NixOS"}, {"words": "Transition"}, {"amount": 6144, "unit": "MB"}, {"amount": 96, "unit": "MB"}], [{"words": "CachyOS"}, {"words": "Advanced"}, {"amount": 12288, "unit": "MB"}, {"amount": 96, "unit": "MB"}], [{"words": "NetBSD"}, {"words": "Legacy"}, {"amount": 1024, "unit": "MB"}, {"amount": 8, "unit": "MB"}], [{"words": "Solarix 2"}, {"words": "Vintage"}, {"amount": 150, "unit": "MB"}, {"amount": 16, "unit": "MB"}], [{"words": "Solarix 8"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 64, "unit": "MB"}], [{"words": "Solarix 9"}, {"words": "Legacy"}, {"amount": 3072, "unit": "MB"}, {"amount": 96, "unit": "MB"}], [{"words": "Solarix 10"}, {"words": "Transition"}, {"amount": 5120, "unit": "MB"}, {"amount": 384, "unit": "MB"}], [{"words": "Prophet Solarix 11"}, {"words": "Standard"}, {"amount": 8192, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Prophet Solarix 11.4"}, {"words": "Advanced"}, {"amount": 12288, "unit": "MB"}, {"amount": 2048, "unit": "MB"}], [{"words": "PK-UX 11i v1.5"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "PK-UX 11i v2"}, {"words": "Legacy"}, {"amount": 6144, "unit": "MB"}, {"amount": 384, "unit": "MB"}], [{"words": "PK-UX 11i v3"}, {"words": "Transition"}, {"amount": 10240, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "NonStop OS J06.14"}, {"words": "Transition"}, {"amount": 8192, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Frames XP Edição de 64 Bits"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "Frames Server 2003"}, {"words": "Legacy"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "Frames Server 2008"}, {"words": "Transition"}, {"amount": 16384, "unit": "MB"}, {"amount": 1024, "unit": "MB"}], [{"words": "Frames 12"}, {"words": "Exa"}, {"amount": 32768, "unit": "MB"}, {"amount": 16384, "unit": "MB"}], [{"words": "Droidix"}, {"words": "Exa"}, {"amount": 16384, "unit": "MB"}, {"amount": 4096, "unit": "MB"}], [{"words": "ChromoOS"}, {"words": "Standard"}, {"amount": 6144, "unit": "MB"}, {"amount": 768, "unit": "MB"}], [{"words": "Quince System"}, {"words": "Vintage"}, {"amount": 1, "unit": "MB"}, {"amount": 1, "unit": "MB"}], [{"words": "Quince OS 9"}, {"words": "Legacy"}, {"amount": 400, "unit": "MB"}, {"amount": 32, "unit": "MB"}], [{"words": "Quince OS X"}, {"words": "Legacy"}, {"amount": 2048, "unit": "MB"}, {"amount": 128, "unit": "MB"}], [{"words": "Quince OS X Server"}, {"words": "Transition"}, {"amount": 4096, "unit": "MB"}, {"amount": 256, "unit": "MB"}], [{"words": "quinceOS"}, {"words": "Advanced"}, {"amount": 16384, "unit": "MB"}, {"amount": 4096, "unit": "MB"}], [{"words": "quinceOS 30"}, {"words": "Exa"}, {"amount": 24576, "unit": "MB"}, {"amount": 8192, "unit": "MB"}]]}
```

O MC-DOS é um prompt de comando. O UNIX System V é um shell, sem área de trabalho própria.

Cada edição do Frames roda na era dela e em todas as mais novas. O Frames 10 pede hardware Standard, o Frames 11 pede Advanced, e o Frames 12 pede Exa.

Os programas que você abre gastam memória além da do sistema, e quanto mais nova a era do computador, mais o mesmo programa gasta: em relação a um Legacy, é o dobro em um Transition, 4 vezes em um Standard, 8 vezes em um Advanced e 16 vezes em um Exa ([](jsc:frames_memory)). Na prática, coloque pelo menos o dobro da memória que o sistema pede, e mais ainda se você abre muitas janelas.

O Arch Linux e o Gentoo são instalados à mão, passo a passo. Os outros têm um instalador que guia você ([](jsc:installing)).

## As outras famílias

O Solarix é o Unix da Sun Mesosystems, que passou para a Prophet no Solarix 11. O Solarix 2 vem com o OpenWindows, e os seguintes com o CDE ou o GNOME. Do Solarix 10 em diante, dá para dividir um servidor em zonas, e os discos são ZFS ([](jsc:solarix_editions)). O PK-UX é o Unix da Pakard, e só roda em um processador Itanic; as estações de trabalho dele abrem no CDE, com as cores da Pakard ([](jsc:pk_ux_editions)). O NonStop OS, também da Pakard, roda em uma máquina só, o servidor Neverstop ([](jsc:neverstop)).

O NetBSD roda em quase tudo: x86, 68k, PowerPC, SPARC ou ARM. O X dele abre o CTWM.

Os sistemas da Quince só rodam nos processadores para os quais foram feitos: o Quince System em um 68k, o Quince OS 9 em um PowerPC, o Quince OS X em um PowerPC ou x86-64, e o quinceOS nos chips da própria Quince ([](jsc:quince_systems)).

O NixOS monta a máquina inteira a partir de um arquivo, e cada mudança vira uma geração, que você pode escolher de novo na hora de ligar. O CachyOS instala pacotes feitos para o nível do seu processador dentro do x86-64, que é o mais rápido que ele consegue rodar ([](jsc:nixos_and_cachyos)).

O Frames 12 traz o Autopilot, um assistente que roda no processador neural, quando ele dá TOPS (trilhões de operações por segundo) suficientes ([](jsc:frames_12)). O Frames XP Edição de 64 Bits, o Frames Server 2003 e o 2008 só rodam no Itanic. E o Droidix, o sistema de celular da Doodle, também roda em um computador e trabalha junto com o telefone que você carrega ([](jsc:droidix_pc)).

O ChromoOS é o sistema da Doodle para notebooks pequenos e, com o nome de ChromoOS Flex, para qualquer computador da era Standard ou mais novo. Se algum arquivo dele some, ele mesmo conserta ([](jsc:chromo_os)).

A {{table}} mostra o livro de ajuda de cada sistema.

Table: O livro de ajuda de cada sistema

| Sistema | Livro de ajuda |
| --- | --- |
| MC-DOS e as edições do Frames | Kit de Recursos do Frames |
| Ubuntu, Debian, Fedora, Linux Mint, NixOS, CachyOS, ChromoOS e Droidix | Guia de Referência do Linux |
| Arch Linux e Gentoo | Linux à Mão |
| FreeBSD, NetBSD, UNIX System V, Solarix, PK-UX e os sistemas da Quince | O Manual do Daemon |
| OpenBSD | Seguro por Padrão |
| MC-NET e NonStop OS | Este Guia de Operações |

Todos os livros estão na biblioteca ([](jsc:library)). A Ajuda de um computador abre primeiro no livro do sistema dele ([](jsc:help_on_a_computer)).

## Se algo der errado

> [!PROBLEM] O instalador recusa o sistema.
> O hardware é mais antigo do que a primeira era do sistema, ou o disco é pequeno demais para ele ([](jsc:installing)).

> [!PROBLEM] O computador é da era certa, mas o instalador diz que o sistema precisa de outro hardware.
> O sistema foi feito para outro tipo de processador, como o PK-UX, que é do Itanic. Veja qual é o conjunto de instruções do seu ([](jsc:processors)).

> [!PROBLEM] O sistema foi instalado, mas só aparece um prompt.
> Ele não tem área de trabalho própria. Coloque uma nele, ou escolha um sistema que já venha com a dele.

> [!SEE] jsc:installing, jsc:eras
