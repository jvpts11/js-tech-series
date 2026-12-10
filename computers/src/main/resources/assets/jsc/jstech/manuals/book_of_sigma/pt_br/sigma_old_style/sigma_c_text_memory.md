---
section: sigma_old_style
order: 426
---
# Texto e memória no Sigma

O Sigma não tem um tipo próprio para texto. Um texto é um array de caracteres, terminado por um zero. Você dá ao array espaço para o texto mais longo que ele vai guardar e mais um para o zero, e as funções da biblioteca copiam texto para ele, juntam, medem e comparam.

> [!DEFINE] Array de caracteres
> Uma fileira de valores char na memória, que guarda um texto até o zero que o termina.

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

Um texto escrito entre aspas serve em qualquer lugar onde se espera um texto. Escrito onde um array é declarado, como char name[32] = "Ada";, ele é copiado para o array. Um array nunca recebe um texto novo com =; copie um para ele com strcpy.

A {{table}} mostra as funções de texto.

Table: As funções de texto

| Função | O que ela faz |
| --- | --- |
| `strcpy(dest, src)` | Copia src para dest, com o seu zero. |
| `strncpy(dest, src, n)` | Copia no máximo n caracteres, e o zero só quando src era mais curto. |
| `strcat(dest, src)` | Junta src ao fim do texto em dest. |
| `strlen(s)` | Quantos caracteres vêm antes do zero. |
| `strcmp(a, b)` | Abaixo de zero quando a vem primeiro, zero quando são iguais, acima de zero no outro caso. |
| `strstr(s, part)` | O endereço de part dentro de s, ou NULL quando não está lá. |
| `sprintf(dest, format, ...)` | Escreve em dest o que o printf imprimiria, e devolve quantos caracteres. |
| `atoi(s)` | O número inteiro escrito em s. |

Cada uma delas é uma chamada da biblioteca por baixo, que um programa Sigma# em código unsafe também pode fazer, e que a listagem nomeia.

Table: A que o texto do Sigma se reduz

| No Sigma | Na biblioteca |
| --- | --- |
| um texto entre aspas onde se quer um char * | `Memory.PutText` |
| um char * lido onde se quer um texto, como pelo %s do printf | `Memory.ReadText` |
| `char name[32] = "Ada";` | `Memory.CopyText` |
| `strcpy`, `strncpy`, `strcat` | `Memory.TextCopy`, `Memory.TextCopyN`, `Memory.TextJoin` |
| `strlen`, `strstr` | `Memory.TextLength`, `Memory.TextFind` |
| `sprintf` | `Memory.WriteText` |
| `fgets` | `Memory.ReadLineInto` |
| `bus_items` | `Memory.PutStock` |

> [!DEFINE] NULL
> O endereço de nada. Uma função que não encontra nada o devolve, e 0 escrito onde se espera um endereço quer dizer o mesmo.

## Memória

Um array declarado em uma função vive enquanto a função roda. A memória que precisa durar mais do que ela, ou cujo tamanho só se sabe com o programa rodando, vem do calloc ou do malloc, e volta com o free. O sizeof dá quantos bytes um tipo ocupa, então calloc(64, sizeof(struct stock)) dá espaço para 64 delas, todas zeradas.

Table: As funções de memória

| Função | O que ela faz |
| --- | --- |
| `malloc(size)` | Dá size bytes de memória, ou NULL quando não há. |
| `calloc(count, size)` | Dá count vezes size bytes, todos zerados. |
| `realloc(p, size)` | Deixa a memória em p com size bytes, mantendo o que ela guardava. |
| `free(p)` | Devolve a memória em p. |
| `memcpy(dest, src, size)` | Copia size bytes. |
| `memset(p, value, size)` | Põe value em size bytes. |
| `memcmp(a, b, size)` | Compara size bytes, como o strcmp compara texto. |

## Arquivos, a rede e os erros

Um arquivo é aberto com o fopen, que devolve um FILE *, ou NULL quando não pode ser aberto. O fgets lê a próxima linha dele para um array de caracteres, sem o fim da linha, e devolve NULL no fim do arquivo. O fputs e o fprintf escrevem nele, e o fclose grava no disco o que foi escrito.

O Sigma não tem exceções. Uma função que falha diz isso com o que devolve, NULL, 0 ou -1, e o last_error() dá o texto do motivo pelo qual a última chamada da biblioteca que respondeu não o fez.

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

O bus_items(list, most) lê o que a rede guarda para um array de uma struct sua. A struct precisa de um campo char name[N] para o nome de cada item, cortado para caber, e de um campo int amount ou long amount para quantos há. Ele escreve no máximo most linhas, e devolve quantas escreveu.

## Se algo der errado

> [!PROBLEM] O compilador diz que um campo é um array dentro da sua struct.
> Um array não recebe um valor com =. Copie texto para ele com strcpy, ou dê valores aos seus elementos um a um.

> [!PROBLEM] O compilador diz que o bus_items preenche um array de uma struct com um array de char chamado name e um int ou um long chamado amount.
> Dê à struct esses dois campos, com esses nomes, e entregue ao bus_items um array dela.

> [!PROBLEM] O programa imprime só o começo de um texto longo.
> O array tem menos espaço que o texto. Declare-o mais longo, com espaço também para o zero.

> [!SEE] jsc:sigma_c_programs, jsc:sigma_pointers, jsc:sigma_printf_old_names
