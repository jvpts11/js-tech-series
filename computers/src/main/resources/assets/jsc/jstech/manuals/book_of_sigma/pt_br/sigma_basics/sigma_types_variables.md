---
section: sigma_basics
order: 413
---
# Tipos e variáveis

Uma variável é um lugar com nome que guarda um valor. O tipo dela diz o que pode entrar ali, e o compilador recusa o resto. Para declarar uma variável, escreva o tipo, depois o nome e, se quiser, o primeiro valor.

No Sigma#, cada declaração cria uma variável só. Você escreve int total = 0; para uma, e uma linha como int a, b; é recusada. Já o Sigma aceita várias na mesma linha, como o C.

O melhor é já dar o primeiro valor na declaração. Uma variável local sem ele ainda não guarda nada: em uma conta ou em um teste ela vale 0 ou false, mas, se você mostrar ela na tela, aparece null.

A {{table}} mostra os tipos que a linguagem já traz.

Table: Os tipos da linguagem

| Tipo | O que guarda | Exemplo |
| --- | --- | --- |
| `int` | Um número inteiro, em 32 bits: de -2.147.483.648 a 2.147.483.647. | `int count = 42;` |
| `long` | Um número inteiro, em 64 bits, para valores maiores. | `long big = 42L;` |
| `byte` | Um número inteiro de 0 a 255, da versão 3 em diante. | `byte b = 200;` |
| `float` | Um número com casas decimais, menos preciso que o double. | `float f = 1.5f;` |
| `double` | Um número com casas decimais, com mais precisão. | `double half = 0.5;` |
| `bool` | true ou false. | `bool ok = true;` |
| `char` | Um caractere. Para a máquina, ele é o número desse caractere. | `char letter = 'A';` |
| `string` | Um texto, que é um tipo de referência. Só no Sigma#: no Sigma se escreve char text[32] = "hi";. | `string text = "hi";` |
| `object` | Um valor de qualquer tipo. | `object anything = 5;` |

Quando um inteiro passa do maior valor que o tipo dele aguenta, ele dá a volta e vai para o menor, sem avisar. Se uma contagem puder chegar tão longe, use um long.

Os tipos se dividem em dois grupos, e é o grupo que decide o que acontece quando você copia um valor. Um tipo de valor, como int, bool ou char, é copiado toda vez que você guarda ou passa ele adiante. Já um tipo de referência, como um texto ou um objeto de uma classe, é compartilhado: dois nomes podem apontar para o mesmo objeto, e aí o que você muda por um aparece no outro.

Texto é um tipo de referência, então ele também pode ser null, que é o valor vazio.

Um número entra em um tipo maior sem você pedir nada: um int entra em um long, em um float ou em um double. Para o contrário, você precisa de uma conversão, o cast: escreva o tipo novo entre parênteses antes do valor, como em (int) 2.5. É o seu jeito de dizer ao compilador que aceita a perda, porque a parte depois do ponto é cortada: (int) 2.9 dá 2. Sem o cast, a linha é recusada.

```sg Converting.sg
int total = 0;
long big = total;          // widening: fine
int back = (int) big;      // narrowing needs the cast
double avg = total / 2.0;  // int divided by double gives a double
```

A palavra null é o valor vazio de um tipo de referência. Ela serve para qualquer tipo que guarde objetos, como um texto ou um objeto de uma classe, mas não serve para um int.

O Sigma# tem a palavra var, que descobre o tipo pelo valor: em var x = 5;, o x é um int. O Sigma não aceita var, então lá você escreve o tipo.

Uma variável declarada dentro de um método, ou de uma função no Sigma, é uma variável local: ela existe da linha dela até o fim do bloco em que está. Uma declarada fora, em uma classe ou direto no arquivo no Sigma, dura enquanto o objeto dela ou o programa durar, e começa valendo 0, false ou null.

> [!DEFINE] Classe
> Um molde com nome para criar objetos: ele lista os campos e os métodos que cada objeto vai ter.

> [!DEFINE] Objeto
> Um valor criado a partir de uma classe com new. Ele tem os próprios campos e roda os próprios métodos.

> [!DEFINE] Tipo de referência
> Um tipo em que os valores são objetos compartilhados, então dois nomes podem apontar para o mesmo objeto.

> [!DEFINE] Tipo de valor
> Um tipo em que os valores são copiados toda vez que você guarda ou passa eles adiante.

> [!DEFINE] Null
> O valor vazio de um tipo de referência, que não aponta para nenhum objeto.

## Se algo der errado

> [!PROBLEM] O compilador diz que não é possível converter 'double' para 'int'.
> Use um cast, se não tiver problema perder a parte depois do ponto, ou declare a variável como double. Esse erro está explicado na página dos [erros de semântica](jsc:sigma_semantic_errors).

> [!PROBLEM] O compilador diz que 'total' não nomeia nada aqui.
> Confira se o nome está escrito certo, e se a variável foi declarada antes da linha que usa ela, no mesmo bloco ou em um bloco em volta.

> [!PROBLEM] O compilador recusa var.
> O Sigma não tem var: escreva o tipo, como em int x = 5;

> [!PROBLEM] O Sigma diz que 'string' é Σ#, não Σ.
> Guarde o texto em um array de caracteres, como char name[32] = "iron"; ([](jsc:sigma_c_text_memory)).

> [!SEE] jsc:sigma_operators, jsc:sigma_classes
