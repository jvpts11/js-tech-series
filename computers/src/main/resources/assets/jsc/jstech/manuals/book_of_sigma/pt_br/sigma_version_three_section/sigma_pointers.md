---
section: sigma_version_three_section
order: 436
---
# Ponteiros e memória crua

Um ponteiro guarda o endereço de um valor na memória crua, que são bytes que o programa pediu, sem nenhum objeto em volta. int\* é um ponteiro para um int. Ele pode apontar para um int, um long, um byte, um char, uma struct que só tenha valores, ou para nada em especial, com void\*. O tipo byte, que é um número inteiro de 0 a 255, veio junto com os ponteiros.

No Sigma, você usa ponteiros desde o primeiro dia: todo array e todo texto é um, e uma função que muda um valor recebe o endereço dele. Já no Sigma# quase nunca faz falta, porque as classes, as listas e o out resolvem isso. Lá, os ponteiros só são aceitos em código unsafe: um método marcado como unsafe, ou um bloco unsafe { ... }. Um arquivo em Sigma é unsafe inteiro, como era no C.

A {{table}} mostra o que um ponteiro faz:

Table: O que um ponteiro faz

| Como escrever | O que significa |
| --- | --- |
| `&x` | O endereço de x, que pode ser uma variável local, um parâmetro ou um lugar que um ponteiro alcança. Daí em diante, x mora na memória crua até o método dele retornar. |
| `*p` | O valor para onde p aponta, para ler ou escrever. |
| `p->Count` | Um campo da struct para onde p aponta. |
| `p[i]` | O valor que está i lugares depois daquele para onde p aponta. |
| `p + n, p - n, p++` | O ponteiro, andando n valores do tipo para onde ele aponta. |
| `p - q` | Quantos valores existem entre dois ponteiros, como um long. |
| `p == q, p < q` | Compara dois endereços. null não aponta para nada, e no Sigma se escreve NULL, ou 0. |
| `(byte*) p` | O mesmo endereço, lido como outro ponteiro. |
| `stackalloc int[n]` | No Sigma#, espaço para n valores, liberado quando o método retorna. No Sigma se escreve int values[n]; |
| `sizeof(Cell)` | Quantos bytes um valor desse tipo ocupa. No Sigma, sizeof(struct cell). |

O uso mais simples é este: depois de int x = 3; e int \*p = &x;, a linha \*p = 5; muda o x para 5, porque p guarda o endereço de x.

## Pedindo e devolvendo memória

Estas são as chamadas que pedem e devolvem memória crua, com o nome de cada uma no Sigma# e no Sigma:

Table: As chamadas de memória crua

| Sigma# | Sigma | O que faz |
| --- | --- | --- |
| `Memory.Alloc(bytes)` | `malloc(bytes)` | Um bloco novo, com essa quantidade de bytes. |
| `Memory.AllocZeroed(count, size)` | `calloc(count, size)` | Um bloco novo, para count valores desse tamanho. |
| `Memory.Resize(p, bytes)` | `realloc(p, bytes)` | Um bloco do tamanho novo, com o que couber do antigo, que é liberado. |
| `Memory.Free(p)` | `free(p)` | Devolve o bloco. Liberar null não faz nada. |
| `Memory.Copy(dest, src, bytes)` | `memcpy(dest, src, bytes)` | Copia bytes de src para dest. |
| `Memory.Fill(p, value, bytes)` | `memset(p, value, bytes)` | Coloca o valor em todos os bytes. |
| `Memory.Compare(a, b, bytes)` | `memcmp(a, b, bytes)` | Abaixo de zero, zero ou acima de zero, conforme o primeiro byte diferente. |

Todo bloco de memória crua começa zerado e sabe o próprio tamanho. Ler ou escrever fora de qualquer bloco que ainda exista, depois do fim de um, em um que já foi liberado ou por um null é uma violação. No Sigma#, ela lança uma AccessViolationException. No Sigma, o programa morre com as palavras do próprio sistema, como Falha de segmentação (imagem do núcleo gravada) no Linux e nos BSDs.

Os bytes contam exatamente na memória do programa. Ler ou escrever por um ponteiro custa uma instrução, Alloc e Free custam o mesmo que new e dispose, e Copy, Fill e Compare custam mais uma para cada 64 bytes.

```sg Cells.sg
use standard;

struct cell {
    int value;
    struct cell *next;
};

int main(void) {
    struct cell *first = NULL;
    for (int i = 1; i <= 3; i++) {
        struct cell *made = calloc(1, sizeof(struct cell));
        made->value = i;
        made->next = first;
        first = made;
    }
    int total = 0;
    for (struct cell *at = first; at != NULL; at = at->next)
        total += at->value;
    printf("%d\n", total);
    return 0;
}
```

Este programa escreve "6". Ele cria três células, cada uma apontando para a que foi criada antes, e depois vai de uma para a outra até encontrar NULL. Uma struct com um campo que é ponteiro só existe no Sigma, que é unsafe inteiro. No Sigma#, um ponteiro só pode ficar em variáveis locais e parâmetros de código unsafe.

> [!DEFINE] Ponteiro
> Um valor que guarda o endereço de outro valor na memória crua.

> [!DEFINE] Memória crua
> Bytes que um programa pediu, sem nenhum objeto em volta, lidos e escritos por ponteiros.

## Se algo der errado

> [!PROBLEM] O compilador diz que um ponteiro só é guardado em código unsafe.
> Coloque unsafe no método, ou ponha essas linhas em um bloco unsafe.

> [!PROBLEM] O compilador diz que 'double\*' não é um ponteiro que a linguagem tem.
> Um ponteiro vai para int, long, byte, char, void ou uma struct. Coloque o double em uma struct, e aponte para ela.

> [!PROBLEM] O programa para com Falha de segmentação, ou lança uma AccessViolationException.
> Um ponteiro leu depois do fim do bloco dele, ou em um bloco já liberado. Confira o índice e o tamanho que você pediu, e libere cada bloco uma vez só, depois de usar ele pela última vez.

> [!SEE] jsc:sigma_exceptions, jsc:sigma_dispose, jsc:sigma_c_text_memory
