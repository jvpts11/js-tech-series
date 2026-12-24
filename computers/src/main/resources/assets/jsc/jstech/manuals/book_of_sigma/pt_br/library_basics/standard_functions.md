---
section: library_basics
order: 438
---
# Os nomes antigos: printf, rand e os outros

As linguagens das primeiras máquinas chamavam a biblioteca por nomes curtos, sem nenhum tipo na frente: printf, rand, strlen. O Sigma é escrito com eles, e o Sigma# também aceita, ao lado da forma longa de cada um. Esta página lista todos, com o membro da biblioteca que cada nome chama, para você poder ler sobre ele na página certa. Se você nunca usou o printf, comece por [](jsc:sigma_printf_old_names).

No Sigma#, um nome antigo é só outro jeito de escrever a mesma chamada: puts(s) e Console.PrintLine(s) viram a mesma coisa depois de compilar. E, se o seu programa tiver um método ou uma variável com um desses nomes, vale o seu.

No Sigma, os nomes que escrevem texto trabalham com arrays de caracteres na memória: strcpy, strcat, strlen, strstr, sprintf e fgets. A tabela deles está mais abaixo, e a página [](jsc:sigma_c_text_memory) mostra como usar cada um.

O printf é da versão 1. As chamadas de memória crua e os blocos do Create são da versão 3. Todos os outros nomes desta página são da versão 2, então uma compilação mais antiga recusa eles.

A {{table}} mostra os nomes antigos para escrever e ler:

Table: Escrever e ler

| Nome antigo | Chamada da biblioteca |
| --- | --- |
| `printf(format, ...)` | Console.Print, com o formato preenchido pelos valores que vêm depois dele. |
| `sprintf(format, ...)` | Devolve o texto em vez de mostrar. |
| `puts(text)` | Console.PrintLine: escreve e termina a linha. |
| `putchar(char)` | Console.Print com um caractere só. |
| `gets()` | Console.ReadLine: espera uma linha. |
| `getchar()` | Console.Read: o próximo caractere, como número. |
| `scanf(format, out value)` | Console.Scan: um valor por chamada, então o formato tem um buraco e mais nada. No Sigma você escreve a variável com &, como no C: scanf("%d", &n). |

Estes são os que trabalham com números e texto:

Table: Números e texto

| Nome antigo | Chamada da biblioteca |
| --- | --- |
| `exit(status)` | Program.Exit: termina o programa com esse código. |
| `abs, min, max` | Math.Abs, Math.Min e Math.Max. |
| `floor, sqrt, pow` | Math.Floor, Math.Sqrt e Math.Pow. |
| `atoi(text)` | Convert.ToInt(text, 0): dá 0 quando o texto não é um número. |
| `atof(text)` | Convert.ToDouble, que para o programa quando o texto não é um número. |
| `itoa(value, base)` | Convert.ToString(number, base). Sem a base, é na base 10. |
| `srand(seed)` | Random.Seed: recomeça a sequência. |
| `rand()` | Random.Next(32768): um número de 0 a 32767. |
| `strlen(text)` | O tamanho do texto, como text.Length. |
| `strstr(text, part)` | A posição do pedaço dentro do texto, como text.IndexOf, ou -1. |
| `strcmp(a, b)` | string.Compare: a ordem de dois textos. |
| `strcpy(out dest, src)` | Coloca o texto em dest. |
| `strcat(ref dest, src)` | Junta o texto no fim de dest. |
| `toupper, tolower` | char.ToUpper e char.ToLower: um caractere em maiúscula ou em minúscula. |
| `isdigit, isalpha, isspace` | char.IsDigit, char.IsLetter e char.IsWhiteSpace. |

E estes são os dos arquivos e dos dispositivos:

Table: Arquivos e dispositivos

| Nome antigo | Chamada da biblioteca |
| --- | --- |
| `remove(path)` | File.Delete: devolve true ou false. |
| `rename(from, to)` | File.Move: devolve true ou false. |
| `fopen(path, mode)` | File.Open: devolve um FILE, ou null. |
| `fclose(file)` | FILE.Close(). |
| `fgets(out line, file)` | FILE.ReadLine: devolve false no fim do arquivo. |
| `fputs(text, file)` | FILE.Write com o texto. |
| `fprintf(file, format, ...)` | FILE.Write com o texto já formatado. |
| `fscanf(file, format, out value)` | FILE.Scan: um valor por chamada. No Sigma, com & no lugar do out. |
| `fgetc(file)` | FILE.Read(), o próximo caractere, como número. |
| `fputc(char, file)` | FILE.Write com um caractere só. |
| `feof(file)` | FILE.AtEnd. |
| `rewind(file)` | FILE.Seek(0): volta para o começo. |
| `fseek(file, place)` | FILE.Seek com a posição. |
| `ftell(file)` | FILE.Position: a posição de agora. |
| `bus(name)` | Bus.Named: o barramento da rede com esse nome ([](jsc:buses_library)). |
| `redstone(name)` | Redstone.Named: a Interface de Redstone com esse nome ([](jsc:redstone_library)). |
| `craftInterface(name)` | CraftInterface.Named ([](jsc:crafting_library)). |
| `craftRouter(name)` | CraftRouter.Named. |
| `rotation, scanner, train, uplink` | Rotation.Named, Scanner.Named, Train.Named e Uplink.Named: os blocos para o Create ([](jsc:create_library)). |

