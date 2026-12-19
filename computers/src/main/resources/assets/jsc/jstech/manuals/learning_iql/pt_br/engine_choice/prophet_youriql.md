---
section: engine_choice
order: 398
icon: jsc:mainframe
---
# Prophet YourIQL: o motor leve

O Prophet YourIQL é o motor leve e popular. Ele fala IQL simples, rápido e leve na memória de um Mainframe, e ganha os seus recursos versão a versão, como o motor em que se inspira. Você o instala num Mainframe no lugar do Midsoft IQL Server quando quer o trabalho da rede planejado com o mínimo de memória.

A {{table}} mostra as versões do Prophet YourIQL por idade, e a casa que fez cada uma. O YourIQL começou numa casa própria; a Sun Mesosystems o comprou a partir da versão 5.1, e a Prophet a partir da versão 5.5. A janela Network Services diz quem fez a versão que você roda.

Table: Versões do Prophet YourIQL por idade

| Idade do Mainframe | Versão | Feita por | Visões e procedimentos |
| --- | --- | --- | --- |
| Legacy | 3.23 | YourIQL AB | nenhum |
| Transition | 5.1 | Sun Mesosystems | sim |
| Standard | 5.6 | Prophet | sim |
| Advanced | 9.0 | Prophet | sim |
| Exa | 11.0 | Prophet | sim |

## O que ele guarda

A partir da versão 5.0, o YourIQL guarda visões e procedimentos como o Midsoft IQL Server ([](jsc:iql_views)). A versão 3.23 não guarda nenhum: nela, CREATE VIEW e CREATE PROCEDURE respondem que o motor da rede não guarda visões nem procedimentos.

Ele guarda bancos de dados e as suas tabelas em todas as versões, e escreve os arquivos deles nos servidores com os seus próprios nomes: uma pasta para cada banco de dados, com um arquivo `.ibd` por servidor, e o log `ib_logfile0` ([](jsc:databases_master)).

## Como ele responde

As recusas dele trazem os seus próprios números, como `ERROR 1146: ...` para uma tabela que não existe. Uma QUERY limita as suas linhas com LIMIT, como `QUERY * FROM items LIMIT 10`.

O YourIQL não tem estados próprios. Para ter um nível mantido por você, rode o Prophet Database no lugar dele ([](jsc:prophet_database)).

## Se algo der errado

> [!PROBLEM] CREATE VIEW responde que o motor da rede não guarda visões nem procedimentos.
> O seu Mainframe roda o YourIQL 3.23. Use um Mainframe de uma idade mais nova, ou outro motor.

> [!PROBLEM] KEEP responde com uma mensagem de sintaxe.
> KEEP pertence ao Prophet Database. Instale-o no Mainframe e faça dele o motor em execução.

> [!SEE] jsc:prophet_database, jsc:engine_services
