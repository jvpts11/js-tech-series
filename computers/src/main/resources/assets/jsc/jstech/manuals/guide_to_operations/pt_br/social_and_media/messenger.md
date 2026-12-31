---
section: social_and_media
order: 89
icon: jsc:personal_computer
---
# Messenger

O Messenger é o bate-papo da rede: você conversa com um amigo de cada vez, ou em salas com quanta gente quiser. Nele você tem uma conta, com nome e foto, e é a mesma conta em qualquer computador da rede e no seu telefone. Para funcionar ele precisa de dois programas, os dois da Midsoft e da era Standard. O Midsoft Messenger é o programa em que você conversa. O Serviço de Mensagens guarda as contas e tudo o que foi dito, e roda em um servidor de rack.

> [!DEFINE] Midsoft Messenger
> O programa do Messenger na área de trabalho, onde você vê os amigos e fala com eles.

> [!DEFINE] Serviço de Mensagens
> O serviço de um servidor de rack que guarda as contas, as salas e as conversas da rede.

## Como preparar

1. Instale o Serviço de Mensagens em um servidor de um rack da rede, e deixe o servidor ligado ([](jsc:server_racks)). Um Computador Pessoal ou um Mainframe não aceitam ele.
2. Instale o Midsoft Messenger em cada computador que vai conversar. Ele roda em qualquer área de trabalho, até no Frames 95. O ChromoOS já vem com ele.
3. Abra o programa e escolha Criar uma conta.

O serviço vem em um pen drive, e o programa em um DVD. Procure nas construções abandonadas da era Standard, principalmente em um escritório da Midsoft ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Se o Mirror da sua rede já tem eles, instale `msgsvc` no servidor e `messenger` nos computadores ([](jsc:programs)). Cada um ocupa 48 megabytes (MB) de disco.

## A sua conta

Para criar a conta, o programa pergunta quatro coisas, uma página de cada vez:

- **O seu nome**, que os outros veem, e embaixo dele o seu endereço. O nome dá para mudar depois. O endereço fica: `dev`, na rede do domínio iron-works.com, é `dev@iron-works.com`.
- **A sua foto**: a sua skin, um item, ou qualquer imagem que esteja no computador.
- **A sua senha**. Se deixar em branco, só você abre a conta, em qualquer computador.
- **Amigos** para convidar, pelo endereço.

Depois disso é só entrar com o endereço e a senha, e escolher como você quer aparecer: Disponível, Ocupado, Ausente ou Fora. Lembrar de mim neste computador deixa o seu endereço preenchido na próxima vez. Entrar sozinho leva você direto para os amigos. Os dois valem só para você: se outro jogador sentar no mesmo computador, o programa pergunta quem ele é.

Clique na sua foto para trocar o nome, a foto ou a senha. Clique no seu estado para mudar ele, para escrever umas palavras que aparecem do lado do seu nome, ou para sair.

Se esqueceu a senha, escolha Esqueci a minha senha. Quem cuida do servidor fica sabendo, e coloca uma nova para você.

## Amigos

Adicionar um amigo acha as pessoas desta rede pelo nome ou pelo endereço. Se quiser, escreva umas palavras para ir junto. A pessoa recebe o pedido e responde Ser amigos, Agora não ou Bloquear. O pedido mostra os amigos que vocês têm em comum.

Quem está ali tem uma marca do lado da foto: verde para disponível, vermelha para ocupado, amarela para ausente. Quem não está fica em um grupo à parte, com a última vez em que foi visto. Dá para escrever para eles do mesmo jeito. O que você escreve espera no servidor, e está lá quando a pessoa entrar.

Clique em um amigo com o botão direito para tirar da lista ou bloquear. Bloquear é silencioso: a outra pessoa não fica sabendo, e só vê que você não está.

## Conversar

A cara do Messenger muda com o sistema, como era nos mensageiros da época de cada um. No Frames 95, no XP, no 7 e nos Quince, cada conversa tem a janela dela. Nas áreas de trabalho Linux, elas são abas de uma janela só. Do Frames 10 em diante, a lista de conversas fica do lado da que está aberta.

Escreva e aperte [[Enter]] para enviar. Cabem no máximo 200 caracteres em cada linha, e `:)` vira um sorriso. Enquanto alguém escreve para você, a janela avisa. Chamar a atenção faz a conversa da outra pessoa tremer. E, quando dizem alguma coisa onde você não está olhando, aparece um aviso no canto.

[[Ctrl]]+[[F]] vai para a busca de pessoas. Nos sistemas em que uma janela só tem todas as conversas, [[Ctrl]]+[[Tab]] passa para a próxima, e com o [[Shift]], para a anterior. Naqueles em que cada conversa tem a sua janela, as setas andam pela lista de amigos e [[Enter]] abre a conversa.

## Arquivos e imagens

Enviar um arquivo manda qualquer arquivo do computador. Ele vai até o servidor na velocidade da rede, então um arquivo grande por um cabo lento demora, e dá para desistir enquanto ninguém pegou. A outra pessoa escolhe Pegar, e o arquivo vai para a pasta Downloads do computador em que ela está, ou Não. Até lá ele ocupa o disco do servidor. Se o disco está cheio, o arquivo não vai.

