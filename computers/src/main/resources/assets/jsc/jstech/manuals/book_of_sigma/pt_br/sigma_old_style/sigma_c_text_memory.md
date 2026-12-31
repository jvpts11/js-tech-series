---
section: sigma_old_style
order: 426
---
# Texto e memória no Sigma

O Sigma não tem um tipo próprio para texto. Lá, um texto é um array de caracteres com um zero no fim. Você dá ao array o espaço do maior texto que ele vai guardar, mais um lugar para o zero, e as funções da biblioteca fazem o resto: copiam, juntam, medem e comparam.

> [!DEFINE] Array de caracteres
> Uma fila de valores char na memória, que guarda um texto até o zero que marca o fim dele.

```sg Names.sg
use standard;

int main(void) {
    char name[32] = "Ada";
    char line[64];
    strcat(name, " Lovelace");
    sprintf(line, "%s has %d letters", name, strlen(name));
    puts(line);
    if (strstr(name, "Love") != NULL)
        puts("found");
    return 0;
}
```

Este programa escreve "Ada Lovelace has 12 letters", e depois "found".

Um texto entre aspas serve em qualquer lugar que peça um texto. Na declaração de um array, como em char name[32] = "Ada";, ele é copiado para dentro. Depois disso, não troque o texto de um array com =: copie o novo com strcpy.

A {{table}} mostra as funções de texto.

Table: As funções de texto

| Função | O que ela faz |
| --- | --- |
| `strcpy(dest, src)` | Copia src para dest, com o zero dele. |
| `strncpy(dest, src, n)` | Copia no máximo n caracteres, e o zero só entra se src for mais curto. |
| `strcat(dest, src)` | Junta src no fim do texto que está em dest. |
| `strlen(s)` | Diz quantos caracteres vêm antes do zero. |
| `strcmp(a, b)` | Abaixo de zero se a vem primeiro, zero se são iguais, acima de zero se não. |
| `strstr(s, part)` | O endereço de part dentro de s, ou NULL se não estiver lá. |
| `sprintf(dest, format, ...)` | Escreve em dest o que o printf mostraria, e devolve quantos caracteres foram. |
| `atoi(s)` | O número inteiro escrito em s, ou 0 se não for um número. |

Nenhuma delas confere o espaço que existe em dest. Um texto maior que o array passa do fim dele, e o programa morre ali, então deixe sempre uma folga. Quando o texto vier de fora, como uma linha de um arquivo, corte com strncpy(name, line, 31) e depois faça name[31] = '\0';, e assim ele sempre termina em zero.

Para comparar dois textos, use strcmp(a, b) == 0. Com ==, você estaria perguntando se os dois estão no mesmo endereço.

Por baixo, cada uma dessas funções é uma chamada da biblioteca, que um programa em Sigma# com código unsafe também pode fazer, e é esse nome que aparece na listagem.

Table: O que o texto do Sigma vira

| No Sigma | Na biblioteca |
| --- | --- |
| um texto entre aspas onde se espera um char * | `Memory.PutText` |
| um char * lido onde se espera um texto, como no %s do printf | `Memory.ReadText` |
| `char name[32] = "Ada";` | `Memory.CopyText` |
| `strcpy`, `strncpy`, `strcat` | `Memory.TextCopy`, `Memory.TextCopyN`, `Memory.TextJoin` |
| `strlen`, `strstr` | `Memory.TextLength`, `Memory.TextFind` |
| `sprintf` | `Memory.WriteText` |
| `fgets` | `Memory.ReadLineInto` |
| `bus_items` | `Memory.PutStock` |

> [!DEFINE] NULL
> O endereço de nada. É o que uma função devolve quando não acha o que procurava, e escrever 0 onde se espera um endereço é a mesma coisa.

## Lendo o que o jogador digita

gets() devolve a próxima linha digitada, e atoi(gets()) já lê ela como um número. getchar() devolve o próximo caractere digitado, como o número dele. Enquanto o programa espera, a pergunta que você escreveu sem quebra de linha fica no lugar do prompt, e a resposta é digitada logo depois dela.

