---
section: examples_language
order: 512
---
# Nomes antigos

Os nomes antigos são funções curtas e conhecidas, como printf, puts e strlen, que aparecem em programas mais velhos. Cada um é um atalho para uma chamada que a biblioteca já tem. O puts, por exemplo, faz a mesma coisa que o Console.PrintLine. Então, se você conhece C, ou está copiando um programa de um livro, pode escrever eles do jeito que são.

Se o seu programa tiver um método ou uma variável com um desses nomes, é o seu que vale. Este exemplo precisa da versão 2, porque usa nomes antigos que chegaram nela, e porque o Main dele recebe argumentos.

## O programa

```sgs OldNames.sgs
using System.*;
using System.IO.*;
namespace Corpus;
class OldNamesCorpus {
    static int Main(string[] args) {
        puts("How many ingots?");
        putchar('>');
        Console.Print(' ');
        string line = gets();
        int letter = getchar();
        int count;
        int scanned = scanf("%d", out count) + Console.Scan(out count) + letter;
        string built;
        strcpy(out built, line);
        strcat(ref built, "!");
        FILE notes = fopen("notes.txt", "a+");
        string held;
        bool gotLine = fgets(out held, notes) && !feof(notes) && notes.ReadLine(out held) && notes.AtEnd;
        fputs(built, notes);
        fputc('.', notes);
        notes.Write("x");
        notes.Write('y');
        int where = fgetc(notes) + notes.Read() + ftell(notes) + notes.Position + notes.Scan(out count);
        rewind(notes);
        fseek(notes, 2);
        notes.Seek(1);
        fprintf(notes, "%05d\n", where);
        int more = fscanf(notes, "%d", out count);
        fclose(notes);
        FILE again = File.Open("notes.txt", "r");
        again.Close();
        bool moved = remove("old.txt") || rename("a.txt", "b.txt") || File.Move("b.txt", "c.txt");
        double asked = atof(line);
        int n = abs(-3) + min(4, 5) + max(1, 2);
        double root = sqrt(pow(3, 2)) + floor(2.5) + abs(-0.5) + min(1.5, 2) + max(0.5, 1);
        srand(1987);
        int lucky = rand();
        int length = strlen(line);
        int at = strstr(line, "ingot");
        string said = sprintf("%s: %d, %f", itoa(n), lucky + length + at, root + asked);
        printf("%s\n", said);
        printf("%-12s|%5d|%05.2f|%#x|%e|%u\n", said, n, root, lucky, asked, length);
        int order = strcmp(line, said) + string.Compare(said, line) + atoi(line) + Convert.ToInt(line, -1);
        char first = toupper('a');
        char last = tolower(char.ToUpper('z'));
        bool kinds = isdigit(first) || isalpha(last) || isspace(' ') || char.ToLower(first) == 'a'
                || char.IsDigit('1') || char.IsLetter('b') || char.IsWhiteSpace('\t');
        puts(itoa(order, 16) + Convert.ToString(lucky, 2) + first + last + kinds);
        if (args.Length > 1) {
            exit(0);
        }
        return args.Length;
    }
}
```

Ele pergunta quantos lingotes existem e fica esperando. Digite um número, como 16, e aperte [[Enter]]. Ele espera de novo: digite uma letra e um número, como x7, aperte [[Enter]] e digite mais um número. A primeira linha precisa ser um número, porque o atof para o programa com qualquer outro texto. No fim, ele deixa um arquivo chamado notes.txt na pasta em que você está.

## Entrada e saída

Table: Nomes antigos para mostrar e ler

| Nome antigo | A chamada completa |
| --- | --- |
| `printf` | `Console.Print, com um texto formatado` |
| `puts` | `Console.PrintLine` |
| `putchar` | `Console.Print, com um caractere` |
| `gets` | `Console.ReadLine` |
| `getchar` | `Console.Read` |
| `scanf` | `Console.Scan, com um valor` |
| `exit` | `Program.Exit` |

## Números e texto

Table: Nomes antigos para números e texto

