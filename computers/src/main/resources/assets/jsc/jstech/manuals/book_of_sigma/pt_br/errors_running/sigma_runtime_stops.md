---
section: errors_running
order: 492
---
# Quando um programa para no meio

Um programa pode compilar sem nenhum erro e mesmo assim parar no meio, porque encontrou algo que não tem como resolver sozinho: uma divisão por zero, uma posição que a list não tem, um arquivo que já foi fechado. Este livro chama isso de parada, e existem 15 tipos. O programa acaba na hora, com código de saída 1.

> [!DEFINE] parada
> Um erro que aparece com o programa já rodando, e que faz ele parar na hora e escrever uma mensagem no console.

Em uma parada, todas as threads do programa param junto, e ele solta os locks que tinha. A mensagem vai para o console do programa, então você vê ela no terminal em que ele estava rodando.

E em que linha do seu código foi? A mensagem sozinha não diz. Já um programa em Sigma# que usa exceções diz: embaixo da mensagem vêm as chamadas em que ele estava, cada uma com o arquivo e a linha, como "em Plant.Program.Main (Plant.sgs:12)". Nos outros programas, use o depurador ([](jsc:sigma_debugging)), ou mostre algo no console antes de cada passo, até achar o último que funcionou. Um programa que usa exceções também consegue capturar quase todas as paradas e seguir em frente ([](jsc:sigma_exceptions)); só as paradas 4, 12 e 13 não dão para capturar.

A {{table}} numera as 15 paradas, para você achar cada uma. O jogo só mostra a mensagem, sem o número. Neste capítulo, a memória de um programa é contada em megabytes (MB).

Table: As 15 paradas

| Parada | O que causa | O que fazer |
| --- | --- | --- |
| 1 | Uma divisão por zero, ou o resto de uma, com números inteiros ou com casas decimais. | Antes de dividir, confira se o divisor não é zero. |
| 2 | Tem um null onde precisava de um objeto, uma list, um map, um array, uma thread ou um processo. | Confira se a variável recebeu um valor antes de usar ela. Uma chamada que procura algo pelo nome devolve null quando não acha, então teste o que ela devolveu. |
| 3 | Um objeto foi descartado, ou uma conexão foi fechada, e depois o programa usou de novo. | Não use mais uma coisa depois de soltar ela. |
| 4 | O programa ocupa mais memória do que recebeu. | Use dispose no que não precisa mais, guarde menos coisa de uma vez, ou dê mais memória para ele ao iniciar, até 64 MB. |
| 5 | Uma conversão recebeu um texto ou um valor que não serve. | Confira o texto antes, ou use uma forma Try, como Convert.TryInt, que responde false em vez de parar o programa. |
| 6 | Um número, uma posição ou um tamanho passou do limite. | Fique dentro do limite que a mensagem diz. As posições são contadas a partir de 0, então a última de uma list de 4 é a 3. |
| 7 | A máquina não tem quem responda a essa chamada: um membro que não existe, um dispositivo ou uma peça que falta. | Leia o nome na mensagem, porque é ele que está faltando. |
| 8 | O programa chama a rede, mas o computador não está em nenhuma. | Coloque o computador em uma rede, ou confira o Network.Online antes de chamar. |
| 9 | A thread solta um lock que não era dela. | Pegue o lock antes de soltar. A instrução lock faz as duas coisas por você. |
| 10 | A máquina não conseguiu iniciar o programa que outro programa pediu: nada roda esse tipo de arquivo, falta memória livre, ou o arquivo não pôde ser lido ou iniciado. | A mensagem diz por quê. Indique uma listagem, um programa compilado ou um arquivo-fonte, ou libere memória na máquina. |
| 11 | Alguém recusou a chamada: uma fila vazia, um arquivo aberto para outra coisa, um valor que o componente não aceita, um computador desligado. | A mensagem diz qual é a regra. Siga ela, e confira o arquivo ou o computador. |
| 12 | Um método chama a si mesmo sem parar, e as chamadas vão fundo demais. | Dê um fim para a recursão, ou use um loop. A mensagem diz qual é o método. |
| 13 | O próprio runtime falhou ao rodar um passo do programa. | A culpa não é do seu programa. Reporte a linha que ficou no log do servidor. |
| 14 | Um programa em Sigma# lançou uma exceção, e nada capturou ela. | Capture a exceção no ponto em que o programa consegue seguir. As linhas embaixo da mensagem dizem de onde ela veio. |
| 15 | Um ponteiro leu ou escreveu fora de qualquer bloco de memória crua: depois do fim, em um bloco já liberado, ou por um null. | Confira o índice e o tamanho que você pediu, e só use um bloco enquanto ele não foi liberado. |

