---
section: engine_programs
order: 410
icon: jsc:mainframe
---
# Prophet IQL Developer

O Prophet IQL Developer é o estúdio do Prophet Database. Você o abre num computador de mesa de uma rede cujo Mainframe roda o Prophet Database, a partir da idade Standard.

A árvore Conexões à esquerda nomeia a rede, a versão do seu motor, e abaixo deles os seus catálogos plugáveis, as suas visões, estados e procedimentos PL/IQL, o seu Data Guard e os seus relatórios. Um clique numa entrada abre a página dela à direita. A barra de status azul embaixo diz do que trata a página.

## Catálogos plugáveis

A página dos catálogos lista cada catálogo com a sua equipe, como está aberto, e quantas visões, estados e procedimentos são dele ([](jsc:prophet_catalogues)). Clique numa linha para escolhê-la, depois pressione Abrir ou Fechar. Plugar... escreve na planilha a instrução que pluga um catálogo a partir do seu arquivo, para você nomear o arquivo e rodá-la; Desplugar... escreve as duas instruções que fecham o catálogo escolhido e o desplugam no seu arquivo.

## A planilha

Digite instruções na planilha, um ponto e vírgula depois de cada uma, e pressione Executar para rodá-las em ordem: a tabela e a resposta da última aparecem debaixo dela. Pressione Explain Plan para ver o plano da primeira instrução, uma consulta, com onde cada passo rodou: no drive em verde, na memória em azul, no servidor em âmbar ([](jsc:near_data)).

## Data Guard

A página do Data Guard desenha o Mainframe primário e o seu standby, e lista quão atrasado está o standby, a proteção, o último switchover, e quem assume se o primário cair ([](jsc:prophet_features)). Switchover... os troca assim que nenhuma Operation estiver em andamento, Failover... na hora, e Validar diz a você se o standby está pronto.

## As outras páginas

Visões, Estados e PL/IQL listam o que o motor guarda de cada um, e Relatórios lista os seus recursos com a versão em que cada um veio.

> [!PROBLEM] As páginas ficam vazias e a barra de status diz que está perguntando à rede.
> Verifique se o Mainframe está ligado e roda o Prophet Database.

> [!SEE] jsc:prophet_database, jsc:prophet_console
