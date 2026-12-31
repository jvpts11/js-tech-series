---
section: frames_machine_tools
order: 222
---
# O Gerenciador de Dispositivos

O Gerenciador de Dispositivos mostra o hardware da máquina e em que porta cada coisa está ligada. Ele serve para ver se o computador achou um aparelho, quais portas estão livres, e para desativar um aparelho, que é fazer o computador parar de usar ele, ou ativar de novo. Só existe no Frames, e vem em todas as edições.

A cara dele muda com a edição. No Frames 95 ele se chama Sistema, e a janela é a das Propriedades do Sistema: no alto ficam botões redondos para escolher a visão, e embaixo da lista, os botões do que dá para fazer. No Frames XP e no 7 é uma janela de console, com as visões no menu Exibir. Do Frames 10 em diante, as visões ficam na própria linha dos menus.

A {{table}} mostra as visões:

Table: As visões

| Visão | Como a lista é separada |
| --- | --- |
| Dispositivos por tipo | Pelo que cada aparelho é. |
| Dispositivos por conexão | Por como cada aparelho está ligado. |
| Dispositivos por porta | Pela porta em que cada aparelho está. As portas livres também aparecem. |

Do Frames XP em diante a janela tem quatro menus, que estão na {{table}}. O botão direito num aparelho abre as mesmas opções do menu Ação.

Table: Os menus da janela

| Menu | Opções |
| --- | --- |
| Arquivo | Sair |
| Ação | Ativar ou Desativar, Atualizar driver... (cinza), Desinstalar (cinza), Propriedades e Atualizar |
| Exibir | As três visões, e Mostrar dispositivos ocultos (cinza) |
| Ajuda | Sobre o Gerenciador de Dispositivos (cinza) |

As opções cinza estão ali porque a janela de verdade tem, mas não fazem nada. A barra de baixo conta os aparelhos, e avisa quando algum precisa de atenção, como uma fonte já gasta.

## Desativando um aparelho

1. Escolher o aparelho na lista.
2. Abrir o menu Ação e escolher Desativar. Se ele já estiver desativado, aparece Ativar. No Frames 95, apertar o botão Desativar.
3. Olhar a lista: o aparelho desativado aparece riscado.

O aparelho desativado continua ligado na porta, e você pode ativar de novo quando quiser. Só dá para desativar o que está numa porta deste computador.

## O que para quando você desativa

Table: O que para em cada aparelho

| Aparelho | O que para |
| --- | --- |
| Monitor | Fica escuro, e a memória de vídeo dele deixa de contar. |
| Alto-falante | Fica mudo. |
| Qualquer Interface de Redstone | Não lê nem solta sinal. |
| Gateway de Rede | Não funciona enquanto o dono dele estiver desativado. |
| Dock Station e as unidades | O computador não lê o que está nelas. |

> [!DEFINE] Porta
> Um encaixe da máquina, como um slot de placa ou uma porta de cabo, onde um aparelho é ligado.

> [!DEFINE] Hub
> Um aparelho que acrescenta portas. O que está ligado num hub aparece embaixo dele na lista.

Um hub também é um aparelho, então desativar ele desativa tudo o que está embaixo. E se você desligar um aparelho do cabo, ele esquece que estava desativado: quando for ligado de novo, volta ativado.

## Se algo der errado

> [!PROBLEM] O aparelho que você quer desativar não está na lista.
> Só dá para desativar o que está numa porta deste computador. Ligue ele primeiro ([](jsc:peripheral_cables)).

> [!PROBLEM] Você desativou o único monitor do computador.
> Quebre o cabo periférico dele e coloque de novo. Ele volta ativado ([](jsc:disable_device)).

> [!PROBLEM] Tudo o que está num hub ficou desativado.
> Ative o hub de novo. Um aparelho que você tinha desativado sozinho continua assim, então ative ele também.

> [!PROBLEM] Atualizar driver, Desinstalar e Mostrar dispositivos ocultos estão cinza.
> Aqui eles não fazem nada. O que funciona é Ativar e Desativar.

> [!SEE] jsc:disable_device, jsc:peripheral_cables
