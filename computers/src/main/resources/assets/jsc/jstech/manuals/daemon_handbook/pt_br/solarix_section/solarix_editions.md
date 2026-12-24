---
section: solarix_section
order: 370
---
# As edições do Solarix

O Solarix é um Unix para servidores e estações de trabalho. Quem fazia era a Sun Mesosystems, e a partir do Solarix 11 é a Prophet, que comprou a Sun. Ele já abre com uma área de trabalho, e o prompt fica a um clique. O motivo para usar ele é o que os outros não têm: dividir um servidor em zonas ([](jsc:solarix_zones)), instalar outras máquinas sem ninguém na frente delas ([](jsc:solarix_network)), e dar uma mesa para cada jogador com os Sun Ray.

Tem uma edição para cada era ({{table}}). Cada uma pede um computador da era dela ou mais novo, com um dos processadores da tabela. Como ele roda nos SPARC da Sun e também em x86, um computador comum dá conta.

```table
{"caption": "As edições do Solarix", "heads": ["Edição", "A partir da era", "Processadores", "Disco que ocupa", "Memória enquanto roda", "Área de trabalho"], "rows": [[{"words": "Solarix 2"}, {"words": "Vintage"}, {"words": "SPARC, x86"}, {"amount": 150, "unit": "MB"}, {"amount": 16, "unit": "MB"}, {"words": "OpenWindows"}], [{"words": "Solarix 8"}, {"words": "Legacy"}, {"words": "SPARC, x86"}, {"amount": 2048, "unit": "MB"}, {"amount": 64, "unit": "MB"}, {"words": "CDE"}], [{"words": "Solarix 9"}, {"words": "Legacy"}, {"words": "SPARC V9, x86"}, {"amount": 3072, "unit": "MB"}, {"amount": 96, "unit": "MB"}, {"words": "CDE"}], [{"words": "Solarix 10"}, {"words": "Transition"}, {"words": "SPARC V9, x86"}, {"amount": 5120, "unit": "MB"}, {"amount": 384, "unit": "MB"}, {"words": "GNOME"}], [{"words": "Prophet Solarix 11"}, {"words": "Standard"}, {"words": "SPARC V9, x86-64"}, {"amount": 8192, "unit": "MB"}, {"amount": 1024, "unit": "MB"}, {"words": "GNOME"}], [{"words": "Prophet Solarix 11.4"}, {"words": "Advanced"}, {"words": "SPARC V9, x86-64"}, {"amount": 12288, "unit": "MB"}, {"amount": 2048, "unit": "MB"}, {"words": "GNOME"}]]}
```

> [!DEFINE] Solarix 2
> O primeiro Solarix, da era Vintage, com o OpenWindows como área de trabalho.

> [!DEFINE] Solarix 8
> O Solarix da era Legacy, com o CDE.

> [!DEFINE] Solarix 9
> O segundo Solarix da era Legacy, também com o CDE.

> [!DEFINE] Solarix 10
> O Solarix da era Transition, que trouxe o GNOME, as zonas, o ZFS e o DTrace.

> [!DEFINE] Prophet Solarix 11
> O Solarix da era Standard, já da Prophet, depois que ela comprou a Sun.

> [!DEFINE] Prophet Solarix 11.4
> O último Solarix, da era Advanced.

> [!DEFINE] OpenWindows
> A área de trabalho do Solarix 2, no estilo OPEN LOOK: menus no botão direito, alfinetes que deixam um menu aberto, e o DeskSet, os programas da Sun.

## Como instalar

O disco dele você consegue como o de qualquer outro sistema ([](jsc:installing)). O instalador é todo em texto, e pergunta tudo numa página só.

1. Inicie o computador pelo disco: aperte [[F12]] enquanto ele liga e escolha o disco ([](jsc:boot_menu)).
2. Escolha em qual disco instalar com CIMA e BAIXO. Se já tem outro sistema nele, aperte 1 para apagar, ou 2 para instalar ao lado.
3. Digite o nome do computador e aperte [[Enter]].
4. Espere a cópia, tire o disco de instalação e aperte [[Enter]] para reiniciar.

Deu certo quando a área de trabalho da tabela aparece. O [[F3]] sai do instalador, enquanto a cópia não começou.

## Servindo os Sun Ray

Do Solarix 8 em diante, um computador pode servir a própria área de trabalho para os Sun Ray da rede, desde que tenha o Sun Ray Server Software instalado. Cada jogador anda com um cartão inteligente, e o cartão mostra a sessão dele em qualquer unidade ([](jsc:sun_ray)). O utwho lista a sessão de cada cartão.

```command
id: jsc:command/solarix/utwho
```

## Se algo der errado

> [!PROBLEM] O instalador diz que o sistema precisa de outro hardware.
> O computador é mais antigo que a edição, ou o processador dele não está na tabela. Pegue a edição da sua era ([](jsc:processors)).

> [!PROBLEM] O utwho diz "Nenhuma sessão Sun Ray neste servidor."
> Ninguém colocou um cartão numa unidade ainda, ou nenhuma unidade alcança este servidor. Ele precisa rodar o Sun Ray Server Software, na mesma rede em que as unidades estão.

> [!SEE] jsc:cde, jsc:gnome, jsc:solarix_packages, jsc:the_systems
