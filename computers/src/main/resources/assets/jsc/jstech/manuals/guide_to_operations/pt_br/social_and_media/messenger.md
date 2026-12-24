---
section: social_and_media
order: 89
icon: jsc:personal_computer
---
# Messenger

O Messenger é o bate-papo da rede: quem está nela conversa em uma sala com todo mundo, ou só com uma pessoa. Para funcionar ele precisa de dois programas, os dois da Midsoft e da era Standard. O Midsoft Messenger é a janela em que você conversa, na área de trabalho. O Serviço de Mensagens é quem guarda as conversas, e ele roda em um servidor de rack.

> [!DEFINE] Midsoft Messenger
> A janela do Messenger, onde você lê e escreve as mensagens.

> [!DEFINE] Serviço de Mensagens
> O serviço de um servidor de rack que guarda as conversas da rede, para todos os Midsoft Messenger dela.

## Como preparar

1. Instale o Serviço de Mensagens em um servidor de um rack da rede, e deixe o servidor ligado ([](jsc:server_racks)). Um Computador Pessoal ou um Mainframe não aceitam ele.
2. Instale o Midsoft Messenger em cada computador que vai conversar. No Frames, precisa ser o XP ou mais novo. O ChromoOS já vem com ele.
3. Abra o programa. Se ele achou o serviço, as pessoas da rede aparecem na lista da esquerda.

O serviço vem em um pen drive, e o programa em um DVD. Procure nas construções abandonadas da era Standard, principalmente em um escritório da Midsoft ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Se o Mirror da sua rede já tem eles, instale `msgsvc` no servidor e `messenger` nos computadores ([](jsc:programs)). Cada um ocupa 48 megabytes (MB) de disco.

## A janela

Table: Partes do Messenger

| Parte | O que faz |
| --- | --- |
| Lista | As pessoas da rede, embaixo de Na rede. Todos é a sala que todo mundo lê, e mostra o nome da rede e quantas pessoas estão nela. Clique em um nome para falar só com aquela pessoa. A marca do lado do nome fica verde enquanto ela está ali. |
| Conversa | O que já foi dito, à direita, com o nome de quem falou em cima de cada linha. |
| Campo de texto | Onde você escreve a mensagem. |
| Enviar | Envia a mensagem. |
| Chamar a atenção | Dá um cutucão nos outros. |

[[Enter]] também envia a mensagem, e cabem no máximo 200 caracteres em cada uma. A janela pergunta ao servidor se tem novidade a cada 2 segundos. Quando você chama a atenção de alguém, aparece nos outros computadores uma linha avisando, com o seu nome.

## O Messenger em um portátil

Um smartphone ou um tablet da era Standard em diante também pode instalar o Messenger ([](jsc:portables)). Ele usa o mesmo Serviço de Mensagens, então também precisa daquele servidor na rede, e mostra as mesmas pessoas. A primeira tela lista as salas e as pessoas com quem dá para falar em particular. Abra uma sala para ler o que foi dito, com as suas mensagens à direita, e escreva no campo de baixo. Em uma sala com muita gente, o nome de quem falou aparece em cima da mensagem. Se você guardar o aparelho com o app aberto, a sala fica sabendo que você saiu. E, enquanto você não está lendo, uma mensagem para você chega como um alerta do portátil.

## Limites e custo

O serviço guarda as últimas 500 mensagens, e joga fora as mais antigas quando passa disso. Como o histórico fica no servidor, e não no seu computador, você encontra a conversa em qualquer computador da rede em que se sentar. Por outro lado, se tirarem o servidor de lá, ela vai junto.

O serviço ocupa 8 MB de memória sem ninguém conectado, e mais 2 MB para cada pessoa conectada. No disco, cada mensagem pesa o próprio texto e mais um pouquinho. A barra no pé da lista mostra quanto o serviço está pesando.

## Apagar conversas

Quem apaga as conversas guardadas é quem está usando o servidor do Serviço de Mensagens. Ali a lista ganha o botão Conversas guardadas, que abre uma janela com todas elas: quem participou, quantas linhas tem, o tamanho e quando foi a última fala. Dá para apagar uma ou todas. Uma conversa apagada some na hora de todos os Messengers, e ninguém é avisado.

No prompt do servidor, o msgsvc faz a mesma coisa: msgsvc list mostra as conversas com um número, msgsvc delete 2 apaga a segunda, msgsvc delete --all apaga todas, e msgsvc status diz o que o serviço guarda e quanto pesa ([](jsc:prompt_mainframe_verbs)).

## Se algo der errado

> [!PROBLEM] A janela diz Nenhum Serviço de Mensagens nesta rede.
> Instale o Serviço de Mensagens em um servidor de um rack desta rede, e deixe ele rodando. Se já está instalado, veja se o servidor está ligado.

> [!PROBLEM] O Serviço de Mensagens não instala.
> Ele só instala em um servidor de rack. Um computador de mesa recusa.

> [!PROBLEM] Um amigo não aparece na lista.
> A lista mostra quem está com o Messenger aberto agora, nesta mesma rede, e as pessoas com quem você já falou em particular. Peça para ele abrir o programa.

> [!SEE] jsc:server_racks, jsc:server_router, jsc:mainframes
