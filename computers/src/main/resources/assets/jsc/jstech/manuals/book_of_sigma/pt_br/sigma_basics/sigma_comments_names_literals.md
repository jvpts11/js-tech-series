---
section: sigma_basics
order: 412
---
# Comentários, nomes e literais

Um programa é uma lista de instruções, e cada instrução é uma ação, como guardar um número em uma variável ou chamar um método. Quase todas terminam com ponto e vírgula. Só que, antes de escrever uma, você precisa conhecer as pecinhas de que ela é feita: comentários, nomes, palavras-chave e literais. Elas são iguais no Sigma e no Sigma#, menos onde esta página avisar.

Um comentário é um recado para quem lê o programa, e a máquina pula ele. O comentário de linha começa com duas barras e vai até o fim da linha. O comentário de bloco começa com uma barra e um asterisco, e termina no primeiro asterisco com barra que aparecer depois. Por isso, não dá para colocar um comentário de bloco dentro de outro.

Um nome é a palavra que você escolhe para uma variável, um método ou um tipo. Ele começa com uma letra ou um sublinhado, e depois pode ter letras, dígitos e sublinhados. Vale qualquer letra, então pode usar acento e até letra grega. Maiúscula e minúscula fazem diferença: total e Total são dois nomes. Já as palavras-chave da tabela são reservadas, e não podem ser usadas como nome.

Table: Palavras-chave, por grupo

| Grupo | Palavras-chave |
| --- | --- |
| Tipos | `int long float double bool char string object void var` |
| Declarações | `namespace using class interface enum struct record delegate event` |
| Modificadores e ações | `new dispose this base static virtual override abstract public private protected internal readonly` |
| Instruções | `if else while for foreach do switch case default break continue return lock in out` |
| Valores e testes | `true false null is as` |
| Da versão 3, reservadas desde as anteriores | `try catch finally throw goto const comefrom abstainfrom reinstate` |
| Palavras só onde a versão 3 espera por elas | `sealed params nameof operator unsafe stackalloc sizeof byte ignore remember` |

O Sigma recusa algumas dessas palavras, mesmo conhecendo todas. A tabela "O que o Sigma tem, e o que o Sigma# acrescenta" mostra os recursos de cada linguagem. Outras não significam nada no Sigma, então lá você pode usar como nome: out, in, lock, event, record, this, base, public, private e as outras palavras de acesso. Uma compilação presa à versão 2 recusa as palavras da versão 3, e as que estavam reservadas também não podem ser nome. Já as da última linha só são palavras especiais nos lugares em que a linguagem espera por elas. No resto do programa, continuam sendo nomes como outros quaisquer.

Um literal é um valor escrito direto no programa, como o número 42, o número 0.5, true, ou um texto entre aspas duplas. Todo literal tem um tipo, que está na tabela. Os números são escritos com dígitos decimais comuns, ou com dígitos hexadecimais depois de 0x. Um número com expoente, como 1e5, ou com sublinhado no meio, como 1_000, a linguagem não consegue ler.

A {{table}} mostra os literais.

Table: Literais

| Como escrever | Tipo | O que significa |
| --- | --- | --- |
| `42` | `int` | Um número inteiro, até 2.147.483.647. |
| `42L` | `long` | Um número inteiro com um L no fim, para números maiores. |
| `0x1F` | `int` | Um número inteiro em hexadecimal, neste caso 31. Com um L no fim, é um long. |
| `0.5` | `double` | Um número com ponto. Sem nenhuma letra no fim, ele é um double. |
| `3.14f` | `float` | Um número com um f no fim. |
| `2d` | `double` | Um número inteiro com um d no fim, para virar double. |
| `true, false` | `bool` | Verdadeiro e falso. |
| `'A'` | `char` | Exatamente um caractere, entre aspas simples. |
| `"text"` | `string` | Qualquer texto entre aspas duplas, em uma linha só. No Sigma, são os caracteres dele na memória, com um zero depois. |
| `null` | nenhum | Nada. Serve para qualquer tipo que guarde objetos. No Sigma também se escreve NULL, para um endereço que não aponta para nada. |

Dentro de um texto ou de um caractere, a barra invertida começa um escape: a letra que vem depois dela diz o que vai entrar no texto.

A {{table}} mostra os escapes.

Table: Escapes

| Letra depois da barra invertida | O que entra |
| --- | --- |
| `n` | Uma quebra de linha. |
| `t` | Uma tabulação. |
| `r` | Um retorno de carro. |
| `0` | O caractere zero. |
| `\` | Uma barra invertida. |
| `"` | Aspas duplas. |
| `'` | Aspas simples. |

