---
section: sigma_objects
order: 419
---
# Interfaces e records

Esta página é do Sigma#. O Sigma não tem interfaces nem records: ele tem funções, e structs para guardar os dados delas ([](jsc:sigma_c_programs)).

## Interfaces

Uma interface é uma lista de métodos que uma classe tem que escrever. Pense nela como uma promessa: o código que trabalha com um IShape pode perguntar a área de qualquer forma, não importa de que classe ela seja. A interface só tem os cabeçalhos, sem corpo: o tipo do resultado, o nome e os parâmetros, com um ponto e vírgula no fim.

A classe diz que cumpre a interface com dois-pontos, e então escreve todos os métodos dela, como public. Ela pode cumprir várias, separadas por vírgula, depois da classe base, se tiver uma. Uma struct também pode cumprir interfaces, e uma interface pode ser feita em cima de outra, do mesmo jeito.

```sgs Shapes.sgs
namespace Shapes;

interface IShape
{
    int Area();
}

class Square : IShape
{
    public int Side;
    public int Area() { return Side * Side; }
}
```

Com isso, IShape shape = new Square(); guarda um quadrado em uma variável do tipo da interface, e shape.Area() roda o método do quadrado. E uma List<IShape> guarda formas de todos os tipos.

No Virtual Studio, no Virtual Studio Code e no Exposure, [[Ctrl]]+[[.]] já escreve os métodos que a interface pede, vazios, para você só preencher.

IScript é uma interface que já vem pronta, e faz um programa ficar rodando. Ela está explicada na [página de onde um programa começa](jsc:sigma_entry_points).

## Records

Um record é um tipo parecido com uma classe, feito de campos readonly, para valores que andam juntos e não mudam. Os campos vão entre parênteses, depois do nome. record Point(int X, int Y); declara um Point com dois campos, X e Y, e new Point(1, 2) cria um.

Todo campo é public e readonly, e o record já ganha um construtor que recebe os campos na ordem. Ele também ganha um ToString pronto, que mostra cada campo com o nome, como Point { X = 1, Y = 2 }. E dois records com os mesmos campos são iguais, porque a comparação é pelos valores.

Table: Records e interfaces, em resumo

| Espécie | O que guarda | É copiado quando você guarda? |
| --- | --- | --- |
| Interface | Só cabeçalhos de métodos, sem campos. | Não se aplica: ela não guarda valores. |
| Record | Campos readonly, preenchidos pelo construtor. | Não: ele é compartilhado, como toda classe. |

## Se algo der errado

> [!PROBLEM] O compilador diz que 'Square' diz que é um 'IShape' mas não tem 'Area'.
> Escreva todos os métodos que a interface lista, como public.

> [!PROBLEM] O compilador diz que 'IShape' não pode ser criado com new.
> Uma interface não tem código próprio. Crie um objeto de uma classe que cumpra ela.

> [!PROBLEM] O compilador diz que 'X' é readonly, então só pode ser escrito onde é declarado ou em um construtor.
> Os campos de um record não mudam. Crie um record novo com os valores que você quer.

> [!PROBLEM] O Sigma diz que 'interface' é Σ#, não Σ.
> Escreva funções, com os dados delas em uma struct, ou escreva o programa em Sigma#.

> [!SEE] jsc:sigma_inheritance, jsc:sigma_delegates_events
