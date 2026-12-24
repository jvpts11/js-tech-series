---
section: dos_basics
order: 204
---
# Instalando o MC-DOS

O MC-DOS é o sistema da era Vintage, e nele tudo se faz digitando comandos no prompt ([](jsc:the_systems)). Ele só se instala por mídia: um disquete, numa Unidade de Disquete. O instalador copia o sistema para o disco que você escolher, e daí em diante o computador liga por esse disco.

A {{table}} mostra o que você precisa ter antes de começar.

```table
{"caption": "O que você precisa", "rows": [[{"words": "Computador"}, {"words": "Qualquer um com processador x86, da era Vintage ou mais novo ([](jsc:eras))."}], [{"words": "Mídia de instalação"}, {"words": "O disquete do MC-DOS."}], [{"words": "Unidade"}, {"words": "Uma Unidade de Disquete ligada ao computador ([](jsc:drives))."}], [{"words": "Espaço no disco"}, {"words": "4 megabytes (MB) livres no disco em que você vai instalar."}], [{"words": "Memória RAM"}, {"words": "1 megabyte (MB) enquanto o MC-DOS roda."}]]}
```

No modo sobrevivência, o disquete se compra de um aldeão Programador, que já pode vender ele no primeiro nível ([](jsc:computer_villagers)). No criativo ele fica na aba J's Computers - Vintage, onde também há um disco com o MC-DOS já instalado.

Quem começa a instalação é o firmware, o programa da placa-mãe que liga o computador ([](jsc:firmware)). Para instalar, você deve:

1. Colocar o disquete do MC-DOS na Unidade de Disquete.
2. Ligar o computador, apertar [[F12]] durante o autoteste e escolher o disquete no Menu de Inicialização ([](jsc:boot_menu)).
3. Ler a página "Bem-vindo ao Setup." e apertar [[Enter]].
4. Escolher um disco com as setas. A linha embaixo da lista diz o que o Setup vai fazer com ele.
5. Conferir o nome na linha "Nome do computador:", digitar outro se quiser, e apertar [[Enter]].
6. Esperar a barra encher. A página diz "O Setup está copiando MC-DOS para o disco."
7. Ler "A instalação do MC-DOS está concluída." e apertar [[Enter]] para reiniciar.

A {{table}} mostra as quatro páginas do Setup.

```table
{"caption": "As quatro páginas do Setup", "heads": ["Página", "Título na tela", "Teclas no rodapé"], "rows": [[{"words": "Boas-vindas"}, {"words": "Bem-vindo ao Setup."}, {"literal": "ENTER=Continuar  F3=Sair"}], [{"words": "Configurações"}, {"words": "O Setup usará as seguintes configurações:"}, {"literal": "ENTER=Continuar  F3=Sair"}], [{"words": "Cópia"}, {"words": "O Setup está copiando MC-DOS para o disco."}, {"words": "nenhuma"}], [{"words": "Fim"}, {"words": "A instalação do MC-DOS está concluída."}, {"literal": "ENTER=Reiniciar"}]]}
```

A página de configurações lista os discos do computador, cada um com o que ele guarda e o que tem livre, e já começa no primeiro que tem espaço. Um disco vazio é usado inteiro. Num disco que já tem alguma coisa, o MC-DOS vai para o espaço livre, ao lado do que está lá.

Quando o computador liga, a tela mostra uma linha para cada disco, como Drive C:, e depois a linha da versão, MC-DOS Version 1.0. Aí você está no prompt ([](jsc:dos_prompt)), e é assim que você sabe que deu certo.

> [!DEFINE] Firmware
> O programa da placa-mãe que liga o computador. Ele roda antes de qualquer sistema.

## Se algo der errado

> [!PROBLEM] Nada liga pelo disquete.
> A Unidade de Disquete não está ligada ao computador, ou o firmware não encontra ela. Ligue a unidade e depois confira o firmware ([](jsc:firmware)).

> [!PROBLEM] A primeira página diz "Nenhum disco desta máquina tem espaço para ele."
> O computador não tem disco, ou nenhum deles tem 4 megabytes (MB) livres. Coloque um disco num dos slots dele ([](jsc:disks)).

> [!PROBLEM] A tela diz "Sem espaço aqui. Apague este disco, ou escolha outro."
> O disco escolhido tem menos de 4 megabytes (MB) livres. Este Setup não tem tecla para apagar um disco, então escolha outro com as setas, ou aperte [[F3]] e coloque um disco com espaço ([](jsc:disks)).

> [!PROBLEM] Apertar [[Enter]] não faz nada na página de configurações.
> O disco escolhido não tem espaço, ou a linha "Nome do computador:" está vazia. Escolha um disco com espaço e dê um nome ao computador.

> [!PROBLEM] Apertar [[F3]] não faz nada.
> A cópia já começou, e o [[F3]] só funciona antes dela. Espere a última página.

> [!PROBLEM] A cópia para, e a tela diz "A mídia foi retirada antes que o sistema fosse gravado."
> Coloque o disquete de volta na unidade e comece a instalação de novo. Só tire ele na última página.

> [!SEE] jsc:dos_system_files, jsc:frames_which_machine
