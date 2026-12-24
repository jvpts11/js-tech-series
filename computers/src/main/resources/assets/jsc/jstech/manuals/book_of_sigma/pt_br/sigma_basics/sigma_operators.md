---
section: sigma_basics
order: 414
---
# Os operadores e a ordem deles

Um operador é um símbolo que combina valores: + soma dois números, e == pergunta se dois valores são iguais. Já uma expressão é qualquer pedaço de código que dá um valor, como 2 + 3 ou o nome de uma variável. Com os operadores, você junta expressões para formar outras maiores.

Quando a linha tem vários operadores, é a precedência que decide qual conta sai primeiro. A multiplicação vem antes da soma, então 2 + 3 \* 4 dá 14, e não 20. Com parênteses você muda a ordem: (2 + 3) \* 4 dá 20.

A {{table}} mostra a precedência dos operadores.

Table: A precedência dos operadores

| Grupo | Operadores, do grupo que sai por último ao que sai primeiro |
| --- | --- |
| Atribuição | `= += -= *= /= %= &= \|= ^= <<= >>= (da direita para a esquerda)` |
| Condicional | `?:` |
| Ou | `\|\|` |
| E | `&&` |
| Ou, bit a bit | `\|` |
| Ou exclusivo, bit a bit | `^` |
| E, bit a bit | `&` |
| Igualdade | `== !=` |
| Comparação e testes de tipo | `< <= > >= is as` |
| Deslocamento | `<< >>` |
| Soma | `+ -` |
| Multiplicação | `* / %` |
| Unários, antes do valor | `! - + ~ ++ -- e os casts` |
| Membro, chamada, índice e depois do valor | `. () [] ++ --` |

Repare que os operadores bit a bit saem depois do ==. Por isso, para testar um bit, coloque parênteses: (flags & 4) != 0.

Os operadores de conta são + para somar, - para subtrair, \* para multiplicar, / para dividir e % para o resto da divisão. Se os dois lados da / forem números inteiros, o resultado também é inteiro, e a parte depois da vírgula é cortada: 7 / 2 dá 3, e 7 % 2 dá 1. Para ter 3,5, escreva 7 / 2.0. Dividir por zero, ou tirar o resto por zero, para o programa com uma mensagem.

No Sigma#, o + também junta textos. Se um dos lados for texto, o resultado é texto, então "y = " + y coloca o número depois das palavras. Ele vai da esquerda para a direita: 1 + 2 + "a" dá 3a, enquanto "a" + 1 + 2 dá a12. Já as comparações < <= > >= só funcionam com números. Para saber qual de dois textos vem primeiro, use string.Compare, como explica a [página de texto](jsc:sigma_strings_chars).

A {{table}} mostra o que o == compara:

Table: O que o == compara

| Tipo de valor | O que é comparado |
| --- | --- |
| Números | O valor deles. |
| bool | Se os dois são verdadeiros, ou os dois são falsos. |
| Texto | Os caracteres, um por um. No Sigma, em que um texto é um endereço, use strcmp. |
| Struct e record | Cada campo, um por um. |
| Objeto de uma classe | Se os dois nomes apontam para o mesmo objeto. O que ele guarda não entra na conta. |

E os operadores lógicos e bit a bit funcionam com estes valores:

Table: Operadores lógicos e bit a bit

| Operadores | Funcionam com |
| --- | --- |
| `&& \|\| !` | Só valores bool. No Sigma, também números e ponteiros. |
| `& \| ^` | Valores bool, ou números inteiros. |
| `<< >>` | Só números inteiros. |
| `~` | Só números inteiros. |
| `++ --` | Só números, antes ou depois do nome. |

O && e o || param assim que a resposta já está decidida. Em text != null && text.Length > 0, se text for null, a segunda metade nem é olhada, e por isso nada dá errado.

O operador condicional escolhe entre dois valores: count > 0 ? "some" : "none" dá "some" quando o teste é verdadeiro, e "none" quando não é.

O ++ soma um, e o -- tira um. Ele pode ficar sozinho na linha, como count++. No meio de uma expressão maior, a posição faz diferença: depois do nome, ele dá o valor antigo; antes do nome, dá o novo.

As formas compostas juntam uma conta com uma atribuição. total += 5; é o mesmo que total = total + 5;, e as outras seguem a mesma ideia.

Um deslocamento anda com os bits do número da esquerda, tantas casas quanto o número da direita disser, e o resultado é do tipo do lado esquerdo. Como no C#, só contam os bits de baixo do número de casas: cinco para um int e seis para um long. Por isso, 1 << 32 dá 1, e 1 << 33 dá 2.

```sg Operators.sg
int x = 3;
int y = x * 2 + 1;        // 7
bool ok = y > 5 && y != 9;
int shifted = 1 << 4;     // 16
printf("y = %d\n", y);
```

Essas linhas vão dentro de uma função, como a main. Os operadores de ponteiros, \*, & e ->, têm uma página própria ([](jsc:sigma_pointers)).

> [!DEFINE] Expressão
> Um pedaço de código que dá um valor, como 2 + 3 ou o nome de uma variável.

> [!DEFINE] Operador
> Um símbolo que combina valores, como + ou ==.

> [!DEFINE] Precedência
> A regra que decide qual operador é calculado primeiro quando a linha tem vários.

## Se algo der errado

> [!PROBLEM] O compilador diz que '<' não pode ser aplicado a 'string' e 'string'.
> Compare os textos com string.Compare, que devolve um número dizendo qual vem primeiro.

> [!PROBLEM] O compilador diz "uma condição é um bool, não 'int'".
> No Sigma#, um if, um while ou um for precisa de um teste que dê verdadeiro ou falso. Escreva if (count > 0) em vez de if (count). O Sigma aceita os dois.

> [!PROBLEM] O compilador diz que '&' não pode ser aplicado a 'int' e 'bool'.
> O == do lado foi calculado antes. Coloque o & entre parênteses, como em (flags & 4) == 4.

> [!PROBLEM] O compilador diz "só uma chamada, uma atribuição, um incremento, um decremento ou um novo objeto pode ser usado como um comando".
> A linha calcula um valor e não faz nada com ele. Guarde o valor em uma variável, ou passe ele para um método.

> [!PROBLEM] O compilador diz "o lado esquerdo de uma atribuição precisa ser uma variável, um campo, uma propriedade ou um elemento".
> Coloque um nome do lado esquerdo do sinal de igual, como em total = 5;

> [!SEE] jsc:sigma_control_flow, jsc:sigma_strings_chars
