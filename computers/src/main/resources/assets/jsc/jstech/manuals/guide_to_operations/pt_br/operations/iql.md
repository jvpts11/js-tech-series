---
section: operations
order: 138
icon: jsc:mainframe
---
# IQL, a linguagem da rede

Para pegar um pack de ferro, clicar no programa Rede resolve. Mas e se você quiser saber de quais itens a rede tem mais de 100? Ou craftar 64 tochas por um script, sem clicar em nada? É para isso que serve o IQL: com ele você pede qualquer coisa à rede por escrito, num prompt de comando, num programa ou num script.

Ele se parece com a linguagem dos bancos de dados. Algumas linhas já dão uma ideia:

```table
{"caption": "Algumas linhas de IQL", "rows": [[{"words": "Pegar itens"}, {"literal": "SELECT 64 iron_ingot"}], [{"words": "Craftar"}, {"literal": "CRAFT 64 torch"}], [{"words": "Perguntar"}, {"literal": "QUERY items WHERE qty > 100"}], [{"words": "Ordenar e cortar"}, {"literal": "QUERY items ORDER BY name LIMIT 2"}], [{"words": "Olhar os discos"}, {"literal": "QUERY disks"}]]}
```

Toda instrução começa com um verbo. Uma ação precisa de uma quantidade e de um item, e pode levar mais alguns detalhes. Uma pergunta começa com QUERY ou SHOW. A quantidade é um número, ou ALL para tudo o que a rede tem daquele item. Porcentagens, como 50%, não funcionam.

A {{table}} mostra o formato de uma ação.

```table
{"caption": "O formato de uma ação", "rows": [[{"words": "Começo"}, {"literal": "VERB [quantity] item"}], [{"words": "Depois, em qualquer ordem"}, {"literal": "[FROM place] [TO place] [WHERE condition] [IF condition] [ORDER BY field] [LIMIT n] [PRIORITY level]"}]]}
```

## Rodando uma instrução

1. Abra o Prompt de Comando em um computador que esteja na rede.
2. Digite iql, um espaço e a instrução, como iql SELECT 64 Cobblestone.
3. Aperte [[Enter]].

Deu certo quando a resposta diz que o SELECT foi enfileirado para o armazenamento local. Esse é o armazenamento do próprio computador: o programa Rede mostra o que tem nele e entrega para você ([](jsc:network_interactor)). Depois, tente uma pergunta, como iql QUERY items WHERE qty > 100. Uma pergunta não muda nada, então é um jeito seguro de aprender.

As palavras operation, op e sql fazem o mesmo que iql. Fora de uma rede, o comando não roda, e avisa que o computador não está em nenhuma.

O IQL Server Management Studio é a versão completa disso: nele você consulta a rede, acompanha o trabalho dela, cuida do índice e das travas, e roda os jobs, tudo no mesmo lugar. Ele precisa do Midsoft IQL Server, da versão 2000 em diante ([](jsc:studio_overview)). Todos os lugares em que dá para digitar IQL estão no livro Aprendendo IQL ([](jsc:where_to_type_iql)).

Um script é uma sequência de instruções separadas por ponto e vírgula. Dois traços começam um comentário, que vai até o fim da linha. Um script também pode ter parâmetros, escritos como <name, type, default>, e aí o Studio pergunta o valor de cada um quando você roda.

> [!WARNING] O DROP destrói itens de vez. E um DELETE com ALL manda embora tudo o que a rede tem de um item. O Studio pergunta antes de rodar qualquer um dos dois, a não ser que você tenha desligado essa pergunta.

Se o motor da rede permitir, você pode salvar uma consulta como uma view ou um procedimento. Já um job roda instruções de tempos em tempos, ou quando uma condição acontece, e para isso o Mainframe precisa do Motor de Automação ([](jsc:automation_engine)).

O livro Aprendendo IQL explica cada verbo, cada detalhe e cada erro, um por página ([](jsc:what_iql_is)).

## Se algo der errado

> [!PROBLEM] A rede recusa uma linha, com uma mensagem como verbo desconhecido.
> Confira a palavra que a mensagem cita. O Studio aponta o ponto em que o IQL parou de entender ([](jsc:iql_errors)).

> [!PROBLEM] A resposta diz que DELETE exporta para fora da rede e precisa de um destino TO.
> Coloque TO e o nome de um barramento ([](jsc:buses)).

> [!PROBLEM] A resposta diz que MOVE é interno e precisa de FROM e TO.
> Diga de qual servidor tirar e em qual servidor colocar ([](jsc:storage_servers)).

> [!PROBLEM] A resposta diz "nada para selecionar".
> A rede não tem nenhum desse item. Confira o nome, ou guarde alguns primeiro ([](jsc:storage_servers)).

> [!PROBLEM] A resposta diz que o engine da rede não guarda views nem procedimentos.
> Use um motor que guarde, como o Midsoft IQL Server ([](jsc:engines)).

> [!PROBLEM] Um job é recusado, e a resposta diz que os jobs ficam com o Motor de Automação.
> Instale o Motor de Automação no Mainframe ([](jsc:automation_engine)).

> [!PROBLEM] A resposta diz "Network Operations Service indisponível".
> Nenhum motor está rodando no Mainframe. Inicie um, ou instale um ([](jsc:engines)).

> [!PROBLEM] A resposta diz que o IF não se cumpriu, então a ação não foi executada.
> Confira a condição. O IF olha quanto daquele item a rede tem.

> [!SEE] jsc:what_iql_is, jsc:iql_errors
