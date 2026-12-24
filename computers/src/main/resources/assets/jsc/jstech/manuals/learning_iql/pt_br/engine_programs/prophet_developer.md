---
section: engine_programs
order: 410
icon: jsc:mainframe
---
# Prophet IQL Developer

O Prophet IQL Developer é o estúdio do Prophet Database. Nele você digita as instruções próprias do motor, que um prompt recusa, e cuida do que ele guarda: catálogos, views, estados, índices vetoriais e o Mainframe reserva. Se você só quer manter níveis de itens e acompanhar, o Prophet Reactive Console é mais prático ([](jsc:prophet_console)).

## Do que ele precisa

1. De um computador na rede, com um sistema com janelas, como o Frames XP ou mais novo ([](jsc:the_systems)). Ele precisa ser da era Legacy em diante, com 128 MB de memória para o programa.
2. Do Prophet Database rodando no Mainframe da rede ([](jsc:prophet_database)). Várias páginas precisam de uma versão mais nova dele ([](jsc:prophet_features)).
3. Do próprio programa. Ele é da Prophet e vem em DVD: procure nos baús das construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Instale como qualquer programa ([](jsc:programs)).

Deu certo quando a árvore Conexões, na esquerda, mostra o nome da sua rede e a versão do motor. Embaixo ficam os catálogos plugáveis, as views, os índices vetoriais, os estados, os procedimentos em PL/IQL, o Data Guard e os relatórios. Clique em qualquer um para abrir a página dele, na direita. A barra de status, embaixo, fala da página que está aberta.

## A planilha

A planilha é onde você digita. Abra pelo menu Arquivo.

1. Digite uma instrução, como QUERY item, qty FROM items ORDER BY qty DESC LIMIT 10. Se for mais de uma, termine cada uma com ponto e vírgula.
2. Aperte Executar. Elas rodam em ordem, e embaixo aparecem a tabela e a resposta da última.
3. Aperte Explain Plan para ver como a primeira instrução, uma consulta, foi respondida: uma linha para cada passo, com o lugar em que ele rodou ([](jsc:near_data)).

No plano, a cor diz onde o passo rodou: verde no drive, azul na memória, âmbar no servidor.

## Catálogos plugáveis

A página dos catálogos lista cada um com a equipe dele, como ele está aberto, e quantas views, estados e procedimentos são só dele ([](jsc:prophet_catalogues)). Eles existem a partir da versão 12c. Clique em uma linha para escolher um catálogo, e aperte Abrir ou Fechar.

Dois botões só escrevem instruções na planilha, para você ler e rodar. Plugar... escreve a que traz um catálogo de um arquivo: troque o nome do catálogo e o do arquivo. Desplugar... escreve as duas que fecham o catálogo escolhido e levam ele para um arquivo.

## Índices vetoriais

Um índice vetorial encontra itens parecidos ([](jsc:vector_search)). A página dele mostra a tabela e a coluna, o modelo e a máquina em que ele está carregado, quantos itens tem e o tamanho. Reconstruir faz o índice de novo, e Apagar tira ele. Se você ainda não tem nenhum, a página mostra a instrução que cria um.

## Data Guard

A página Data Guard desenha o Mainframe primário e o reserva, que ela chama de standby. Ela mostra quanto o reserva está atrasado, a proteção, a última troca, e quem assume se o primário cair ([](jsc:prophet_features)). Você precisa da versão 9i e de um segundo Mainframe em failover ([](jsc:failover)).

Table: Os botões da página Data Guard

| Botão | O que faz |
| --- | --- |
| Switchover... | Troca os dois de lugar, quando não há nenhuma Operação em andamento. |
| Failover... | Troca na hora. As Operações em andamento se perdem. |
| Validar | Diz se o reserva está pronto. |

Esses botões agem assim que você aperta, sem perguntar nada antes.

## As outras páginas

Views, Estados e PL/IQL listam o que o motor guarda de cada um. Já Relatórios lista os recursos do motor, com a versão em que cada um chegou, e se a sua já tem.

## Se algo der errado

> [!PROBLEM] As páginas ficam vazias, ou a barra de status não sai de "Perguntando à rede...".
> Confira se o Mainframe está ligado e rodando o Prophet Database ([](jsc:engine_services)). Com outro motor, este programa não tem o que mostrar.

> [!PROBLEM] Uma instrução recebe a resposta ORA-00439.
> A versão do seu motor é mais antiga que esse recurso. A resposta diz em qual versão ele chegou.

> [!PROBLEM] A caixa do standby diz "nenhum posto em failover".
> A rede só tem um Mainframe, ou o segundo não está em failover. Configure ele primeiro ([](jsc:failover)).

> [!PROBLEM] Switchover... responde com ORA-16467.
> Ainda há Operações em andamento. Espere elas terminarem e aperte de novo.

> [!PROBLEM] Plugar... ou Desplugar... não mudou nada.
> Eles só escrevem as instruções. Aperte Executar na planilha para rodar.

> [!SEE] jsc:prophet_database, jsc:prophet_console, jsc:prophet_catalogues, jsc:vector_search