Nas mensagens abaixo, as palavras entre < e > ficam no lugar dos nomes e dos números que o jogo coloca ({{table}}). Essas são da linguagem e do runtime, então podem aparecer em qualquer programa.

Table: As mensagens das paradas

| Parada | A mensagem que você vê |
| --- | --- |
| 1 | dividido por zero |
| 1 | tirou o resto de uma divisão por zero |
| 2 | não há nada aqui para acessar |
| 2 | não há list aqui |
| 2 | não há map aqui |
| 2 | não há array aqui |
| 2 | não há objeto para escrever <membro> |
| 2 | não há manipulador para chamar |
| 2 | não há manipulador para chamar em <item> |
| 2 | não há thread aqui |
| 2 | não há corpo para executar na thread |
| 2 | não há processo aqui |
| 2 | não há <widget> aqui para <ação> |
| 2 | isto não é um widget para colocar em uma janela |
| 2 | este <widget> não tem <membro> |
| 2 | não há StringBuilder aqui |
| 2 | não há texto aqui para ler como JSON |
| 2 | não há JsonValue aqui |
| 2 | não há nada aqui para lançar |
| 3 | isto foi descartado e não pode ser usado |
| 3 | a conexão está fechada |
| 3 | este servidor não serve mais a porta <porta> |
| 4 | sem memória: <bytes> de <bytes> bytes estão em uso e mais <bytes> foram pedidos; a linha <linha> contém <bytes> bytes |
| 4 | um bloco de <bytes> bytes é mais do que um bloco pode guardar |
| 5 | '<texto>' não é um número |
| 5 | '<texto>' não é verdadeiro ou falso |
| 5 | isto não é um <tipo> |
| 5 | não há nada aqui para fazer um <tipo> |
| 5 | isto não é JSON: deixa de ser JSON no caractere <posição> |
| 5 | um <espécie> de JSON não é <espécie> |
| 5 | este valor está a mais de <quantidade> níveis de profundidade, como fica um que contém a si mesmo, e não pode ser escrito como JSON |
| 5 | '<padrão>' não é um padrão: <motivo> |
| 5 | '<texto>' não é Base64 |
| 6 | não há posição <posição> em um array de <tamanho> |
| 6 | não há posição <posição> em uma list de <tamanho> |
| 6 | não há posição <posição> para inserir em uma list de <tamanho> |
| 6 | não há posição <posição> para começar em uma string de <tamanho> |
| 6 | não há <quantidade> caracteres a partir da posição <posição> em uma string de <tamanho> |
| 6 | um array não pode ter <quantidade> posições |
| 6 | não existe a base <base>; um número se escreve numa base de 2 a 36 |
| 6 | uma contagem de bytes não pode ser negativa: <quantidade> |
| 6 | o padrão '<padrão>' leu o texto mais de <quantidade> vezes e foi parado |
| 6 | o padrão '<padrão>' foi fundo demais no texto e foi parado |
| 6 | '<nome>' não é o nome de um canal: uma linha de 1 a <quantidade> caracteres |
| 6 | <porta> não é uma porta: de 1 a 65535 |
| 6 | <método> não é um método HTTP: GET, POST, PUT, PATCH, DELETE, HEAD ou OPTIONS |
| 6 | o caminho de uma rota começa com /: <caminho> |
| 6 | um programa pode ter <quantidade> janelas abertas ao mesmo tempo |
| 6 | uma janela contém no máximo <quantidade> widgets |
| 6 | uma janela contém no máximo <quantidade> widgets, contando os que estão dentro de linhas e colunas |
| 6 | uma linha ou uma coluna contém no máximo <quantidade> widgets |
| 6 | uma lista contém no máximo <quantidade> linhas |
| 6 | uma tabela tem no máximo <quantidade> colunas |
| 6 | não há linha <linha>, coluna <coluna> nesta tabela |
| 6 | não há nó <nó> nesta árvore |
| 6 | um menu contém no máximo <quantidade> entradas |
| 6 | uma vista de abas contém no máximo <quantidade> páginas |
| 6 | uma barra de status mostra no máximo <quantidade> seções |
| 6 | um canvas contém no máximo <quantidade> traços |
| 7 | o runtime não responde por <nome> |
| 7 | não há <nome> para chamar |
| 7 | <nome> não tem corpo para executar |
| 7 | <nome> não tem <membro> |
| 7 | não há <membro> para ler aqui |
| 7 | um programa não pode escrever em <membro> |
| 7 | <operador> não se aplica a um número real |
| 7 | <nome> não tem <membro> para executar |
| 7 | não há <nome> para executar na thread |
| 7 | este computador não tem uma área de trabalho para abrir uma janela |
| 8 | este computador não está em uma rede |
| 9 | esta thread está liberando um lock que não possui |
| 10 | <arquivo>: nada instalado executa um programa deste tipo (compile um arquivo-fonte primeiro) |
| 10 | <arquivo>: <tamanho> MB não cabem em <tamanho> MB de memória livre |
| 10 | <computador> não pode executar programas |
| 11 | a fila está vazia |
| 11 | a pilha está vazia |
| 11 | um programa tem no máximo <quantidade> threads ao mesmo tempo |
| 11 | um programa vigia no máximo <quantidade> coisas ao mesmo tempo |
| 11 | esta única chamada faria mais trabalho do que uma chamada pode |
| 11 | '<arquivo>' está fechado |
| 11 | '<arquivo>' foi aberto com "<modo>", que não lê |
| 11 | '<arquivo>' foi aberto com "<modo>", que não escreve |
| 11 | '<texto>' não é um buraco de printf que esta máquina escreva |
| 11 | a porta <porta> já está aberta nesta máquina para outro programa |
| 11 | um widget não pode conter a si mesmo ou um widget dentro do qual está |
| 11 | uma linha ou uma coluna não pode conter a si mesma ou uma linha ou coluna dentro da qual está |
| 11 | esta janela já tem um diálogo aberto sobre ela |
| 11 | um diálogo abre sobre uma janela que está aberta |
| 11 | um <widget> não é colocado em uma janela: ele abre sobre uma |
| 11 | não existe <widget> numa tela de letras: esta máquina desenha suas janelas em texto |
| 11 | um componente <espécie> não aceita esse valor |
| 11 | este servidor mantém desligados os componentes que alcançam fora do jogo, <espécie> entre eles |
| 11 | um componente guarda valores, não manipuladores |
| 11 | um componente guarda valores, e um <tipo> não é um |
| 11 | um valor que contém a si mesmo não pode ser entregue a um componente |
| 11 | o valor de um componente se aninha no máximo <quantidade> níveis |
| 11 | o valor de um componente tem no máximo <quantidade> partes |
| 11 | o valor de um componente pesa no máximo <quantidade> bytes |
| 11 | um valor viaja escrito em no máximo <quantidade> letras |
| 12 | as chamadas foram a <quantidade> níveis de profundidade chamando <nome>: um método pode estar chamando a si mesmo sem parar |
| 13 | o runtime não conseguiu executar isso (<exceção>) |
| 14 | uma exceção do tipo <tipo> foi lançada, e nada a capturou |
| 15 | tentativa de ler ou escrever memória protegida |

