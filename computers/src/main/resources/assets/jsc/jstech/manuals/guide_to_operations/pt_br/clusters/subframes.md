---
section: clusters
order: 60
icon: jsc:subframe
shows: [jsc:subframe]
covers_family: jsc:subframes
---
# Subframes

Um Subframe é um computador que ajuda o Mainframe da rede a dar conta do trabalho. Sozinho, o seu Mainframe faz tudo com a capacidade e as filas dele. Você coloca um Subframe quando a fila de trabalho não para de crescer, mesmo com todos os servidores respondendo ([](jsc:states_and_queues)).

O Subframe empresta uma parte da capacidade dele. Normalmente são 60%, e quem define isso é a opção Parcela do Subframe, na configuração do mod. Ele empresta as filas também, que são as placas de vídeo dele, então um Subframe sem placas de vídeo só empresta capacidade.

Ele só trabalha para um Mainframe que roda o mesmo motor que ele ([](jsc:engines)). E sem um Mainframe para ajudar, não empresta nada.

> [!DEFINE] Orquestrador
> O Mainframe que comanda a rede: é dele o índice, as Operations e o motor.

Existe um Subframe para cada era, da Vintage até a Exa.

## Como colocar um Subframe

O Subframe tem um bloco de largura, dois de altura e dois de fundo. Coloque o bloco dele embaixo, na frente. Se o espaço estiver livre, o gabinete se forma sozinho.

1. Clique no gabinete para abrir a tela de montagem ([](jsc:assembly_screen)) e coloque as peças: uma placa-mãe de servidor da era dele, pelo menos um processador com o cooler, memória, um disco e uma fonte. A {{table}} mostra quanto cabe.
2. Leve energia até ele com qualquer cabo de energia ([](jsc:power_supplies)).
3. Encaixe um Módulo de E/S e um Módulo de Console num dos lados dele, como num Mainframe ([](jsc:mainframe_modules)), ligue a máquina pela tela de montagem e instale um sistema num dos discos ([](jsc:installing)). Ele já vem com o Midsoft IQL Server. Se o seu orquestrador roda outro motor, instale esse também ([](jsc:engine_services)).
4. Ligue ele na rede com cabo de backbone, como o Mainframe ([](jsc:data_cables)). Não precisa configurar nada: ele começa a emprestar assim que entra na rede e nunca causa conflito.
5. Deixe ele ligado e rodando o mesmo motor do orquestrador. Um Subframe desligado, ou com o motor parado, não empresta nada.

Para saber se deu certo, abra a aba Serviços no Gerenciador de Rede do orquestrador. Ela lista os Subframes com o que cada um empresta, como em "empresta 120 it/t e 2 filas". Um que roda outro motor aparece como reserva, e a aba também diz quem assume a rede se o orquestrador cair.

Table: O que cabe num Subframe

```table
{"caption": "O que cabe num Subframe", "rows": [[{"words": "Placa-mãe"}, {"words": "1 EEB ou EATX, de servidor"}], [{"words": "Processadores, cada um com o seu cooler"}, {"words": "até 2"}], [{"words": "Memória"}, {"words": "até 8"}], [{"words": "Placas de expansão, contando as de vídeo"}, {"words": "até 6"}], [{"words": "Discos"}, {"words": "até 4"}], [{"words": "Fontes de alimentação"}, {"words": "1, e mais uma de reserva"}]]}
```

## A porta

As peças ficam atrás da porta. Clique na frente com a mão vazia para abrir, e clique no que está lá dentro para abrir a tela de montagem. Para fechar, clique na placa com o nome, em cima da porta, ou agache e clique em qualquer lado do gabinete.

Um clique em qualquer outro lado abre a tela de montagem direto. Nesse caso a porta fica aberta enquanto alguém está na tela e fecha depois.

O interruptor GRADE FRONTAL, na tela de montagem, também abre e fecha a porta, e ela fica como você deixou.

Três luzes na porta dizem como a máquina está: a verde acende quando ela está ligada, a âmbar quando as peças não formam um computador, e a azul quando ela está numa rede.

## O que ele soma

