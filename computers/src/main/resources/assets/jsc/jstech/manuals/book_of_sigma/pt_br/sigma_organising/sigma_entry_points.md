---
section: sigma_organising
order: 422
---
# Onde um programa começa: Main e programas residentes

Todo programa tem exatamente um ponto de início. Quando você executa um programa, a máquina executa esse ponto primeiro. Há dois tipos de início. Um programa de console executa uma vez um método chamado Main e termina. Um programa residente continua ativo depois de iniciar e executa código a cada tick do jogo até ser parado.

> [!DEFINE] Ponto de entrada
> O ponto onde um programa começa a executar.

> [!DEFINE] Programa de console
> Um programa que executa o seu método Main uma vez, e termina quando Main retorna.

> [!DEFINE] Programa residente
> Um programa que inicia e depois fica ativo, executando os seus métodos a cada tick do jogo até ser parado.

A {{table}} mostra os dois tipos de programa.

Table: Os dois tipos de programa

| Tipo | Começa com | Termina quando |
| --- | --- | --- |
| Programa de console | `static void Main()` no Sigma#, `int main(void)` no Sigma | Main retorna. |
| Programa residente | Uma classe que implementa IScript no Sigma#, as funções on_init e on_tick no Sigma | Ele chama Program.Exit, ou exit no Sigma, ou o programa é removido. |

Um arquivo sem ponto de início é recusado, e também é recusado um arquivo com mais de um ({{table}}).

Table: As formas de Main

| Forma | Versão | Significado |
| --- | --- | --- |
| `static void Main()` | 1 | Executa uma vez, não recebe nada e não devolve nada. |
| `static int Main()` | 2 | Devolve um código de saída, um número inteiro, quando termina. |
| `static void Main(string[] args)` | 2 | Recebe os argumentos com que o programa foi iniciado. |
| `static int Main(string[] args)` | 2 | Recebe os argumentos e devolve um código de saída. |

Main precisa ser static, na classe que o contém. Um projeto está preso à versão que indica, então uma forma de Main que uma versão posterior acrescenta é recusada em um projeto anterior.

Um programa residente tem três métodos que a máquina chama. OnInit executa uma vez, quando o programa começa. OnTick executa uma vez por tick do jogo, e um novo tick espera até que o último OnTick termine, então um OnTick lento nunca se acumula. OnDestroy executa quando o programa é parado, se a máquina ainda tiver tempo para executá-lo. No Sigma#, escreva public void em cada um deles dentro de uma classe IScript. No Sigma, escreva as funções on_init, on_tick e on_stop, e deixe de fora as que você não precisa.

Um programa residente iniciado num prompt roda em segundo plano e devolve o prompt na hora. O que ele imprime com Console.PrintLine sai no terminal de onde foi iniciado, entre as linhas do que mais você digitar ali. Ele continua rodando quando você fecha esse terminal, e as suas linhas continuam indo para a tela do terminal, que um monitor no mundo mostra.

Um programa de console em Sigma é uma função chamada main. Ela devolve um int, o código de saída do programa, em que 0 quer dizer que tudo correu bem.

```sg Greeter.sg
use standard;

int main(void) {
    printf("Hello\n");
    return 0;
}
```

Um programa residente em Sigma escreve on_tick, e on_init quando tem algo para preparar. A cada tick do jogo, a máquina chama on_tick, como explica a [página de créditos](jsc:credits_per_tick). As variáveis escritas fora das funções guardam os seus valores de um tick para o outro.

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

## Se algo der errado

> [!PROBLEM] O compilador diz que o programa precisa de exatamente um ponto de início, e este não tem nenhum.
> No Sigma#, adicione uma classe com um método static chamado Main, ou uma classe que implemente IScript. No Sigma, escreva uma função chamada main, ou on_init e on_tick.

> [!PROBLEM] O compilador diz que 'Main' precisa da versão 2; este projeto é da versão 1.
> Escreva o Main que a versão do seu projeto tem, ou altere a versão que o projeto indica.

> [!SEE] jsc:sigma_namespaces_using, jsc:sigma_inheritance