Imagem manda uma figura, do Paint ou de um telefone, e ela aparece na própria conversa. Clique nela para salvar. As imagens, e os arquivos enviados para uma sala, ficam no servidor enquanto a conversa existir.

## Salas

Em Criar uma sala você dá um nome a ela, diz para que serve e escolhe quem pode encontrar:

Table: Quem encontra uma sala

| Opção | Quem entra |
| --- | --- |
| Privada | Só quem for convidado. |
| Aberta | Qualquer um desta rede. |
| Aberta a todos | Também as pessoas das redes federadas com esta. |

Quem cria a sala é o dono dela, e tem uma coroa do lado do nome. O dono deixa os outros convidarem ou só falarem, tira pessoas e apaga a sala, tudo em Configurar a sala. Se o dono sair, a sala passa para quem está nela há mais tempo. Achar uma pessoa ou sala procura entre as salas em que você pode entrar.

Todo serviço começa com uma sala aberta, Todos, e cada conta nova já entra nela.

## Amigos de outras redes

Quando duas redes são federadas ([](jsc:wan_gateways)) e as duas têm o Serviço de Mensagens, as pessoas delas podem ser amigas. Adicione pelo endereço inteiro, como `rosa@old-iron.com`. Na sua lista elas aparecem embaixo do nome da rede delas. Cada lado guarda a conversa no próprio servidor. Se a ligação entre as redes cair, elas aparecem como fora até ela voltar.

## O Messenger em um portátil

Um smartphone ou um tablet da era Standard em diante também pode instalar o Messenger ([](jsc:portables)). Entre com a mesma conta, ou crie uma ali. Ele tem quatro páginas: Conversas, Pessoas, Salas e Você. As imagens aparecem na conversa, e os arquivos você pega em um computador. Enquanto você não está lendo, o que dizem para você chega como um alerta do portátil.

## Cuidar do serviço

Na área de trabalho do próprio servidor, abra o programa Serviço de Mensagens. Ele tem quatro páginas:

- **Contas**: quem tem uma, como está, e onde esteve pela última vez. Nova senha coloca uma para quem perdeu a sua. Desconectar tira a pessoa de todas as máquinas. Apagar acaba com a conta.
- **Salas**: todas as salas, de quem são e quanto pesam. Apagar acaba com uma.
- **O que ele guarda**: todas as conversas, pelo tamanho e pela última fala. As que são entre duas pessoas têm um cadeado. Você pode apagar, mas não ler.
- **Regras**: se o serviço pede conta ou não, e se pessoas de outras redes podem ser amigas aqui.

Com Pedir uma conta desligado, ninguém precisa entrar. Quem abre o Messenger já está nele com o próprio nome, e a lista mostra todo mundo da rede.

No prompt do servidor, o msgsvc faz a mesma coisa:

Table: O que o msgsvc faz

| Comando | O que faz |
| --- | --- |
| `msgsvc accounts` | Lista quem tem conta e quem está ali. |
| `msgsvc rooms` | Lista as salas e de quem elas são. |
| `msgsvc passwd kai torches` | Dá à conta kai a senha torches. |
| `msgsvc list` | Numera as conversas, com o tamanho de cada uma. |
| `msgsvc delete 2` | Apaga a segunda. Com `--all`, apaga todas. |
| `msgsvc status` | Diz o que o serviço guarda e quanto pesa. |

Uma conversa apagada some na hora de todos os Messengers, e ninguém é avisado.

## Limites e custo

O serviço guarda as últimas 300 linhas de cada conversa, e joga fora as mais antigas quando passa disso. Tudo fica no servidor. Se tirarem o servidor de lá, vai junto.

O serviço ocupa 8 MB de memória sem ninguém conectado, e mais 2 MB para cada Messenger aberto. No disco, cada linha pesa o próprio texto e mais um pouquinho, e cada arquivo pesa o tamanho dele enquanto espera.

## Vindo de um mundo antigo

Um Serviço de Mensagens de antes das contas continua com tudo o que tinha. Cada jogador encontra uma conta com o próprio nome na primeira vez que abre o Messenger, sem senha. As conversas estão todas lá, e quem já falava em particular é amigo.

## Se algo der errado

> [!PROBLEM] A janela diz Nenhum Serviço de Mensagens nesta rede.
> Instale o Serviço de Mensagens em um servidor de um rack desta rede, e deixe ele rodando. Se já está instalado, veja se o servidor está ligado.

> [!PROBLEM] O Serviço de Mensagens não instala.
> Ele só instala em um servidor de rack. Um computador de mesa recusa.

> [!PROBLEM] Não consigo adicionar um amigo de outra rede.
> As duas redes precisam ser federadas, as duas precisam do Serviço de Mensagens, e as duas precisam deixar ligado Amigos de outras redes nas Regras dele. Escreva o endereço inteiro, com o domínio.

> [!PROBLEM] Um arquivo não vai.
> O disco do servidor está cheio, ou o arquivo não está mais lá. A linha no pé da conversa diz qual dos dois.

> [!SEE] jsc:server_racks, jsc:server_router, jsc:wan_gateways
