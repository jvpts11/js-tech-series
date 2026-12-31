---
section: desktop_environments
order: 262
icon: jsc:monitor
---
# Áreas de trabalho

A área de trabalho é a parte gráfica do sistema: as janelas, a barra ou painel, e o menu com os programas. Sem uma, o sistema fica no terminal, que é só um prompt onde você digita comandos. Todo Frames já vem com a sua, e os sistemas da Quince, o Linux Mint e o ChromoOS também. Já a maioria das distribuições Linux e os BSDs não trazem nenhuma, então você instala como um pacote. No UNIX System V só existe uma, o Common Desktop Environment (CDE).

> [!DEFINE] Pacote
> Um programa que o gerenciador de pacotes do sistema instala, atualiza e remove pelo nome.

> [!DEFINE] Ambiente de área de trabalho
> A parte gráfica que o sistema abre: as janelas, o painel e o menu com os programas.

São quatro as que você pode colocar num sistema. Cada uma tem a cara dela, e chama os programas do jeito dela. As eras que cada uma pede estão explicadas em [](jsc:eras).

A {{table}} mostra as quatro.

```table
{"caption": "As áreas de trabalho que você pode colocar", "heads": ["Área de trabalho", "Roda em", "A partir da era", "Disco para instalar", "Memória num computador Legacy"], "rows": [[{"words": "KDE Plasma"}, {"words": "Linux, os BSDs, Solarix, PK-UX"}, {"words": "Legacy"}, {"amount": 256, "unit": "MB"}, {"amount": 80, "unit": "MB"}], [{"words": "GNOME"}, {"words": "Linux, os BSDs, Solarix, PK-UX"}, {"words": "Legacy"}, {"amount": 192, "unit": "MB"}, {"amount": 72, "unit": "MB"}], [{"words": "Cinnamon"}, {"words": "Linux, os BSDs, Solarix, PK-UX"}, {"words": "Standard"}, {"amount": 160, "unit": "MB"}, {"words": "não roda; 224 MB num Standard"}], [{"words": "CDE"}, {"words": "UNIX System V, Linux, os BSDs, Solarix, PK-UX"}, {"words": "Legacy"}, {"amount": 32, "unit": "MB"}, {"amount": 8, "unit": "MB"}]]}
```

Os números são do próprio mod. Num computador mais novo elas gastam mais memória: o dobro num Transition em relação a um Legacy, 4 vezes num Standard, 8 num Advanced e 16 num Exa. E isso se soma ao que o sistema já gasta.

Alguns sistemas trazem uma que só eles têm: o OpenWindows no Solarix 2 ([](jsc:solarix_editions)), o CTWM no NetBSD ([](jsc:netbsd_system)) e a estante do ChromoOS ([](jsc:chromo_os)).

A aparência muda com a era. Num computador Legacy, o KDE é o KDE 2 e o GNOME é o GNOME 1. Num Transition, eles são o KDE 4 e o GNOME 2, e da era Standard em diante ganham a cara moderna. O Cinnamon e o CDE são sempre iguais.

Cada área de trabalho traz os programas dela. KDE Plasma, GNOME e Cinnamon trazem os mesmos: Rede, Este Computador, Configurações, Arquivos, o Editor, o Prompt de Comando, o Monitor do Sistema, a Calculadora, a Ajuda, o Reprodutor de Mídia, uma ferramenta de disco e o Fireferret, para a web. O KDE Plasma ainda tem o KRDC, e o GNOME as Conexões, que mostram a tela de outro computador. O Gerenciador de Rede também vem, só que aparece apenas num Mainframe ([](jsc:mainframes)). O que você instalar depois entra no menu junto com eles.

O CDE traz um conjunto próprio, com o Netscope Navigator para a web. Ele não tem Este Computador: quem faz esse papel são as Informações da Estação de Trabalho ([](jsc:cde_workstation_info)).

Uma área de trabalho instalada só aparece na próxima vez que o computador liga, porque é no autoteste que ele confere o que tem. Então reinicie depois de instalar ([](jsc:firmware)).

Dá para ter mais de uma no mesmo computador. Nesse caso, toda vez que ele liga aparece uma tela de entrada antes: escolha ali a sessão que você quer e entre. Ela lembra da última que você usou.

> [!DEFINE] Tela de entrada
> A tela de login de um computador que tem mais de uma área de trabalho. É nela que você escolhe qual abrir.

## Se algo der errado

> [!PROBLEM] O sistema abre num prompt, sem janelas.
> Nenhuma área de trabalho está instalada. Veja como colocar uma em [](jsc:install_a_desktop).

> [!PROBLEM] Você instalou uma, e a tela continua no prompt.
> Ela só aparece na próxima inicialização. Digite reboot.

> [!PROBLEM] O computador abriu uma área de trabalho que você não queria.
> Ele tem mais de uma. Reinicie, e escolha a outra no menu de sessão da tela de entrada.

> [!PROBLEM] O computador é Vintage, e a tela só mostra o terminal.
> Todas as desta página pedem hardware Legacy ou mais novo, e o Cinnamon pede Standard. Use um computador mais novo.

> [!SEE] jsc:install_a_desktop, jsc:desktop_keys, jsc:desktop_program_names, jsc:the_systems, jsc:cde