## Memória

Um array declarado em uma função dura enquanto a função roda, então nunca devolva o endereço dele com return. A memória que precisa durar mais, ou que só se sabe o tamanho com o programa rodando, você pede ao calloc ou ao malloc, e devolve com free. O sizeof diz quantos bytes um tipo ocupa, então calloc(64, sizeof(struct stock)) dá espaço para 64 delas, tudo zerado. Ele recebe um tipo, e não uma variável.

Table: As funções de memória

| Função | O que ela faz |
| --- | --- |
| `malloc(size)` | Dá size bytes de memória, todos zerados. |
| `calloc(count, size)` | Dá count vezes size bytes, todos zerados. |
| `realloc(p, size)` | Deixa a memória de p com size bytes, sem perder o que estava nela. |
| `free(p)` | Devolve a memória de p. |
| `memcpy(dest, src, size)` | Copia size bytes. |
| `memset(p, value, size)` | Coloca value em size bytes. |
| `memcmp(a, b, size)` | Compara size bytes, como o strcmp compara textos. |

Quando a memória do programa acaba, o malloc e o calloc não devolvem NULL: eles param o programa com uma mensagem de falta de memória. Um programa tem de 1 MB num computador Vintage a 32 MB num Exa, a não ser que você inicie ele com mais ([](jsc:sigma_run)).

## Arquivos, a rede e os erros

O fopen abre um arquivo e devolve um FILE *, ou NULL se não conseguir. O segundo valor diz para quê: "r" para ler, "w" para escrever do zero, "a" para acrescentar no fim. O fgets lê a próxima linha para um array de caracteres, sem a quebra do fim, e devolve NULL quando o arquivo acaba. O que não couber no array é deixado de fora. O fputs e o fprintf escrevem, e o fclose grava no disco o que foi escrito.

O Sigma não tem exceções. Uma função avisa que falhou pelo valor que devolve, que é NULL, 0 ou -1, e last_error() dá o texto com o motivo da última chamada da biblioteca que deu errado.

```sg Notes.sg
use standard;

int main(void) {
    char line[80];
    FILE *f = fopen("notes.txt", "r");
    if (f == NULL) {
        printf("no notes: %s\n", last_error());
        return 1;
    }
    while (fgets(line, 80, f) != NULL)
        puts(line);
    fclose(f);
    return 0;
}
```

O bus_items(list, most) lê o que a rede tem guardado para um array de uma struct sua. A struct precisa ter um campo char name[N], para o nome de cada item, cortado se não couber, e um campo int amount ou long amount, para a quantidade. Ele preenche no máximo most posições, e devolve quantas preencheu. O computador precisa estar em uma rede ([](jsc:what_a_network_is)).

## Se algo der errado

> [!PROBLEM] O compilador diz que um campo é um array dentro da sua struct.
> Um array não recebe valor com =. Copie o texto para ele com strcpy, ou preencha os elementos um por um.

> [!PROBLEM] O compilador diz que o bus_items preenche um array de uma struct com um array de char chamado name e um int ou um long chamado amount.
> Coloque esses dois campos na struct, com esses nomes, e passe para o bus_items um array dela.

> [!PROBLEM] O programa morre com "tentativa de ler ou escrever memória protegida", ou "Falha de segmentação (imagem do núcleo gravada)", em um strcpy, um strcat ou um sprintf.
> O array é menor que o texto. Declare ele maior, sem esquecer o lugar do zero.

> [!PROBLEM] O programa morre do mesmo jeito quando mostra um texto copiado com strncpy.
> O texto foi cortado e ficou sem o zero. Coloque um você mesmo na última posição do array.

> [!PROBLEM] O programa mostra só o começo de uma linha comprida de um arquivo.
> O array que você deu ao fgets é menor que a linha. Declare ele maior.

> [!SEE] jsc:sigma_c_programs, jsc:sigma_pointers, jsc:sigma_printf_old_names