As chamadas de memória crua chegaram junto com os ponteiros, e se escrevem igual nas duas linguagens:

Table: Memória crua, na versão 3

| Nome antigo | Chamada da biblioteca |
| --- | --- |
| `malloc(bytes)` | Memory.Alloc: um bloco novo de memória crua. |
| `calloc(count, size)` | Memory.AllocZeroed: um bloco para count valores desse tamanho. |
| `realloc(p, bytes)` | Memory.Resize: o mesmo bloco, com outro tamanho. |
| `free(p)` | Memory.Free: devolve o bloco. |
| `memcpy(dest, src, bytes)` | Memory.Copy, na mesma ordem. |
| `memset(p, value, bytes)` | Memory.Fill, na mesma ordem. |
| `memcmp(a, b, bytes)` | Memory.Compare: abaixo de zero, zero ou acima de zero. |

No Sigma#, elas só entram em código unsafe ([](jsc:sigma_pointers)).

A {{table}} mostra os nomes que só o Sigma tem, e os que lá trabalham com caracteres:

Table: Os nomes próprios do Sigma

| Nome | O que faz |
| --- | --- |
| `strcpy(dest, src), strcat(dest, src)` | Copia o texto para os caracteres em dest, ou junta ele ao texto que já está lá. |
| `strncpy(dest, src, n)` | Copia no máximo n caracteres. |
| `strlen(s)` | Quantos caracteres vêm antes do zero. |
| `strstr(s, part)` | O endereço do pedaço dentro de s, ou NULL. |
| `sprintf(dest, format, ...)` | Escreve o texto nos caracteres em dest, e devolve quantos escreveu. |
| `fgets(s, n, file)` | A próxima linha do arquivo em s, cortada para caber em n, ou NULL no fim do arquivo. |
| `bus_items(list, most)` | Escreve o que a rede tem em um array de um struct seu, e devolve quantas linhas foram. |
| `last_error()` | Por que não deu certo a última chamada da biblioteca que falhou. |

## Os buracos de um formato

O formato funciona do mesmo jeito em printf, sprintf, scanf, fprintf e fscanf. Um buraco é um sinal de porcentagem e uma letra: %d para um número inteiro, %f para um número com casas decimais, %s para texto, %c para um caractere, e %% para escrever o próprio sinal de porcentagem.

O compilador conhece %d, %i, %u, %x, %X, %o, %f, %e, %E, %s, %c e %%. Na versão 1, só valem as letras d, i, f, s e c, com ou sem um l antes. As flags, a largura e a precisão chegaram na versão 2, junto com as outras letras. Já o scanf e o fscanf leem %d, %i, %u, %f, %e, %s e %c, sem largura.

> [!DEFINE] Função avulsa
> Um nome do estilo antigo, como printf ou rand. A biblioteca responde por ele com um membro que você também pode chamar pelo nome completo.

> [!DEFINE] Buraco
> Um lugar em um texto de formato, marcado com um sinal de porcentagem, que recebe um valor.

> [!DEFINE] FILE
> Um arquivo que o programa abriu, e em que ele trabalha um pedaço por vez.

> [!DEFINE] Null
> Valor nenhum. Uma chamada que devolve null respondeu com nada.

## Se algo der errado

> [!PROBLEM] O compilador diz que um buraco não é um que o printf tenha.
> Use um dos que o printf conhece, como %d para um número inteiro ou %s para texto.

> [!PROBLEM] O compilador diz que uma largura ou uma precisão não pode vir de um valor aqui.
> Escreva o número no próprio formato, como em %5d, em vez de um asterisco.

> [!PROBLEM] O compilador diz que o formato precisa ser escrito por extenso onde é usado, entre aspas.
> Escreva o formato na própria chamada, entre aspas, e não em uma variável.

> [!PROBLEM] O compilador diz "um valor por chamada" em um scanf.
> Dê ao scanf um formato com um buraco só e nada em volta, e a variável com out, como em scanf("%d", out n), ou com &, no Sigma, como em scanf("%d", &n). Para um segundo valor, faça uma segunda chamada.

> [!PROBLEM] O compilador recusa a palavra depois do out, no Sigma.
> O Sigma não tem out, então não dá para chamar scanf nem fscanf nele. Leia uma linha e transforme em número, como em atoi(gets()).

> [!PROBLEM] O rand() sempre sorteia os mesmos números.
> Todo programa começa a sequência dele no mesmo lugar. Chame srand(Time.Tick) uma vez, quando o programa começar.

> [!SEE] jsc:sigma_printf_old_names, jsc:sigma_c_text_memory, jsc:sigma_methods_out_ref
