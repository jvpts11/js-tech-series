---
section: errors_reading
order: 486
---
# Lendo uma linha de erro

Toda vez que você compila um programa em Sigma, o compilador lê todos os arquivos dele e mostra cada erro que achou. Se não achou nenhum, sai uma listagem, que é o que a máquina roda. Se achou, sai uma lista de erros, com uma linha para cada um, e essa linha diz onde o erro está, de que tipo ele é e o que tem de errado.

Table: As partes de uma linha de erro

| Parte | O que ela diz |
| --- | --- |
| O nome do arquivo | O arquivo-fonte em que o erro está, com o nome que você deu a ele. |
| (12,9) | A linha e a coluna, contadas a partir de 1, começando no alto, à esquerda do arquivo. |
| erro | A gravidade. Um erro impede a compilação; já um aviso, que aparece em um texto mais apagado, não impede nada. |
| `S2001` | O código do erro. Ele identifica o tipo de erro, e é o mesmo em qualquer idioma. |
| A mensagem | O que está errado, em palavras, com os nomes que o compilador encontrou ali. |

Por exemplo, um erro no arquivo Monitor.sgs pode aparecer assim: "Monitor.sgs(12,9): erro S2001: esperava ';', mas encontrou '}'". O compilador esperava um ponto e vírgula na linha 12, coluna 9, e deu de cara com uma chave fechando. Esse é o lugar onde ele percebeu o problema, então, se ali parece tudo certo, olhe o fim da linha de cima.

No fim da lista, o compilador diz quantos erros foram: "sgsc: 1 erro, nada foi escrito". Como nada foi gravado, se já existia uma listagem de antes, ela continua lá, só que é a antiga.

Quase tudo o que o compilador diz é erro. Só duas coisas dão aviso: uma linha #warning no código, e um sistema seu em que o kernel deixou alguma chamada de fora (`S4108`). No prompt, o sgsc e o scc mostram os avisos. Já o sigma build e os editores não mostram eles quando a compilação dá certo.

Um erro em uma listagem tem a mesma cara, só que depois do nome do arquivo vem um dois-pontos: "Monitor.asm: (4,1): erro A4003: 'nonsense' não é uma instrução". A leitura é igual. Os erros de listagem estão explicados em [erros de listagem](jsc:sigma_listing_errors).

## Resolvendo a lista

Comece sempre pelo primeiro erro. Um erro no começo do arquivo costuma causar os que vêm depois, então a lista pode mudar bastante quando você corrige um só. A ordem dela é por arquivo, depois por linha e depois por coluna.

1. Vá até o arquivo, a linha e a coluna do primeiro erro.
2. Leia a mensagem e, se ela não bastar, procure o código neste capítulo.
3. Corrija, salve o arquivo e compile de novo.

O compilador para em 100 erros por compilação, somando todos os arquivos, e não avisa que deixou algum de fora. Então, se a contagem do fim der exatamente 100 erros, corrija os que apareceram e compile de novo.

As primeiras letras do código dizem onde procurar por ele ({{table}}).

Table: Onde cada código está explicado

| Códigos | De onde eles vêm | Onde ler sobre eles |
| --- | --- | --- |
| `S1001 a S2015` | Da forma do texto | [](jsc:sigma_syntax_errors), e o S2012 em [](jsc:sigma_semantic_errors) |
| `S3001 a S3211` | Dos nomes, dos tipos e das regras da linguagem | [](jsc:sigma_semantic_errors) |
| `S4011 a S4111` | Da própria compilação | [](jsc:sigma_build_errors) |
| `A4001 a A4019` | De uma listagem, na hora em que a máquina lê ela | [](jsc:sigma_listing_errors) |
| Sem código | De um programa que parou enquanto rodava | [](jsc:sigma_runtime_stops) |

E você nem precisa ir ao prompt para ver os erros. Os editores rodam o mesmo compilador enquanto você digita, e mostram as mesmas mensagens ao lado do código. A lista de problemas [dos editores](jsc:sigma_editors) junta eles por arquivo, começando pelo que tem mais problemas, que é o que mais precisa de atenção.

> [!DEFINE] compilar
> Transformar o código-fonte de um programa em uma listagem que a máquina consegue rodar.

> [!DEFINE] listagem
> O arquivo de texto que o compilador grava a partir de um programa, com os passos que a máquina roda. O nome dele termina em asm.

## Se algo der errado

> [!PROBLEM] Você manda rodar um arquivo-fonte e o prompt responde com uma linha de erro e "(e mais 3)".
> O arquivo não compila, então não tem o que rodar, e o sigma run mostra só o primeiro erro. Compile o arquivo com o sgsc ou o scc para ver todos, e corrija a partir do primeiro.

> [!PROBLEM] O erro aponta para uma linha que parece certa.
> Muitas vezes o problema está logo antes: falta um ponto e vírgula, uma aspa ou um parêntese no fim da linha de cima.

> [!SEE] jsc:sigma_compile_errors
