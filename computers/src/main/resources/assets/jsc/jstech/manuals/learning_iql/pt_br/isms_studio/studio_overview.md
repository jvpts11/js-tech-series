---
section: isms_studio
order: 401
---
# O IQL Server Management Studio

O IQL Server Management Studio (ISMS) é o programa em que você escreve IQL, roda e lê o que a rede responde. O prompt aceita uma instrução por vez e mostra poucas colunas. Já o estúdio guarda scripts inteiros, mostra todas as colunas em uma grade, e lista em uma árvore tudo o que a rede tem. Use quando você quiser consultar a rede com frequência.

> [!DEFINE] Script
> As instruções de uma aba de consulta. Elas são separadas por ponto e vírgula e rodam uma por vez.

## Do que ele precisa

1. De um computador na rede, com um sistema com janelas: Frames XP em diante, ou uma área de trabalho de Linux, BSD, UNIX ou da Quince ([](jsc:the_systems)). Ele precisa ser da era Legacy em diante, com 128 MB de memória para o estúdio.
2. Do Midsoft IQL Server rodando no Mainframe da rede, da versão 2000 em diante ([](jsc:midsoft_iql_server)). O Mainframe de uma rede Vintage roda a versão 4.2, que o estúdio não conhece, e um da Exa nem aceita esse motor.
3. Do próprio programa. Ele é da Midsoft e vem em DVD: procure nos baús das construções abandonadas da era Standard ([](jsc:abandoned_buildings)), ou compre de um Programador ([](jsc:computer_villagers)). Instale como qualquer programa ([](jsc:programs)).

Abra pelo ícone na área de trabalho. Digitar um comando no prompt não abre, e a resposta é "Abra o ISMS pelo ícone dele na área de trabalho." Ele está pronto quando a árvore da esquerda mostra o nome da rede, e a barra de ferramentas mostra master, que é o banco de dados em que você começa.

## A cara dele em cada era

A aparência do estúdio segue a era do seu computador. Ele faz as mesmas coisas em todas: só mudam a aparência e alguns nomes.

Table: A aparência em cada era

| Era | Aparência |
| --- | --- |
| Legacy | A de 2000. O nome na janela é "IQL Query Analyzer", e as linhas não são numeradas. |
| Transition | A de 2008. |
| Standard | A de 2012. |
| Advanced e as que vêm depois | A de 2022. |

## As partes da janela

```drawing jsc:desktop 97 O Studio no Frames 10: o Pesquisador de Objetos à esquerda, uma janela de consulta à direita.
{"system":"jsc:frames_10","windows":[{"program":"jsc:isms","x":10,"y":6,"w":360,"h":226}],"zoom":1.3}
```

A {{table}} mostra as partes da janela.

Table: As partes da janela

| Parte | O que tem nela |
| --- | --- |
| Barra de menus | Os menus Arquivo, Editar, Exibir, Consulta, Ferramentas, Janela e Ajuda. |
| Barra de ferramentas | Nova Consulta, Abrir e Salvar; o banco de dados em que as suas instruções rodam; e depois Executar, Cancelar, Analisar, Plano, e para onde vão os resultados: Grade, Texto ou Arquivo. |
| Pesquisador de Objetos | A árvore da rede ([](jsc:studio_explorer)). |
| Abas de consulta | Uma aba para cada consulta, com o script e os resultados dele ([](jsc:studio_queries)). |
| Barra de status | Como foi a última vez que você rodou, a rede, o motor e a versão dele, o computador, as linhas lidas e quanto tempo levou. |

Os Detalhes do Pesquisador de Objetos, o Monitor de Atividade ([](jsc:studio_activity)), o Gerenciador de Modelos e a Referência da IQL ([](jsc:studio_templates)) abrem ao lado das consultas. Já o Profiler abre em uma janela só dele ([](jsc:profiler)).

## As configurações, e quando ele abre

O estúdio guarda as configurações no arquivo isms.cfg, na raiz do disco do computador. Quando abre, ele já traz uma aba de consulta vazia, a não ser que você desmarque "Abrir uma nova consulta quando o estúdio começa" em Ferramentas > Opções.

## Se algo der errado

> [!PROBLEM] O estúdio diz "Nenhum Midsoft IQL Server compatível foi encontrado nesta rede."
> A rede precisa de um Mainframe rodando o Midsoft IQL Server, da versão 2000 em diante ([](jsc:midsoft_iql_server)).

> [!PROBLEM] O estúdio diz "<computador> roda <motor>. Use as ferramentas desse motor ou peça a quem cuida do Mainframe para trocar ele no Gerenciador de Rede."
> Use os programas do motor que está rodando, ou troque de motor no Gerenciador de Rede ([](jsc:engine_services)).

> [!PROBLEM] O estúdio diz "<computador> não tem o Midsoft IQL Server instalado."
> Instale o motor pelos Serviços de Rede do Gerenciador de Rede ([](jsc:network_manager)).

> [!PROBLEM] O estúdio diz "Não conectado", e nada roda.
> O Mainframe está desligado, ou alguém trocou o motor com o estúdio aberto. Ligue o Mainframe, ou inicie o Midsoft IQL Server de novo, e escolha Atualizar Pesquisador de Objetos no menu Exibir.

> [!SEE] jsc:what_iql_is, jsc:first_queries
