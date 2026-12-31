---
section: sigma_failures
order: 426
---
# Liberando objetos com dispose

Todo objeto que o programa cria com new ocupa um pedaço da memória que ele tem para usar: de 1 MB num computador Vintage a 32 MB num Exa, a não ser que você inicie ele com mais ([](jsc:sigma_run)). E esta linguagem não tem coletor de lixo. Aqui, um objeto fica na memória até o seu programa descartar ele, ou até o programa acabar.

> [!DEFINE] Coletor de lixo
> A parte de uma máquina que acha os objetos que ninguém usa mais e libera a memória deles. Esta linguagem não tem um.

Um programa que faz o trabalho dele e termina quase nunca precisa se preocupar com isso, porque tudo some junto com ele. Já em um programa que fica rodando, ou que cria objetos sem parar em um loop, isso faz diferença.

A instrução dispose avisa que você terminou de usar um objeto. Escreva a palavra e o nome do objeto, como em dispose scratch;. Tem que ser mesmo um objeto: descartar um valor de enum ou um número é recusado.

```sgs Work.sgs
namespace Work;

class Scratch
{
    public int Size;
    public Scratch(int size) { Size = size; }
}

class Work
{
    static void Main()
    {
        Scratch scratch = new Scratch(4096);
        dispose scratch;
    }
}
```

Depois do dispose, a variável não guarda mais nada, e o objeto não pode mais ser usado. Usar essa variável para o programa com "não há nada aqui para acessar". E, se outra variável ainda apontar para o mesmo objeto, usar ela para o programa com "isto foi descartado e não pode ser usado".

O dispose libera só aquele objeto. O que ele guarda nos campos, como uma List só dele, continua na memória, então descarte isso antes.

## A memória de um programa que fica rodando

A memória é contada byte por byte: cada new tira um pouco do que o programa tem, e quando ele pede mais do que resta, para com uma mensagem de falta de memória, que diz quais linhas estão ocupando mais.

Texto também conta. Um texto entre aspas ocupa memória de novo toda vez que a linha dele roda, e o mesmo acontece com cada texto que o + cria. Em um loop, ou no OnTick, que roda 20 vezes por segundo, até um texto curto vai somando: um por tick enche 1 MB em menos de uma hora. Para um programa durar dias:

1. Guarde em campos, criados uma vez só, os objetos e os textos que ele usa o tempo todo.
2. Crie um texto novo só quando algo mudar, e não a cada tick.
3. Descarte o que era só para um momento, assim que terminar de usar.
4. Se ainda faltar, dê mais memória ao programa com --heap.

No Sigma, a memória que você pegou com malloc ou calloc volta com free. E um array de caracteres é escrito por cima, no mesmo lugar ([](jsc:sigma_c_text_memory)). Mas um texto entre aspas ocupa memória a cada vez que a linha dele roda lá também, assim como o printf e o sprintf.

## Se algo der errado

> [!PROBLEM] O compilador diz que só um objeto pode ser descartado, não 'Level'.
> Descarte só o que foi criado com new. Um valor de enum não é um objeto.

> [!PROBLEM] O programa para e diz que isto foi descartado e não pode ser usado.
> Crie um objeto novo com new quando precisar de um de novo.

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar, depois de um dispose.
> A variável que você descartou não guarda mais nada. Dê um objeto novo para ela antes de usar.

> [!PROBLEM] O programa para com uma mensagem de falta de memória.
> Olhe as linhas que a mensagem cita, e descarte o que elas criam quando não precisar mais. Ou inicie o programa com mais memória.

> [!SEE] jsc:sigma_no_exceptions, jsc:sigma_runtime_stops, jsc:sigma_limits
