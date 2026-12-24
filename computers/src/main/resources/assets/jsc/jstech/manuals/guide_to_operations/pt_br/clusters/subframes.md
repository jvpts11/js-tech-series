---
section: clusters
order: 60
---
# Subframes

Um Subframe é um segundo Mainframe que ajuda o Mainframe da rede a dar conta do trabalho. Sozinho, o seu Mainframe faz tudo com a capacidade e as filas dele. Você coloca um Subframe quando a fila de trabalho não para de crescer, mesmo com todos os servidores respondendo ([](jsc:states_and_queues)).

O Subframe empresta uma parte da capacidade dele. Normalmente são 60%, e quem define isso é a opção Parcela do Subframe, na configuração do mod. Ele empresta as filas também, que são as placas de vídeo dele, então um Subframe sem placas de vídeo só empresta capacidade.

Ele só trabalha para um Mainframe que roda o mesmo motor que ele ([](jsc:engines)). E sem um Mainframe para ajudar, não empresta nada.

Não existe um Subframe para craftar. Você transforma um Mainframe em Subframe dando esse papel ao motor dele: marque Subframe na aba Serviços do Gerenciador de Rede dele, ou digite iqlengine role subframe no prompt. A partir daí ele não causa conflito de rede, não guarda um índice próprio e trabalha para o orquestrador da rede.

> [!DEFINE] Orquestrador
> O Mainframe que comanda a rede: é dele o índice, as Operations e o motor.

## Como colocar um Subframe

1. Monte um segundo Mainframe e instale um sistema nele, como a página dele explica ([](jsc:mainframes)). Ele já vem com o Midsoft IQL Server. Se o seu orquestrador roda outro motor, instale esse também ([](jsc:engine_services)).
2. Mude o papel dele antes de ligar ele na sua rede: marque Subframe na aba Serviços, ou digite iqlengine role subframe no prompt, que responde "o motor deste Mainframe agora faz o papel de subframe".
3. Ligue ele na rede com cabo de backbone, como o primeiro Mainframe ([](jsc:data_cables)).
4. Deixe ele ligado e rodando o mesmo motor do orquestrador. Um Subframe desligado, ou com o motor parado, não empresta nada.

Para saber se deu certo, abra a aba Serviços no Gerenciador de Rede do orquestrador. Ela lista os Subframes com o que cada um empresta, como em "empresta 120 it/t e 2 filas". Um que roda outro motor aparece como reserva, e a aba também diz quem assume a rede se o orquestrador cair. No prompt, iqlengine role sozinho responde qual papel o motor daquele Mainframe está fazendo.

Para ele voltar a comandar uma rede, marque Orquestrador, ou digite iqlengine role orchestrator. Só que, se a rede já tiver um orquestrador, isso é um conflito de rede.

## Quando o orquestrador cai

Quando o orquestrador cai e ninguém comanda a rede por 60 ticks, que são 3 segundos, outro assume. Se houver um Mainframe em failover, é ele ([](jsc:failover)). Se não houver, é um Subframe que roda o mesmo motor e, na falta desse, um que roda outro. Entre dois iguais, assume o que está mais para o oeste.

O motor da rede passa a ser o de quem assumiu, e as Operations que o orquestrador estava fazendo se perdem. O log de eventos da rede diz quem parou, quem assumiu, que motor está rodando agora e quantas Operations se perderam.

## Se algo der errado

> [!PROBLEM] A tela diz "Nenhum Subframe nesta rede."
> A rede não tem Subframe, então o Mainframe faz todo o trabalho sozinho.

> [!PROBLEM] A tela diz que um Subframe não vai receber trabalho até rodar o mesmo motor também.
> Coloque nele o mesmo motor do Mainframe ([](jsc:engines)).

> [!PROBLEM] A rede entra em conflito quando você liga o segundo Mainframe.
> O motor dele ainda faz o papel de orquestrador. Mude o papel para Subframe, como nos passos de cima, e o conflito acaba.

> [!PROBLEM] A aba Serviços diz que um Subframe está "sem trabalho".
> O motor dele está parado, ou não há orquestrador na rede para ele ajudar. Inicie o motor dele ([](jsc:engines)), e confira se o seu orquestrador está ligado.

> [!SEE] jsc:states_and_queues, jsc:engines, jsc:failover, jsc:mainframes
