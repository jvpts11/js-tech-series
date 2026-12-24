---
section: sigma_organising
order: 422
---
# Onde um programa começa: Main e programas residentes

Todo programa tem exatamente um lugar para começar, e é esse lugar que a máquina roda primeiro. Existem dois tipos. O programa de console roda um método chamado Main uma vez e acaba. Já o programa residente continua no ar depois de começar, e roda um pouco de código a cada tick do jogo, até alguém parar ele.

Qual dos dois você quer? O de console serve para um serviço que você pede na hora: ele conta alguma coisa, mostra o resultado e some. O residente serve para ficar de olho em algo: vigiar a rede e reagir, ou manter uma janela aberta.

> [!DEFINE] Ponto de entrada
> O lugar em que um programa começa a rodar.

> [!DEFINE] Programa de console
> Um programa que roda o método Main uma vez, e acaba quando o Main retorna.

> [!DEFINE] Programa residente
> Um programa que começa e continua no ar, rodando os métodos dele a cada tick do jogo até alguém parar.

A {{table}} mostra os dois tipos de programa.

Table: Os dois tipos de programa

| Tipo | Começa em | Acaba quando |
| --- | --- | --- |
| Programa de console | `static void Main()` no Sigma#, `int main(void)` no Sigma | O Main retorna. |
| Programa residente | Uma classe que implementa IScript no Sigma#, as funções on_init e on_tick no Sigma | Ele chama Program.Exit, ou exit no Sigma, ou você para ele. |

Um programa sem ponto de partida é recusado na hora de compilar, e um com mais de um também.

## Um programa de console

No Sigma#, o Main precisa ser static, e pode ficar em qualquer classe sua. Ele tem quatro formas.

Table: As formas do Main

| Forma | Versão | O que significa |
| --- | --- | --- |
| `static void Main()` | 1 | Roda uma vez, não recebe nada e não devolve nada. |
| `static int Main()` | 2 | Devolve um código de saída, que é um número inteiro, quando acaba. |
| `static void Main(string[] args)` | 2 | Recebe os argumentos com que o programa foi iniciado. |
| `static int Main(string[] args)` | 2 | Recebe os argumentos e devolve um código de saída. |

Se o projeto estiver preso a uma versão antiga, ele recusa uma forma que só chegou depois ([](jsc:sigma_projects)).

No Sigma, o programa de console é uma função chamada main. Ela devolve um int, que é o código de saída do programa, e 0 quer dizer que deu tudo certo. A função não recebe argumentos. Para ler eles, use Program.Args, como em Program.Args.Get(0) ([](jsc:programs_and_processes)).

```sg Greeter.sg
use standard;

int main(void) {
    printf("Hello\n");
    return 0;
}
```

O código de saída serve para o programa que iniciou este, que lê ele em Process.ExitCode.

## Um programa residente

Um programa residente tem três métodos, que a própria máquina chama.

Table: O que a máquina chama em um programa residente

| No Sigma# | No Sigma | Quando |
| --- | --- | --- |
| `OnInit` | `on_init` | Uma vez, quando o programa começa. |
| `OnTick` | `on_tick` | Uma vez por tick do jogo, 20 vezes por segundo. O próximo só vem depois que o último acabou, então um OnTick lento não acumula. |
| `OnDestroy` | `on_stop` | Quando alguém para o programa, se a máquina ainda tiver tempo de rodar ele. |

No Sigma#, uma classe que implementa IScript precisa escrever os três, com public void na frente, mesmo que algum fique vazio. Se ela for construída em cima da classe Script, escreve só os que precisar, com public override void. No Sigma, basta deixar de fora as funções que você não usa. E as variáveis escritas fora das funções guardam o valor de um tick para o outro.

```sg Light.sg
use standard;

static int ticks = 0;

void on_init(void) {
    printf("the light is on\n");
}

void on_tick(void) {
    ticks++;
}
```

A cada tick, o computador dá ao programa uma quantidade de instruções, como explica a [página dos créditos](jsc:credits_per_tick). E lembre que um texto criado no on_tick ocupa memória a cada tick, então cuidado com o que você cria ali ([](jsc:sigma_dispose)).

Quando você inicia um programa residente no prompt, ele vai para o segundo plano e devolve o prompt na hora. O que ele escreve com Console.PrintLine, ou com printf, sai no terminal de onde foi iniciado, no meio do que você estiver digitando. Se você fechar esse terminal, ele continua rodando, e as linhas dele continuam indo para a tela do terminal, que um monitor no mundo mostra. Ele também volta junto com o mundo ([](jsc:saved_with_world)). Para parar, use sigma stop com o número dele ([](jsc:sigma_run)).

## Se algo der errado

> [!PROBLEM] O compilador diz que um programa precisa de exatamente um ponto de partida, e este tem 0.
> No Sigma#, crie uma classe com um método static chamado Main, ou uma que implemente IScript. No Sigma, escreva uma função main, ou então on_init e on_tick.

> [!PROBLEM] O compilador diz que uma classe diz que é um 'IScript' mas não tem 'OnInit()'.
> Escreva os três métodos, OnInit, OnTick e OnDestroy. Os que você não usar ficam só com as chaves vazias.

> [!PROBLEM] O compilador diz que 'int Main()' ou 'Main(string[])' precisa do Σ# 2; este projeto é Σ# 1.
> Use uma forma do Main que a versão do seu projeto tenha, ou mude a versão do projeto.

> [!SEE] jsc:sigma_namespaces_using, jsc:sigma_inheritance, jsc:sigma_run