A tela de montagem mostra SOMA A e o nome do Mainframe para quem ele trabalha. Pare o mouse em cima para ver quantos itens por tick ele empresta. FILAS e BUFFER DE RAM dizem quanto ele soma ao que o Mainframe tem, como em "+2" e "+8.192 it". A faixa embaixo do gabinete conta as Operations da rede.

SOMA A diz NO COMANDO enquanto o Subframe comanda a rede ele mesmo.

## A segunda fonte

Cabe uma segunda fonte no Subframe, em cima da primeira na tela de montagem. Ela não é obrigatória, mas com ela a máquina aguenta perder a primeira: se a primeira falhar, ou se você tirar ela com a máquina ligada, a segunda entra no lugar na hora e nada para. A fonte que falhou fica no segundo lugar, com a borda em vermelho, até você tirar ([](jsc:power_supplies)).

## Módulos nas laterais

Os módulos do Mainframe também encaixam nas laterais do Subframe, até quatro de cada lado, para ter mais discos, placas ou memória. Use os da era dele ([](jsc:mainframe_modules)).

## Quando o orquestrador cai

Quando o orquestrador cai e ninguém comanda a rede por 60 ticks, que são 3 segundos, outro assume. Se houver um Mainframe em failover, é ele ([](jsc:failover)). Se não houver, é um Subframe que roda o mesmo motor e, na falta desse, um que roda outro. Entre dois iguais, assume o que está mais para o oeste.

O motor da rede passa a ser o de quem assumiu, e as Operations que o orquestrador estava fazendo se perdem. O log de eventos da rede diz quem parou, quem assumiu, que motor está rodando agora e quantas Operations se perderam.

Quando o seu Mainframe volta, o Subframe devolve a rede para ele, com o mesmo nome e os mesmos itens, e volta a emprestar. Você não precisa fazer nada.

## Um Mainframe como Subframe

Um Mainframe também pode emprestar, com os quatro processadores dele. Marque Subframe na aba Serviços do Gerenciador de Rede dele, ou digite iqlengine role subframe no prompt. Faça isso antes de ligar ele na sua rede, senão os dois Mainframes entram em conflito.

A partir daí ele empresta como um Subframe. A diferença aparece depois de uma queda: um Mainframe que assumiu a rede fica com ela, e o que voltou passa a ser o Subframe dele. Para ele comandar uma rede de novo, marque Orquestrador, ou digite iqlengine role orchestrator. E iqlengine role, sozinho, responde qual papel aquele motor está fazendo.

## Como craftar

A bancada de cada era monta a versão dela ([](jsc:electronics_workbench)). Aqui está a receita de cada era, da mais antiga para a mais nova.

```recipes
type: jsc:vintage_electronics
making: jsc:vintage_subframe
```

```recipes
type: jsc:legacy_electronics
making: jsc:legacy_subframe
```

```recipes
type: jsc:transition_electronics
making: jsc:transition_subframe
```

```recipes
type: jsc:standard_electronics
making: jsc:subframe
```

```recipes
type: jsc:advanced_electronics
making: jsc:advanced_subframe
```

```recipes
type: jsc:exa_electronics
making: jsc:exa_subframe
```

## Se algo der errado

> [!PROBLEM] A tela diz "Nenhum Subframe nesta rede."
> A rede não tem Subframe, então o Mainframe faz todo o trabalho sozinho.

> [!PROBLEM] A tela diz que um Subframe não vai receber trabalho até rodar o mesmo motor também.
> Coloque nele o mesmo motor do Mainframe ([](jsc:engines)).

> [!PROBLEM] A placa-mãe não entra.
> O Subframe usa as placas-mãe de servidor da era dele, EEB ou EATX. As MTX são do Mainframe.

> [!PROBLEM] O prompt diz "um Subframe muda de papel sozinho: ele empresta, e só comanda a rede enquanto o Mainframe não está".
> Você digitou iqlengine role num Subframe. O papel dele não se escolhe; só o de um Mainframe.

> [!PROBLEM] A aba Serviços diz que um Subframe está "sem trabalho".
> O motor dele está parado, ou não há orquestrador na rede para ele ajudar. Inicie o motor dele ([](jsc:engines)), e confira se o seu orquestrador está ligado.

> [!SEE] jsc:states_and_queues, jsc:engines, jsc:failover, jsc:mainframes, jsc:mainframe_modules