| Nome antigo | A chamada completa |
| --- | --- |
| `abs, min, max` | `Math.Abs, Math.Min, Math.Max` |
| `sqrt, pow, floor` | `Math.Sqrt, Math.Pow, Math.Floor` |
| `atoi` | `Convert.ToInt, que dá 0 para um texto que não é um número` |
| `atof` | `Convert.ToDouble, que para o programa com um texto que não é um número` |
| `itoa` | `Convert.ToString, com uma base de 2 a 36, se você quiser` |
| `sprintf` | `o texto formatado, como um valor` |
| `srand, rand` | `Random.Seed e Random.Next(32768)` |
| `strlen` | `o Length do texto` |
| `strstr` | `o IndexOf do texto, ou -1 quando não está lá` |
| `strcmp` | `string.Compare: -1, 0 ou 1` |
| `strcpy` | `o lugar com out recebe o texto` |
| `strcat` | `o lugar com ref ganha o texto no fim` |
| `toupper, tolower` | `char.ToUpper, char.ToLower` |
| `isdigit, isalpha, isspace` | `char.IsDigit, char.IsLetter, char.IsWhiteSpace` |

## Arquivos

Table: Nomes antigos para arquivos

| Nome antigo | A chamada completa |
| --- | --- |
| `fopen` | `File.Open, que dá um FILE, ou null` |
| `fclose` | `o Close do arquivo` |
| `fgets` | `o ReadLine do arquivo` |
| `fputs, fprintf` | `o Write do texto` |
| `fscanf` | `o Scan do arquivo` |
| `fgetc` | `o Read do arquivo` |
| `fputc` | `o Write de um caractere` |
| `feof` | `o AtEnd do arquivo` |
| `rewind` | `o Seek para o 0` |
| `fseek` | `o Seek para a posição que você der` |
| `ftell` | `o Position do arquivo` |
| `remove` | `File.Delete` |
| `rename` | `File.Move` |

O que o programa escreve só chega ao disco quando o arquivo é fechado. O exemplo abre o notes.txt como "a+", que lê o arquivo e escreve no fim dele, e cria um se não existir.

O texto de um formato de printf tem buracos, e cada buraco é preenchido por um valor. Um buraco é um sinal de porcentagem e uma letra. Um número dentro dele define a largura, e um número depois de um ponto, como em %05.2f, define quantas casas vêm depois da vírgula.

Table: Os buracos de um formato

| Buraco | O que recebe |
| --- | --- |
| `%d, %i, %u, %x, %X, %o` | Um número inteiro. |
| `%f, %e, %E` | Um número do tipo double. |
| `%s` | Um texto. |
| `%c` | Um caractere. |
| `%%` | O próprio sinal de porcentagem. |

> [!DEFINE] Função sem prefixo
> Uma função que se escreve sem um tipo ou objeto antes do nome, como puts(...).

> [!DEFINE] Texto de formato
> Um texto com buracos, como %d, que os valores da chamada preenchem na ordem.

> [!DEFINE] Buraco
> Um lugar em um texto de formato que recebe um valor.

> [!DEFINE] FILE
> Um arquivo que o programa abriu com o fopen.

> [!DEFINE] Out
> Uma variável que o método preenche, e que a chamada passa para ele.

> [!DEFINE] Ref
> Uma variável que o método lê e muda, e que a chamada passa para ele.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o que você digitou não é um número.
> A primeira linha que você digita passa pelo atof. Inicie de novo e digite um número ali.

> [!PROBLEM] O programa é compilado na versão 1, e um nome que precisa da versão 2 é recusado com o código S3057. A mensagem diz qual é o nome, a linguagem e a versão de que ele precisa.
> Compile com --lang 2, ou tire o nome do programa. Veja [](jsc:sigma_examples_intro).

> [!PROBLEM] O formato do printf está guardado em uma variável, e o compilador recusa com o código S3053.
> Escreva o formato entre aspas, dentro da própria chamada.

> [!PROBLEM] O formato tem mais buracos do que a chamada tem valores, e o compilador recusa com o código S3055.
> Passe um valor para cada buraco, na ordem.

> [!PROBLEM] Um valor não serve para o buraco dele, como um texto em um %d, e o compilador recusa com o código S3056.
> Troque o valor, ou a letra do buraco, para os dois combinarem.

> [!PROBLEM] O scanf está com dois buracos, ou sem o out, e o compilador recusa.
> Escreva o scanf com um buraco e nada em volta, e a variável com out, como em scanf("%d", out n).

> [!PROBLEM] O seu método deixa um argumento out vazio em um dos caminhos, e o compilador recusa com o código S3037.
> Dê um valor ao argumento out antes de cada return.

> [!SEE] jsc:sigma_printf_old_names, jsc:sigma_methods_out_ref, jsc:sigma_library
