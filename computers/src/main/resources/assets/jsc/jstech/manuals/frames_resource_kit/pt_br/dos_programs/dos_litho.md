---
section: dos_programs
order: 207
---
# O Midsoft Lithography e as teclas dele

O Midsoft Lithography mostra a Estação de Litografia ligada ao computador e grava as máscaras que ela usa para expor os wafers ([](jsc:mask_writing)). A máscara é o desenho de um tipo de chip, então é com este programa que você faz chips da era Legacy em diante. Digite litho no prompt e ele abre: no MC-DOS e no [MC-NET](jsc:mc_net) ocupa a tela inteira, e num sistema com área de trabalho abre como janela.

Ele não vem com o sistema. É um programa da Midsoft, da era Vintage, e por isso vem em disquete: procure nas construções abandonadas dessa era ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Com o disquete numa Unidade de Disquete ligada ao computador, digite install litho ([](jsc:programs)). Também é preciso um cabo periférico da estação até este computador. Depois, para gravar uma máscara, você deve:

1. Colocar uma Máscara Virgem na estação.
2. Digitar litho no prompt e apertar [[Enter]].
3. Apertar [[Tab]] até acender o tipo de chip que você quer, e escolher a máscara dele com as setas para cima e para baixo.
4. Apertar [[W]] para gravar. A linha em cima das teclas mostra quanto já foi.
5. Conferir, no fim, se o slot de máscara da estação mostra a máscara nova, e apertar [[F3]] para voltar ao prompt.

O lado esquerdo da tela é a estação: o que ela está fazendo, o wafer que está expondo, a memória que o computador reserva para ela, os líquidos e gases, e o que está no slot de máscara. Se houver mais de uma estação ligada ao computador, [[S]] passa para a próxima.

A mesma tela serve para mais duas máquinas no cabo. Com uma Injetora, [[W]] corta um molde no Bloco de Molde Virgem que está nela. Já com uma impressora com Filme Virgem na bandeja, [[W]] imprime um filme.

```command
id: jsc:command/mc_dos/litho
```

## Se algo der errado

> [!PROBLEM] O prompt responde "Comando ou nome de arquivo inválido" ao litho.
> O programa não está instalado neste computador. Instale pelo disquete dele ([](jsc:programs)).

> [!PROBLEM] A tela diz "Nenhuma Estação de Litografia está ligada a este computador".
> Passe um cabo periférico da Porta Periférica de uma estação Legacy ou mais nova até este computador.

> [!PROBLEM] [[W]] responde "A estação está expondo: troque a máscara quando o wafer sair".
> A estação não grava máscara enquanto expõe um wafer. Espere o wafer sair e depois troque a máscara.

> [!PROBLEM] [[W]] responde "Ponha uma Máscara Virgem na estação para gravar uma máscara nela".
> O slot de máscara está vazio, ou tem uma máscara já gravada. Coloque uma Máscara Virgem nele.

> [!SEE] jsc:mask_writing, jsc:lithography_stations
