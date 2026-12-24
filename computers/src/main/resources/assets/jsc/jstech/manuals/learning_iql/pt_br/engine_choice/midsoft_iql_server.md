---
section: engine_choice
order: 395
icon: jsc:mainframe
---
# Midsoft IQL Server

O Midsoft IQL Server é o motor que já vem em todo Mainframe novo, instalado e rodando. Ele fala IQL, a linguagem da rede, sem nada de especial para aprender, e é para ele que quase todo este livro foi escrito. Ele também guarda o que você salvar: uma consulta com nome, que é uma view, ou várias instruções juntas, que são um procedimento e rodam com EXEC e o nome dele ([](jsc:iql_views), [](jsc:iql_procedures)).

A {{table}} mostra o Midsoft IQL Server.

```table
{"caption": "O Midsoft IQL Server", "rows": [[{"words": "Dialeto"}, {"words": "IQL"}], [{"words": "O que ele traz a mais"}, {"words": "procedimentos e views"}], [{"words": "Memória"}, {"amount": 24, "unit": "MB"}], [{"words": "Eras"}, {"words": "Vintage a Exa"}]]}
```

A versão depende da era do Mainframe em que ele está instalado, e aparece na aba Serviços ([](jsc:engine_services)).

A {{table}} mostra a versão de cada era.

Table: A versão de cada era de Mainframe

| Era do Mainframe | Versão do Midsoft IQL Server |
| --- | --- |
| Vintage | 4.2 |
| Legacy | 2000 |
| Transition | 2008 |
| Standard | 2012 |
| Advanced | 2022 |
| Exa | 2025 |

As versões se comparam pelo número, então a 4.2 é mais antiga que a 2000. E o seu Mainframe só roda a versão feita para a era dele.

## Onde você digita

Em qualquer prompt da rede, digite iql e a instrução ([](jsc:where_to_type_iql)). Num Mainframe da era Legacy em diante, também dá para usar o IQL Server Management Studio (ISMS), que é o jeito mais confortável de escrever e salvar scripts ([](jsc:studio_overview)). O ISMS precisa da versão 2000 ou mais nova. Um Mainframe Vintage não tem estúdio, então lá é tudo pelo prompt.

Para encurtar uma lista, o Midsoft aceita TOP além de LIMIT, como em QUERY TOP 10 * FROM items.

## O que ele deixa para os outros

O Midsoft não tem EXPLAIN, KEEP nem WATCH. O EXPLAIN é do NextgreIQL e do Prophet Database, e o KEEP e o WATCH são do Prophet Database. O Midsoft recusa essas palavras com uma mensagem de sintaxe.

Ele também não cuida dos jobs. Quem faz isso é o Motor de Automação, um programa à parte no Mainframe, que roda os jobs com qualquer motor ([](jsc:automation_engine)).

## Se algo der errado

> [!PROBLEM] Você digita CREATE JOB, e a rede diz que os jobs ficam com o Motor de Automação.
> Instale primeiro o Motor de Automação no Mainframe.

> [!PROBLEM] Você digita EXPLAIN, KEEP ou WATCH, e a resposta é "sintaxe: verbo desconhecido".
> Essas palavras são do NextgreIQL ou do Prophet Database. Use o motor que tem cada uma.

> [!SEE] jsc:iql_procedures, jsc:engine_services
