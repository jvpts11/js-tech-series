---
section: engine_choice
order: 398
icon: jsc:mainframe
---
# Prophet YourIQL: o motor leve

O Prophet YourIQL é o motor leve e popular. Ele fala o IQL simples, é rápido e pesa pouco na memória do Mainframe: 24 MB, o mesmo que o Midsoft IQL Server e metade do NextgreIQL. Os recursos foram chegando de versão em versão, como aconteceu com o motor que serviu de modelo para ele. Fique com ele se você quer um motor simples, que escreve as tabelas e os erros como os bancos de dados gratuitos da web.

A {{table}} mostra as versões do Prophet YourIQL por era, e quem fez cada uma. No começo, o YourIQL tinha uma empresa só dele. A Sun Mesosystems comprou ele na versão 5.1, e a Prophet, na 5.5. A aba Serviços do Gerenciador de Rede mostra quem fez a versão que você roda.

Table: As versões do Prophet YourIQL por era

| Era do Mainframe | Versão | Feito por | Views e procedimentos |
| --- | --- | --- | --- |
| Legacy | 3.23 | YourIQL AB | não |
| Transition | 5.1 | Sun Mesosystems | sim |
| Standard | 5.6 | Prophet | sim |
| Advanced | 9.0 | Prophet | sim |
| Exa | 11.0 | Prophet | sim |

Para começar a usar, coloque o disco dele numa unidade ligada ao Mainframe, digite install youriql no prompt de lá e troque o motor que você tinha ([](jsc:engine_services)). Deu certo quando a aba Serviços mostra o Prophet YourIQL como Rodando. Você digita em qualquer prompt, com iql na frente ([](jsc:where_to_type_iql)), ou manda as instruções de um programa em Sigma. A partir da versão 5.0 ele também tem um programa só dele, o YourIQL Workbench, em que você consulta com o mouse e desenha as suas tabelas ([](jsc:youriql_workbench)).

## O que ele guarda

A partir da versão 5.0, o YourIQL guarda views e procedimentos, como o Midsoft IQL Server ([](jsc:iql_views)). A 3.23 não guarda nenhum. Nela, CREATE VIEW e CREATE PROCEDURE respondem que o motor da rede não guarda views nem procedimentos.

Bancos de dados e tabelas, ele guarda em todas as versões, e dá aos arquivos nos servidores os nomes dele: uma pasta para cada banco, com um arquivo `.ibd` por servidor, e o log `ib_logfile0` ([](jsc:databases_master)).

## Como ele responde

Uma instrução que deu certo responde "Query OK" com as linhas que ela mudou, como em "Query OK, 3 linhas afetadas", e o USE responde "Banco de dados trocado". As recusas dele têm uma numeração própria, como "ERRO 1146: Nome de objeto inválido 'orders'.", que aparece quando você tenta mudar as linhas de uma tabela que não existe. Para limitar as linhas de uma QUERY, use LIMIT, como em `QUERY * FROM items LIMIT 10`.

O YourIQL não tem estados. Se você quer que a rede mantenha um nível sozinha, use o Prophet Database ([](jsc:prophet_database)).

## Se algo der errado

> [!PROBLEM] CREATE VIEW responde que o motor da rede não guarda views nem procedimentos.
> O seu Mainframe roda o YourIQL 3.23. Use um Mainframe de uma era mais nova, ou outro motor.

> [!PROBLEM] KEEP responde "sintaxe: verbo desconhecido: KEEP".
> O KEEP é do Prophet Database. Instale ele no Mainframe e coloque ele para rodar.

> [!PROBLEM] O IQL Server Management Studio abre e diz que a rede roda outro motor.
> O ISMS só funciona com o Midsoft IQL Server. Use o prompt, ou troque de motor.

> [!SEE] jsc:prophet_database, jsc:engine_services
