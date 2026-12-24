---
section: errors_compile
order: 488
---
# Erros de sintaxe

Um erro de sintaxe é um erro na forma do texto: falta um pedaço, sobra um pedaço, ou ele está no lugar errado, e por isso o compilador não consegue entender a linha como uma instrução, uma declaração ou um valor. Os erros desta página dá para ver na própria linha que a mensagem indica, ou no fim da linha de cima.

Antes de tudo, o compilador corta o texto em tokens. Um token é um pedaço do código: uma palavra, um número, uma string ou um símbolo. Nas mensagens, o token que ele encontrou vem entre aspas, do jeito que você escreveu, como '}'. Já um token que ele esperava e que pode ser escrito de muitos jeitos aparece pelo tipo, como um nome ou uma string, e o fim do arquivo também.

> [!DEFINE] token
> Um pedaço do código que o compilador lê como uma coisa só: uma palavra, um número, uma string ou um símbolo.

A {{table}} mostra os códigos que aparecem enquanto o texto é lido. As palavras entre < e > ficam no lugar do que o compilador encontrou no seu arquivo:

Table: Códigos da leitura do texto

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S1001` | a string nunca foi fechada antes do fim da linha | Faltou a aspa que fecha a string. Feche ela na mesma linha em que abriu. |
| `S1002` | o comentário nunca foi fechado antes do fim do arquivo | Um comentário que começa com /\* ficou sem o \*/ no fim. Coloque o \*/ onde o comentário termina. |
| `S1003` | '<caractere>' não inicia nada que a linguagem conheça | Esse caractere não existe na linguagem. Apague ou troque por outro. |
| `S1004` | '<texto>' não é um número que a linguagem consiga ler | O número tem letras grudadas nele, termina em um ponto sem nada depois, ou é grande demais para o tipo dele. Um número inteiro acima de 2.147.483.647 precisa de um L no fim, e o maior long é 9.223.372.036.854.775.807. |
| `S1005` | um literal de caractere contém exatamente um caractere | Entre as aspas simples não tem nenhum caractere, ou tem mais de um. Deixe só um ali dentro, e use aspas duplas para escrever um texto. |
| `S1006` | '\\<caractere>' não é um escape que a linguagem conheça | Depois da barra invertida veio um caractere que não forma um escape. Os que existem são \\n, \\t, \\r, \\0, \\\\, \\" e \\'. Para escrever a própria barra, como em um caminho, escreva ela duas vezes. |
| `S1007` | <texto> | Uma linha #error para a compilação e mostra esse texto, e uma linha #warning só avisa. Leia o que está escrito: quem fez o arquivo deixou esse recado para você. |
| `S1008` | '#<palavra>' não é uma diretiva que a linguagem lê | A linha começa com # e uma palavra que não é diretiva, ou é um #define ou #undef sem um símbolo simples depois. As que existem são #if, #elif, #else, #endif, #define, #undef, #error e #warning. |
| `S1009` | '<texto>' não é uma condição que #<palavra> consegue ler | A condição só pode ter símbolos, true, false, !, &&, \|\|, ==, != e parênteses. Escreva ela só com isso. |
| `S1010` | \#<palavra> não tem um #if aberto antes dele | Tem um #elif, #else ou #endif sem nenhum #if antes. Coloque o #if, ou apague a linha. |
| `S1011` | este #if nunca é fechado com um #endif | Coloque o #endif onde termina a parte que o #if escolhe. |
| `S1012` | este #if já teve o seu #else, então #<palavra> vem tarde demais | Um #elif ou um segundo #else veio depois do #else. Coloque ele antes do #else. |

As linhas que começam com # estão explicadas em [](jsc:sigma_directives).

Com o texto lido sem problemas, o compilador passa para a gramática, e aí podem aparecer estes códigos:

Table: Códigos da gramática

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `S2001` | esperava <token>, mas encontrou <token> | Ali precisava vir uma coisa e veio outra. Coloque o que falta no lugar indicado, ou no fim da linha de cima. |
| `S2002` | esperava um tipo, mas encontrou <token> | Ali precisa vir o nome de um tipo. |
| `S2003` | esperava uma expressão, mas encontrou <token> | Ali precisa vir um valor, por exemplo depois de um =, ou entre as chaves de uma string interpolada. |
| `S2004` | esperava um campo, um método, uma propriedade ou um evento, mas encontrou <token> | Uma linha solta dentro de um tipo não é nenhuma dessas quatro coisas. Escreva uma delas, ou apague a linha. Uma chave a mais lá em cima também causa isso. |
| `S2005` | esperava uma classe, uma struct, um record, uma interface, um enum ou um delegate, mas encontrou <token> | Onde devia começar um tipo, a linha começa com outra coisa. Comece o tipo com uma dessas palavras, e coloque as linhas soltas dentro de um método. |
| `S2006` | só uma chamada, uma atribuição, um incremento, um decremento ou um novo objeto pode ser usado como um comando | A linha tem um valor que não faz nada, como a + 1. Guarde ele em uma variável, mostre no console, ou apague. |
| `S2007` | '<palavra>' foi dado duas vezes | O mesmo modificador aparece duas vezes, como em public public. Deixe só um. |
| `S2008` | o lado esquerdo de uma atribuição precisa ser uma variável, um campo, uma propriedade ou um elemento | À esquerda do = tem algo que não guarda valor, como em 5 = a. Coloque ali uma variável, um campo, uma propriedade ou um elemento. |
| `S2009` | um using precisa vir antes do namespace e dos tipos | Uma linha using ficou baixa demais no arquivo. Suba ela para antes do namespace. |
| `S2010` | um arquivo declara um namespace em sua própria linha, antes dos seus tipos; coloque mais deles em blocos | O arquivo tem mais de uma linha de namespace. Deixe uma só, ou escreva cada um como um bloco, com as próprias chaves. |
| `S2011` | todo tipo está em um namespace: coloque 'namespace Name;' no topo do arquivo | Tem um tipo fora de qualquer namespace. Escreva uma linha de namespace no começo do arquivo. |
| `S2013` | isto está aninhado mais de 128 níveis de profundidade, o que é mais do que o compilador lê; o restante do arquivo não foi lido | Tem blocos, ou parênteses, demais uns dentro dos outros. Divida a parte mais funda em partes menores. |
| `S2014` | '<palavra>' fica guardada para uma versão futura da linguagem; por enquanto, <alternativa> | A palavra é try, catch, finally, throw, goto, const, comefrom, abstainfrom ou reinstate, que só chegaram na versão 3. Se a compilação está presa à versão 1 ou 2, use a versão 3, ou escreva o que a mensagem sugere. Se já está na 3, você usou a palavra como nome: escolha outro. |
| `S2015` | um rótulo marca uma instrução, e <token> não é uma | O rótulo está no fim de um bloco, ou antes de algo que não é uma instrução. Coloque ele na frente de uma; um ; sozinho já resolve. |

## Se algo der errado

> [!PROBLEM] Aparece "esperava ';', mas encontrou '}'".
> A linha antes da chave não termina com ponto e vírgula. Coloque o ponto e vírgula no fim dela.

> [!PROBLEM] Aparece que ele esperava alguma coisa, "mas encontrou o fim do arquivo".
> Alguma chave foi aberta e nunca foi fechada. Conte as chaves do último método e da classe dele, e feche a que está faltando.

> [!PROBLEM] Aparece "só uma chamada, uma atribuição, um incremento, um decremento ou um novo objeto pode ser usado como um comando".
> A linha tem um valor que não faz nada. Guarde ele em uma variável, mostre no console, ou apague.

> [!PROBLEM] Aparece que todo tipo está em um namespace.
> Escreva uma linha de namespace no começo do arquivo, com o nome que você quiser.

> [!PROBLEM] Aparece que isto está aninhado mais de 128 níveis de profundidade.
> Divida a parte mais funda em partes menores. Até lá, o resto do arquivo nem é lido.

> [!SEE] jsc:sigma_compile_errors