Três delas dizem mais do que cabe em uma linha da tabela. A mensagem da parada 4 continua, e mostra até 3 linhas, que são as que mais ocupam memória. Essas linhas são da listagem, e não do seu código, então abra o arquivo .asm para ver o que cada uma cria. A parada 14 escreve a mensagem da própria exceção, seja ela qual for, e só usa as palavras da tabela quando a exceção não tem mensagem. Embaixo vem uma linha para cada chamada por onde ela passou, até 16 chamadas.

E, em um programa que não usa exceções, a parada 15 aparece com as palavras do sistema em que ele roda: "Falha de segmentação (imagem do núcleo gravada)" no Linux, nos BSDs, no UNIX e no Quince OS X, "Este programa executou uma operação ilegal e será fechado." no Frames 95, e "Desculpe, ocorreu um erro de sistema." nos sistemas Quince clássicos.

Já a máquina e os dispositivos dela têm mensagens próprias, que só aparecem nas chamadas da biblioteca que chegam até eles ({{table}}).

Table: As mensagens da máquina, dos dispositivos e da rede

| Parada | A mensagem que você vê | O que fazer |
| --- | --- | --- |
| 2 | nenhuma Interface de Redstone chamada '<nome>' está ligada a esta máquina | A interface foi desligada da máquina ou mudou de nome. Olhe a janela dela. |
| 2 | nenhuma Interface Rotacional chamada '<nome>' está ligada a esta máquina | Ligue ela de novo, ou use o nome novo. |
| 2 | nenhum Scanner Rotacional chamado '<nome>' está ligado a esta máquina | Ligue ele de novo, ou use o nome novo. |
| 2 | nenhum Monitor de Estação desta máquina observa um trem chamado '<nome>' | Confira o nome do trem, e se o monitor está ligado à máquina. |
| 2 | nenhum Uplink Logístico chamado '<nome>' está na rede desta máquina | Confira o nome e o cabo dele. |
| 2 | nenhuma Network Bridge liga a rede desta máquina a <sistema> | Ligue a bridge às duas redes. |
| 2 | esta máquina não acompanha mais esse craft | Esse craft já terminou faz tempo. Peça outro. |
| 2 | <computador>: computador inexistente nesta rede | Confira o nome, e se o computador está na rede. |
| 2 | a rota é null | Passe uma list de pontos para o piloto automático. |
| 6 | <hora> não é uma hora do dia | Escreva uma hora de 0 a 23. |
| 6 | <força> não é uma força de redstone, que vai de 0 a 15 | Escreva uma força de 0 a 15. |
| 6 | <velocidade> não é uma velocidade a que um eixo gire, que vai de -256 a 256 RPM | Escreva uma velocidade dentro desse limite. |
| 6 | <velocidade> não é uma velocidade que um piloto automático aceita: de 0.01 a 100000 metros por segundo | Escreva uma velocidade dentro desse limite. |
| 6 | <nota> não é uma nota | Escreva notas como C4 ou F#3, um tom em hertz, ou R para uma pausa. |
| 6 | '<nome>' não indica nenhum item, fluido ou químico | Escreva o id de um item, como iron_ingot. |
| 6 | '<nome>' não é um nome de configuração: letras, dígitos, pontos, hifens e sublinhados, até <quantidade> | Dê à configuração um nome só com esses caracteres. |
| 6 | uma configuração guarda uma linha de até <quantidade> caracteres | Divida o valor em várias configurações, ou guarde ele em um arquivo. |
| 6 | '<nível>' não é um nível do log de eventos: info, warn ou error | Use uma dessas três palavras. |
| 6 | uma entrada do log de eventos é uma linha de até <quantidade> caracteres | Escreva uma linha menor. |
| 6 | <status> não é um status HTTP: de 100 a 599 | Responda com um status como 200 ou 404. |
| 6 | '<arquivo>' não guarda carteira nenhuma | Indique o arquivo de uma carteira. |
| 6 | '<endereço>' não é um endereço de Teracoin | Copie o endereço de novo, inteiro. |
| 7 | este computador não tem um Gateway | Ligue um Gateway de Rede ao computador. |
| 7 | este computador não tem um Gateway chamado <nome> | Use um dos nomes que o Gateway.Names devolve. |
| 7 | <gateway> não tem um lado ComputerCraft (o ComputerCraft está instalado?) | Coloque um computador do ComputerCraft, ou o cabo dele, na outra face do Gateway. |
| 7 | esta máquina não consegue alcançar <tipo> | Essa chamada só funciona em um computador de verdade. |
| 8 | este computador não está em uma rede com um Mainframe | Os comandos precisam de um Mainframe na rede, e ele tem que estar ligado. |
| 11 | <mod> não está instalado neste mundo | Confira o Present antes, como em Create.Present. |
| 11 | <computador> está desligado | Ligue ele, ou confira o Online dele antes. |
| 11 | <computador> não aceita programas de outros computadores | O dono desligou isso nele, com config remote off. |
| 11 | <chamada> só responde em uma máquina que roda um sistema escrito por um jogador | Use essa chamada só em um sistema seu. |

