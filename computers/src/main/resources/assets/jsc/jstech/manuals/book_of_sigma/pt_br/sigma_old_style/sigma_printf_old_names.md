---
section: sigma_old_style
order: 427
---
# printf e os nomes antigos

O Sigma guarda uma série de nomes curtos de um jeito mais antigo de programar, como printf, strlen e puts. Você chama eles direto, sem nenhum tipo na frente. No Sigma, eles são a própria biblioteca. No Sigma#, eles também existem, ao lado da forma longa de cada um. O primeiro que você vai usar é o printf, que escreve um texto com valores no meio.

> [!DEFINE] String de formato
> O texto que o printf escreve, com buracos nos lugares em que entram os valores.

> [!DEFINE] Buraco
> Um lugar em uma string de formato, marcado com um sinal de porcentagem e uma letra, em que um valor é escrito.

## printf

O printf recebe uma string de formato e, depois dela, um valor para cada buraco. Ele escreve o texto no console e não devolve nada. A string de formato precisa estar escrita na própria chamada, entre aspas, porque é o compilador que confere se os buracos combinam com os valores.

```sg Old.sg
use standard;

int main(void) {
    int n = 42;
    char word[8] = "ok";
    printf("n = %d, text = %s\n", n, word);
    return 0;
}
```

Este programa escreve n = 42, text = ok. O primeiro buraco recebe o número n, e o segundo recebe o texto de word. No Sigma, %s aceita um array de caracteres, lido até o zero do fim, ou um texto entre aspas.

O printf não termina a linha sozinho: quem faz isso é o \n do fim. Sem ele, o que você escrever depois continua na mesma linha.

A {{table}} mostra os buracos de uma string de formato.

Table: Os buracos de uma string de formato

| Buraco | O que ele espera | Versão |
| --- | --- | --- |
| `%d, %i` | Um número inteiro, int ou long | 1 |
| `%u, %x, %X, %o` | Um número inteiro | 2 |
| `%f` | Um número | 1 |
| `%e, %E` | Um número | 2 |
| `%s` | Texto | 1 |
| `%c` | Um char | 1 |
| `%%` | Nada: ele escreve um sinal de porcentagem | 1 |
| `l na frente, como em %ld` | Nada: é aceito, e não muda nada | 1 |
| `ll, h, hh na frente` | Nada: é aceito, e não muda nada | 2 |
| `Flags, largura, precisão` | Flags como - e 0, e uma largura ou precisão de até 999 | 2 |

%x escreve um número em hexadecimal, %o em octal, e %e com expoente. Já %f escreve o número como a linguagem escreve, então 2.5 sai como 2.5. Se você quer uma quantidade certa de casas, diga a precisão, como em %.2f, que escreve 2.50.

Entre o sinal de porcentagem e a letra, você pode dizer a largura do valor, e assim as colunas ficam alinhadas. A {{table}} mostra como o número 7 sai em cada caso:

Table: Larguras e flags

| Buraco | O que sai | O que ele faz |
| --- | --- | --- |
| `%5d` | quatro espaços, depois 7 | Pelo menos 5 lugares, com o valor à direita. |
| `%-5d` | 7, depois quatro espaços | Pelo menos 5 lugares, com o valor à esquerda. |
| `%05d` | 00007 | Pelo menos 5 lugares, completados com zeros. |
| `%+d` | +7 | O sinal sempre aparece. |

Tem que haver um valor para cada buraco, e do tipo que ele espera: %d quer um número inteiro, %s quer texto e %c quer um char. O compilador confere tudo isso antes de o programa rodar.

## sprintf e scanf

O sprintf recebe a mesma string de formato e os mesmos valores, mas devolve o texto em vez de mostrar. No Sigma, ele escreve o texto nos caracteres que você passa primeiro, como em sprintf(line, "%d of %s", n, word), e devolve quantos caracteres escreveu.

No Sigma#, o scanf lê do console um valor para uma variável. A string de formato dele tem um buraco só e mais nada, e a variável vai com out, como em scanf("%d", out n). Ele devolve 1 se leu um valor, e 0 se o que foi digitado não servia. No Sigma, você escreve a variável com & no lugar do out, como no C: scanf("%d", &n).

## Os nomes antigos

Todos os nomes antigos, menos o printf, precisam do projeto na versão 2 ou mais nova. No Sigma#, cada um é uma chamada da biblioteca, e dá o mesmo resultado que a forma longa: strlen(text) é o mesmo que text.Length. Se você tiver um método ou uma variável com o mesmo nome, vale o seu.

No Sigma, os que trabalham com texto trabalham com caracteres na memória: strcpy, strcat, strlen, strcmp e strstr, explicados na página [texto e memória](jsc:sigma_c_text_memory).

A {{table}} mostra alguns nomes antigos e a forma longa de cada um.

Table: Alguns nomes antigos e a forma longa

| Nome antigo | Forma longa | Versão |
| --- | --- | --- |
| `puts(text)` | `Console.PrintLine(text)` | 2 |
| `putchar(char)` | `Console.Print(char)` | 2 |
| `exit(int)` | `Program.Exit(int)` | 2 |
| `rand()` | `Random.Next(32768)` | 2 |
| `strlen(text)` | `text.Length` | 2 |
| `strcmp(a, b)` | `string.Compare(a, b)` | 2 |
| `atoi(text)` | `Convert.ToInt(text, 0)` | 2 |
| `toupper(char)` | `char.ToUpper(char)` | 2 |
| `fopen(path, mode)` | `File.Open(path, mode)` | 2 |

A lista completa, com a chamada que cada um faz, está na página dos [nomes antigos na biblioteca](jsc:standard_functions).

## Se algo der errado

> [!PROBLEM] O compilador diz que o formato do printf precisa ser escrito por extenso onde é usado, entre aspas, para que seus buracos possam ser lidos.
> Escreva a string de formato na própria chamada, entre aspas duplas. Para mostrar um texto que está em uma variável, use printf("%s", text).

> [!PROBLEM] O compilador diz printf: o formato tem 2 buracos e a chamada dá 1 valor.
> Dê um valor para cada buraco, na mesma ordem.

> [!PROBLEM] O compilador diz printf: '%d' espera um número inteiro, e isto é string.
> Use %s para texto, ou passe um número inteiro.

> [!PROBLEM] O compilador diz que '%q' não é um buraco que o printf tenha.
> Use um dos buracos da {{table:-3}}.

> [!PROBLEM] O compilador diz que 'strlen' precisa do Σ# 2; este projeto é Σ# 1.
> Coloque o projeto na versão 2 ou mais nova, ou use o printf, que existe em todas.

> [!SEE] jsc:sigma_strings_chars, jsc:sigma_library
