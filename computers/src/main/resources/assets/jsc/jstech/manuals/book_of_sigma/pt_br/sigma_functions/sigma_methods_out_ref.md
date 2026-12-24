---
section: sigma_functions
order: 416
---
# Métodos, out e ref

Um método é um pedaço de código com nome, que você chama por esse nome, quase sempre passando valores para ele trabalhar. O cabeçalho diz o que ele devolve, como se chama e quais são os parâmetros. O corpo tem as instruções que rodam. Se o método não devolve nada, o tipo do resultado é void.

Aqui os métodos aparecem como no Sigma#, dentro de uma classe. As funções do Sigma são escritas do mesmo jeito, só que direto no arquivo, sem classe, sem static na frente e sem out ([](jsc:sigma_c_programs)).

A {{table}} mostra as formas de um método.

Table: As formas de um método

| Forma | O que significa |
| --- | --- |
| `static int Twice(int x)` | Um método estático que recebe um parâmetro e devolve um int. |
| `void Show(string text)` | Um método que não devolve nada. |
| `bool Split(int total, out int half)` | Um método com um parâmetro out, que ele mesmo preenche. |

Um método estático é da própria classe. Você chama ele pelo nome da classe, como em Maths.Twice(4), ou só pelo nome dele, se já estiver dentro da classe. Um método sem static é de um objeto, e você chama ele nesse objeto, como em till.Show("hi").

```sgs Maths.sgs
class Maths
{
    static int Twice(int x) { return x * 2; }

    public static bool Split(int total, out int half)
    {
        if (total % 2 != 0)
        {
            half = 0;
            return false;
        }
        half = total / 2;
        return true;
    }
}
```

Um método sem nenhuma palavra de acesso é private, ou seja, só a classe dele pode chamar. É o caso desses dois, então coloque public antes do static para chamar eles de outra classe ([](jsc:sigma_classes)).

Os valores que você passa são os argumentos, e os nomes que recebem eles, no cabeçalho, são os parâmetros. Se o argumento for de um tipo de valor, o método recebe uma cópia e não consegue mexer na variável de quem chamou. Se for um objeto, ele recebe o próprio objeto, e aí o que mudar nele aparece do outro lado também. Com um array ou uma List é a mesma coisa.

Vários métodos podem ter o mesmo nome, desde que os parâmetros sejam diferentes: são as sobrecargas. O compilador escolhe a versão que combina com os argumentos, e recusa a chamada se nenhuma servir, ou se duas servirem igualmente bem. Todo parâmetro precisa do seu argumento, porque aqui não existe valor padrão.

Um parâmetro out serve para o método devolver um segundo valor. O cabeçalho leva out antes do parâmetro, e o método precisa preencher ele em todos os caminhos, antes de sair. Quem chama escreve out antes de uma variável que já exista, exatamente do mesmo tipo, ou declara uma ali mesmo, como em Split(10, out int half).

```sgs Caller.sgs
int half;
bool even = Maths.Split(10, out half);
printf("%d", half);
```

Essas linhas vão dentro de um método, e escrevem 5.

A palavra ref só existe para o strcat, que junta um texto ao que uma variável já guarda. Nos seus métodos, use out. Já no Sigma, uma função que devolve um segundo valor recebe o endereço de uma variável: é o que half(10, &h) faz com um parâmetro escrito int \*out ([](jsc:sigma_pointers)).

Um método também pode chamar a si mesmo. Cada chamada ocupa um lugar na pilha de chamadas, e uma corrente com mais de 1.024 chamadas para o programa, como explica a página das [paradas durante a execução](jsc:sigma_runtime_stops).

> [!DEFINE] Estático
> Em um método ou em um campo, quer dizer que ele é da classe, e não de um objeto.

> [!DEFINE] Parâmetro
> Um nome no cabeçalho de um método, que recebe o valor passado para ele.

> [!DEFINE] Argumento
> Um valor que você passa para um método quando chama ele.

> [!DEFINE] Sobrecarga
> Um de vários métodos com o mesmo nome, que se diferenciam pelos parâmetros.

## Se algo der errado

> [!PROBLEM] O compilador diz que nenhuma versão de 'Twice' aceita esses argumentos.
> Compare os valores da chamada com os parâmetros do cabeçalho: a quantidade e os tipos.

> [!PROBLEM] O compilador diz que 'Split' é private de 'Maths', então não pode ser alcançado daqui.
> Coloque public na frente do método, como em public static bool Split.

> [!PROBLEM] O compilador diz que a chamada a 'Twice' se encaixa em mais de uma versão dele.
> Passe os argumentos com o tipo exato, para só uma das sobrecargas servir.

> [!PROBLEM] O compilador diz que 'half' é preenchido pelo método, então o argumento é escrito com out.
> Escreva out antes da variável, na chamada.

> [!PROBLEM] O compilador diz que 'half' é preenchido por este método, então precisa receber um valor antes de toda saída.
> Dê um valor ao parâmetro out antes de cada return, como o Split faz.

> [!PROBLEM] O compilador diz que um argumento out é exatamente 'int', sem conversão no meio do caminho.
> Declare a variável com o mesmo tipo do parâmetro.

> [!PROBLEM] O compilador diz que 'ref' só se escreve no strcat.
> Use out no lugar: o método preenche o valor, e quem chamou lê depois.

> [!SEE] jsc:sigma_classes, jsc:sigma_delegates_events