Um barramento, uma interface de crafting, um arquivo ou um comando em [IQL](jsc:iql_getting_started) também podem recusar uma chamada com as próprias palavras, e isso conta como a parada 11. IQL é a linguagem de consulta da rede. As mensagens são as mesmas que você lê na janela do barramento ou no prompt, por isso não estão na tabela.

A parada 13 é a única que não é culpa do seu programa. Foi o runtime que falhou, e ele deixa uma linha no log do servidor dizendo em que linha do programa foi.

A {{table}} junta os limites de que essas mensagens falam. Os outros estão em [](jsc:sigma_limits).

```table
{"caption": "Limites", "heads": ["Limite", "Quantidade"], "rows": [[{"words": "Chamadas uma dentro da outra em uma thread"}, {"words": "1.024 quadros"}], [{"words": "Posições da pilha em um programa"}, {"words": "1.048.576 posições, divididas entre as threads dele"}], [{"words": "Memória de um programa, por padrão"}, {"amount": 1, "unit": "MB"}], [{"words": "Memória de um programa, no máximo"}, {"amount": 64, "unit": "MB"}], [{"words": "Threads de um programa"}, {"words": "64 threads, contando a principal"}], [{"words": "Coisas que um programa vigia"}, {"words": "64 itens e arquivos"}], [{"words": "Aninhamento de um valor dado a um componente"}, {"words": "16 níveis"}], [{"words": "Partes de um valor dado a um componente"}, {"words": "4.096 partes"}], [{"words": "Tamanho de um valor dado a um componente"}, {"words": "32.768 bytes"}], [{"words": "Janelas abertas ao mesmo tempo em um programa"}, {"words": "8 janelas"}], [{"words": "Widgets em uma janela"}, {"words": "256 widgets"}]]}
```

