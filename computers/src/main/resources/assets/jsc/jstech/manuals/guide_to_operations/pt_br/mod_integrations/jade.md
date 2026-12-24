---
section: mod_integrations
order: 161
---
# Jade

O Jade é um mod que diz o que é aquilo que você está olhando. Você mira em um bloco, e uma caixinha mostra o nome dele e algumas linhas de informação. Ele é opcional, e não tem nada para configurar: basta instalar, e os blocos desta série que têm alguma coisa para contar colocam as linhas deles na caixa, embaixo do nome.

Na prática, ele serve para você descobrir por que uma máquina está parada só de olhar para ela, sem abrir a janela.

## O que a caixa diz

As máquinas contam o que estão fazendo: as máquinas da cadeia do J's Computers, as do J's Industrial e qualquer outra feita em cima do J's Core. A {{table}} mostra as linhas.

Table: As linhas de uma máquina

| Linha | Quando ela aparece |
| --- | --- |
| Trabalhando ou Parada | Em uma máquina que faz receitas: quanto da peça já foi feito, em porcentagem, ou que ela está parada. Se faltar energia, a linha seguinte diz com quanta velocidade ela ficou. |
| Estado | O estado da máquina, como trabalhando, esperando entrada, saída cheia, sem energia ou desligada na chave. |
| Formado | Em uma máquina multibloco: se ela está formada, o tamanho, quando o Jade mostra detalhes, e quantas receitas ela faz ao mesmo tempo. Se não estiver formada, a linha diz o que falta e onde. |
| Saúde | Quando a máquina está danificada. |
| Temperatura | Em um bloco que guarda calor. |
| Velocidade | Em um bloco que gira com energia mecânica, junto com o torque, se for um medidor de torque, e a potência da rede dele, ou que a rede travou. |
| Dono | Em um bloco que tem dono. |

Outros blocos do J's Computers também têm linhas próprias:

Table: As linhas dos outros blocos do J's Computers

| Bloco | O que a caixa diz |
| --- | --- |
| Um UPS e o Módulo de Energia de um Mainframe | O modo e a carga da bateria. Quando o Jade mostra detalhes, também quanto cabe nela. |
| Uma unidade de mídia, como a Unidade de Disquete | A qual computador ela está ligada e onde ele está, ou que não está ligada a nenhum. |
| Os módulos de um Mainframe, um Rack de Servidores e um CDU | Em um bloco que tem uma porta, qual é a porta. |

Uma peça de cabo, ou uma peça em um espaço de peças, aparece com o nome dela e o que ela diz que está fazendo. O bloco de cabos, o banco de baterias, o conversor de energia, o respiro de gás e as portas de um multibloco também têm linhas.

Já o resto dos blocos do J's Computers, inclusive os computadores, não conta nada para o Jade, então aparece só o nome. Nesses casos, abra a janela do bloco ou leia a página dele neste guia.

## Com o seu estilo

A caixa usa o estilo que você escolheu para a série: o fundo, a borda e as cores do texto. Você escolhe nas configurações do J's Core, que abrem pela lista de mods do jogo, em "Estilo de todas as telas". Sem nenhum estilo escolhido, o Jade usa o tema dele.

## Se algo der errado

> [!PROBLEM] O Jade mostra só o nome de um bloco do J's Computers.
> A maioria dos computadores e aparelhos não conta nada para o Jade. Leia a página do bloco neste guia, que explica a janela e as peças dele.

> [!PROBLEM] A caixa do Jade não usa o seu estilo.
> Você não escolheu um estilo para todas as telas, e aí o Jade usa o tema dele. Escolha um nas configurações do J's Core.
