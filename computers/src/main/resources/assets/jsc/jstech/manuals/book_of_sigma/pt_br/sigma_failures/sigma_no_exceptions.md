---
section: sigma_failures
order: 425
---
# Sem exceções: formas Try e paradas

Coisas dão errado: o texto não é o número que você esperava, o arquivo não existe, a lista tem menos itens do que você achava. Esta página mostra o que um programa faz nessas horas.

Muitas linguagens avisam que um passo falhou com uma exceção, que outra parte do programa pode capturar e resolver. O Sigma não tem exceções, e o Sigma# só passou a ter na versão 3: antes dela, try, catch, throw e finally são recusados. Aqui você vai ver como escrever sem elas. Quando for ler um número de um texto, por exemplo, use uma forma Try, e assim o programa não para. As exceções do Sigma# 3 estão em [Exceções](jsc:sigma_exceptions).

> [!DEFINE] Exceção
> Um sinal de que um passo falhou, que o programa pode capturar e resolver em outro lugar.

## Perguntando antes

O programa pode perguntar antes, com uma forma Try, ou deixar que o problema pare ele. Uma forma Try é uma chamada da biblioteca que diz se deu certo e entrega o resultado pelo out.

> [!DEFINE] Forma Try
> Uma chamada da biblioteca que devolve true se deu certo e false se não deu, e entrega o resultado pelo out.

A {{table}} mostra as formas Try.

Table: As formas Try

| Chamada | O que devolve |
| --- | --- |
| `Convert.TryInt(text, out int)` | Um bool: se o texto é um número inteiro. O número vem pelo out. |
| `Convert.TryLong(text, out long)` | Um bool: se o texto é um long. O valor vem pelo out. |
| `Convert.TryDouble(text, out double)` | Um bool: se o texto é um número com casas decimais. O valor vem pelo out. |
| `Convert.TryBool(text, out bool)` | Um bool: se o texto é verdadeiro ou falso. O valor vem pelo out. |
| `File.TryRead(path, out string)` | Um bool: se deu para ler o arquivo. O texto dele vem pelo out. |
| `Map.TryGet(key, out value)` | Um bool: se a chave está lá. O valor dela vem pelo out. |

```sgs Reader.sgs
using System.*;
using System.Utils.*;
using System.IO.*;

namespace Parse;

class Reader
{
    static void Main()
    {
        string text = "42";
        int n;
        if (Convert.TryInt(text, out n))
        {
            Console.PrintLine("" + n);
        }
        else
        {
            Console.PrintLine("not a number");
        }
    }
}
```

Outras chamadas respondem no próprio resultado. O File.Write devolve false quando o disco está cheio, o File.Open devolve null quando não consegue abrir o arquivo e, da versão 2 em diante, Convert.ToInt(text, 0) dá 0 para um texto que não é um número. Então confira sempre o que a chamada devolveu antes de continuar.

No Sigma, uma função que falha devolve NULL, 0 ou -1, e last_error() diz o motivo ([](jsc:sigma_c_text_memory)). O Convert e o File de lá têm menos chamadas, e nenhuma forma Try. O que o Sigma oferece está na [página de números](jsc:numbers_and_time) e na [página de arquivos](jsc:files_and_file_handles).

## Quando o programa para

Uma parada é outra história. O programa para na hora, escreve uma mensagem no console e não continua, e o código de saída dele é 1. Sem exceções, nada segura uma parada. Já em um programa em Sigma# 3 que usa exceções, quase toda parada vira uma exceção que ele pode capturar. A lista completa das mensagens está na [página das paradas durante a execução](jsc:sigma_runtime_stops).

A {{table}} mostra as paradas que a própria linguagem causa.

Table: As paradas que a própria linguagem causa

| A mensagem começa com | O que causou |
| --- | --- |
| dividido por zero | Uma divisão por zero. |
| tirou o resto de uma divisão por zero | Um resto de divisão por zero. |
| não há nada aqui para acessar | Uma variável vazia foi usada como se guardasse um objeto. |
| não há posição 4 em um array de 4 | Um índice fora do array. |
| isto foi descartado e não pode ser usado | Um objeto usado depois do dispose dele. |
| as chamadas foram 1024 níveis fundo | Um método que chama a si mesmo sem parar. |
| sem memória | O programa pediu mais memória do que pode usar. |
| tentativa de ler ou escrever memória protegida | Um ponteiro leu ou escreveu fora de qualquer bloco de memória crua. O sistema do computador pode dizer isso com as palavras dele, como Falha de segmentação (imagem do núcleo gravada). |

E uma falha é ainda outra coisa: foi a própria máquina que não conseguiu cumprir uma instrução, e só aquele programa para. A mensagem diz que o runtime não conseguiu executar o passo.

> [!DEFINE] Falha
> Um erro da própria máquina em uma instrução, que para só aquele programa.

## Se algo der errado

> [!PROBLEM] O programa para e diz que não há nada aqui para acessar.
> Confira se a variável guarda um objeto antes de usar ela. Se não guardar, crie um com new.

> [!PROBLEM] O programa para e diz que isto foi descartado e não pode ser usado.
> Não use um objeto depois do dispose dele. Veja [Liberando objetos com dispose](jsc:sigma_dispose).

> [!PROBLEM] O programa para e diz "dividido por zero".
> Antes de dividir, confira se o divisor não é zero.

> [!PROBLEM] O programa para e diz que '4x' não é um número.
> O Convert.ToInt recebeu um texto que não é um número. Use o Convert.TryInt, que avisa em vez de parar.

> [!PROBLEM] O compilador recusa try.
> O Sigma não tem try, e o Sigma# só tem a partir da versão 3. Confira o valor antes do passo, use uma forma Try, ou passe o projeto em Sigma# para a versão 3.

> [!SEE] jsc:sigma_runtime_stops, jsc:sigma_dispose, jsc:sigma_exceptions