As posições da pilha são os quadros vezes as posições que cada quadro usa. E a memória que você pede fica sempre entre 1 MB e 64 MB.

> [!DEFINE] quadro
> Uma chamada de método que ainda não terminou. A thread guarda um quadro para cada chamada que ainda não voltou.

## Se algo der errado

> [!PROBLEM] Aparece "dividido por zero".
> Antes de dividir, confira se o divisor não é zero.

> [!PROBLEM] Aparece que não há nada aqui para acessar.
> O que vem antes do ponto está null. Veja de onde sai esse valor, e teste se ele não é null antes de usar.

> [!PROBLEM] Aparece "não há posição 4 em uma list de 4".
> As posições são contadas a partir de 0, então a última é a posição 3. Em um for, continue enquanto i for menor que o tamanho, com <, e não com <=.

> [!PROBLEM] Aparece que está sem memória.
> Faça o programa guardar menos coisa, use dispose no que ele não precisa mais, ou dê mais memória para ele ao iniciar, até 64 MB.

> [!PROBLEM] Aparece que as chamadas foram fundo, e que um método pode estar chamando a si mesmo sem parar.
> Dê um fim para esse método, ou use um loop no lugar.

> [!PROBLEM] Aparece que um texto não é um número, ou não é verdadeiro ou falso.
> O texto que você converteu não serve. Confira o que foi digitado, ou use o Convert.TryInt ou o Convert.TryBool.

> [!PROBLEM] Aparece que um número, uma posição ou um tamanho passou do limite, como em "uma janela contém no máximo 256 widgets".
> Fique dentro do limite que a mensagem diz.

> [!PROBLEM] Aparece que não existe esse membro, ou que o runtime não responde por um nome.
> O nome não existe para esse tipo de valor. Use um membro que ele tenha.

> [!PROBLEM] Aparece que este computador não está em uma rede.
> Coloque o computador em uma rede primeiro.

> [!PROBLEM] Aparece que esta thread está liberando um lock que não possui.
> Pegue o lock antes de soltar ele.

> [!PROBLEM] Aparece que nada instalado executa um programa deste tipo.
> O Program.Start recebeu um arquivo que não é um programa. Indique uma listagem, um programa compilado, ou um arquivo-fonte que termine em .sg ou .sgs.

> [!PROBLEM] Aparece que o runtime não conseguiu executar isso.
> A culpa não é do seu programa. Reporte a linha que ficou no log do servidor.

> [!SEE] jsc:sigma_listing_errors, jsc:sigma_compile_errors, jsc:sigma_running