Um texto tem que fechar na mesma linha em que começou. Ele também pode ter buracos preenchidos com valores: coloque um cifrão antes das aspas e cada valor entre chaves, como em $"{count} items". Essa forma é só do Sigma#.

A {{table}} mostra o que o Sigma tem, e o que o Sigma# acrescenta:

Table: O que o Sigma tem, e o que o Sigma# acrescenta

| Recurso | Sigma | Sigma# |
| --- | --- | --- |
| Tipos básicos e literais: int, long, float, double, bool e char | Sim | Sim |
| string, um tipo próprio para texto | Não, texto é um array de caracteres | Sim |
| Arrays | Sim | Sim |
| if, while, do, for, switch, break, continue e return | Sim | Sim |
| Conversões (casts), como (int) x | Sim | Sim |
| struct e enum | Sim | Sim |
| typedef, que dá outro nome a um tipo | Sim | Não |
| class, virtual, override e a classe base Script | Não | Sim |
| new, e os testes de tipo com is e as | Não | Sim |
| dispose, que libera um objeto | Só para um objeto que a biblioteca entregou | Sim |
| Classes e métodos abstratos | Não | Sim |
| interface e record | Não | Sim |
| delegate, event, propriedade e lambda | Não, mas um typedef dá nome ao formato de uma função | Sim |
| var, que descobre o tipo pelo valor | Não | Sim |
| foreach e lock | Não | Sim |
| List, Map e os tipos escritos com < e > | Não | Sim |
| Textos com buracos, escritos com cifrão | Não | Sim |
| namespace, e using System com a biblioteca System | Não, quem traz uma biblioteca é o use | Sim |
| Nomes antigos, como printf | Sim | Sim |
| Versão 3: const, goto, as palavras do INTERCAL, #if e ponteiros | Sim | Sim |
| Versão 3: exceções, tuplas, unsafe e as formas pequenas do C# | Não | Sim |

Quando o compilador não consegue ler um nome ou um literal, ele dá um destes erros:

Table: Erros em nomes e literais

| Erro | Mensagem | O que fazer |
| --- | --- | --- |
| `S1001` | a string nunca foi fechada antes do fim da linha | Feche o texto com aspas duplas, na mesma linha. |
| `S1002` | o comentário nunca foi fechado antes do fim do arquivo | Coloque o asterisco e a barra que terminam o comentário de bloco. |
| `S1003` | '@' não inicia nada que a linguagem conheça | Tire o caractere, ou coloque ele dentro de um texto. |
| `S1004` | '1e5' não é um número que a linguagem consiga ler | Escreva o número com dígitos comuns. Um inteiro grande demais para um int precisa de um L no fim. |
| `S1005` | um literal de caractere contém exatamente um caractere | Deixe um caractere só entre as aspas simples. |
| `S1006` | '\\x' não é um escape que a linguagem conheça | Use um dos escapes da tabela lá de cima. |

> [!DEFINE] Instrução
> Uma ação de um programa, como uma atribuição ou uma chamada. Quase todas terminam com ponto e vírgula.

> [!DEFINE] Literal
> Um valor escrito direto no programa, como 42 ou um texto entre aspas.

> [!DEFINE] Palavra-chave
> Uma palavra que a linguagem reserva para ela, como if ou int. Não pode ser usada como nome.

> [!DEFINE] Tipo
> A espécie de um valor: número inteiro, número com casas decimais, verdadeiro ou falso, caractere, texto ou objeto. É o tipo que diz o que uma variável pode guardar.

> [!DEFINE] Variável
> Um lugar com nome que guarda um valor. O programa pode ler e trocar esse valor.

> [!DEFINE] Método
> Um pedaço de código com nome, que o programa roda toda vez que você chama por esse nome.

## Se algo der errado

> [!PROBLEM] O compilador diz que a string nunca foi fechada antes do fim da linha.
> Coloque as aspas duplas que fecham o texto na mesma linha das que abrem.

> [!PROBLEM] O compilador diz que '1e5' não é um número que a linguagem consiga ler.
> Escreva o número com dígitos comuns, como 100000 no lugar de 1e5.

> [!PROBLEM] O compilador diz que esperava um nome ou uma expressão, mas encontrou 'in', 'event' ou outra palavra da primeira tabela.
> Você usou uma palavra-chave como nome. Escolha outro nome para a variável ou o método.

> [!SEE] jsc:sigma_types_variables, jsc:sigma_examples, jsc:sigma_syntax_errors
