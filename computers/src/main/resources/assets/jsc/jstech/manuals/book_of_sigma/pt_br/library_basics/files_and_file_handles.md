---
section: library_basics
order: 440
---
# Arquivos: o arquivo inteiro e o arquivo aberto

Um arquivo é um dado com nome, guardado em um disco. O caminho é o nome completo dele: a letra da unidade, que diz qual é o disco, depois as pastas, e por fim o nome do próprio arquivo, como em C:/data/stock.txt. É em arquivos que um programa guarda o que precisa continuar existindo depois que ele acaba, ou o que outro programa vai ler.

Dá para trabalhar com um arquivo de dois jeitos. O File cuida do arquivo inteiro de uma vez: lê tudo, ou escreve tudo. Já o File.Open abre o arquivo e devolve um FILE, em que você lê e escreve um pedaço por vez até fechar. No Sigma#, os dois ficam em System.IO.

```sgs Diary.sgs
using System.IO.*;
using System.Utils.*;

namespace Garage;

class Diary
{
    static void Main()
    {
        string path = "C:/diary.txt";
        if (!File.Append(path, "Day " + Time.Day + "\n"))
        {
            Console.PrintLine("The line was not written");
            return;
        }
        string all;
        if (File.TryRead(path, out all))
        {
            Console.Print(all);
        }
    }
}
```

Cada vez que você roda este programa, ele acrescenta uma linha ao arquivo, e depois mostra o arquivo inteiro. O \\n é o que termina a linha dentro do arquivo.

## Caminhos

Escreva o caminho com barras normais, como C:/diary.txt, ou com barras invertidas em dobro, como C:\\\\diary.txt, porque uma barra invertida sozinha tem outro significado entre aspas. As duas formas funcionam em qualquer sistema. No Linux e nos outros sistemas Unix, o caminho começa com uma barra: /home/diary.txt.

Um caminho que não começa de nenhum desses jeitos é lido a partir da pasta em que está o prompt da própria máquina: o topo do C: no MC-DOS e no Frames, e a sua pasta pessoal em um sistema Unix. Só que essa pasta muda quando alguém digita cd ali. Então escreva o caminho completo em um programa que precise achar os arquivos dele de novo.

Para chegar a uma pasta que outro computador compartilha, coloque o nome dele na frente: //lab/pub/note.txt é o arquivo note.txt, na pasta pub do computador lab ([](jsc:shared_folders)).

## O arquivo inteiro

Table: Os membros do File

| Membro | O que faz |
| --- | --- |
| `File.Exists(path)` | Diz se dá para ler o arquivo. |
| `File.Read(path)` | O texto inteiro do arquivo. Para o programa se o arquivo não estiver lá. |
| `File.TryRead(path, out text)` | Verdadeiro e o texto, se deu para ler. Falso e um texto vazio, se não deu. Só no Sigma#. |
| `File.Write(path, text)` | Troca o que há no arquivo pelo texto. Devolve falso se não deu para gravar. |
| `File.Append(path, text)` | Acrescenta o texto no fim do arquivo, e cria o arquivo se ele não existir. Devolve falso se não deu. |
| `File.Delete(path)` | Apaga o arquivo. Devolve falso se não deu. |
| `File.MkDir(path)` | Cria uma pasta. Devolve falso se não deu. Só no Sigma#. |
| `File.List(path)` | Os nomes que há em uma pasta, em uma lista. O nome de uma pasta termina com uma barra. Só no Sigma#. |
| `File.Open(path, mode)` | Abre o arquivo para trabalhar nele aos pedaços: devolve um FILE, ou null. Versão 2. |
| `File.Move(from, to)` | Muda o nome do arquivo, ou leva ele para outra pasta. Devolve falso se não deu. Versão 2. |
| `File.Size, File.Changed, File.Watch` | O tamanho do arquivo, quando ele mudou pela última vez, e um aviso quando ele mudar: versão 3 ([](jsc:folders_library)). Só no Sigma#. |

Exists, Read e TryRead só olham o arquivo. Já Write, Append, Delete, MkDir e Move mexem no disco, e cada um devolve verdadeiro quando deu certo. Se algum devolver falso, o Program.LastError() diz com qual arquivo foi, e a lista de problemas mais abaixo mostra o que pode ter sido.

Uma leitura custa 50 instruções e uma gravação custa 100, e cada 4 KB soma mais um pouco, então não leia um arquivo a cada tick. Os preços de tudo estão em [](jsc:call_costs).

## Quando o arquivo não existe

O File.Read para o programa quando o arquivo não existe ou não pode ser lido. Aí o console mostra a mensagem do arquivo, como "stock.txt: arquivo não encontrado". Se você quer perguntar antes, e continuar de qualquer jeito, use o File.TryRead. O Sigma não tem TryRead, então lá pergunte com o File.Exists, ou abra o arquivo com fopen.

## O arquivo aberto: FILE

Um FILE é um arquivo que o programa abriu. Ele chegou na versão 2, junto com todos os membros dele. O programa trabalha em uma cópia só sua do texto, e nada chega ao disco até você chamar o Close, ou até o programa acabar com o arquivo ainda aberto.

A {{table}} mostra os membros de um FILE. Você escreve cada um depois do nome da sua variável: file.ReadLine(out line).

Table: Os membros de um FILE

| Membro | O que faz |
| --- | --- |
| `FILE.Close()` | Grava o texto no disco, se ele mudou, e fecha o arquivo. |
| `FILE.ReadLine(out line)` | Devolve a próxima linha. No fim do arquivo, devolve falso e uma linha vazia. |
| `FILE.Read()` | O próximo caractere, como número, ou -1 no fim. |
| `FILE.Scan(out value)` | Lê um valor do tipo da variável: 1 se havia um, 0 se não. |
| `FILE.Write(text)` | Escreve o texto no arquivo. |
| `FILE.Write(char)` | Escreve um caractere. |
| `FILE.Seek(place)` | Vai para uma posição, contada em caracteres desde o começo. Ela nunca passa do fim do arquivo. |
| `FILE.Position` | A posição de agora, em caracteres desde o começo. |
| `FILE.AtEnd` | Diz se a posição já é o fim do arquivo. |

O Write escreve no lugar em que a posição está, por cima do que havia ali. Em um arquivo aberto com a ou a+, ele sempre escreve no fim.

Quase todo mundo trabalha com um FILE pelos nomes antigos, fopen, fgets, fprintf e fclose. E, no Sigma, esse é o único jeito de ler uma linha ([](jsc:standard_functions)).

```sgs Lines.sgs
using System.IO.*;

namespace Garage;

class Lines
{
    static void Main()
    {
        FILE file = File.Open("C:/diary.txt", "r");
        if (file == null)
        {
            Console.PrintLine("There is no diary yet");
            return;
        }
        int count = 0;
        string line;
        while (file.ReadLine(out line))
        {
            count++;
        }
        file.Close();
        Console.PrintLine(count + " lines");
    }
}
```

## Modos

O modo diz como o arquivo é aberto. As letras b e t são ignoradas, então rb é o mesmo que r.

Table: Os modos do File.Open

| Modo | O que faz |
| --- | --- |
| `r` | Lê um arquivo que existe. Devolve null se ele não existir. |
| `w` | Escreve um arquivo, que começa vazio. |
| `a` | Acrescenta texto no fim do arquivo. |
| `r+` | Lê e escreve um arquivo que existe. |
| `w+` | Escreve um arquivo que começa vazio, e também lê. |
| `a+` | Acrescenta no fim, e também lê. |

> [!WARNING] Um arquivo aberto com w começa vazio. O texto que ele tinha é trocado pelo que o programa escrever.

> [!DEFINE] Modo
> O jeito em que um arquivo é aberto: para ler, para escrever, para acrescentar no fim, ou para os dois, com um sinal de mais.

## Se algo der errado

> [!PROBLEM] O programa para e diz que o arquivo não foi encontrado.
> Confira o caminho, ou use o File.TryRead, que pergunta antes e não para o programa.

> [!PROBLEM] O Write ou o Append devolve falso.
> O disco está cheio, a unidade está sem disco, ou o nome não é um que essa unidade aceite. Se for uma pasta compartilhada, ela pode estar aberta só para leitura. E um arquivo guarda no máximo 1.048.576 caracteres: quando o primeiro encher, comece outro.

> [!PROBLEM] O Write devolve falso para um arquivo que termina em .dat, ou para um que é do sistema.
> Um programa pode gravar os seus próprios arquivos .log, .ini e .sh, mas não os que são do sistema, como os que ficam nas pastas dele. Também não pode gravar um .dat, uma imagem, uma música ou um programa compilado, porque nada disso é texto. Use outro nome, ou outro final, como .txt, .csv ou .cfg.

> [!PROBLEM] O Delete devolve falso para um arquivo .dat.
> Um arquivo .dat representa os itens guardados no disco. Tire eles de lá pelo Interactor de Rede ([](jsc:network_interactor)).

> [!PROBLEM] O Move devolve falso.
> Já existe um arquivo com esse nome, ou a pasta que você indicou não existe. Escolha outro nome, ou apague o outro arquivo antes. E um arquivo de outro computador nunca é movido: leia com File.Read, grave com File.Write, e depois apague o original.

> [!PROBLEM] O MkDir devolve falso.
> A pasta já existe, a pasta em que ela ficaria não existe, ou a unidade não aceita pastas. Crie a pasta em uma unidade que aceite.

> [!PROBLEM] O Open devolve null.
> Confira se o modo está na {{table:-1}}, se o caminho não está em branco, e se o arquivo existe, no caso do modo r. Também há um limite de arquivos abertos ao mesmo tempo por programa: 8 em uma máquina Vintage, 20 em uma Legacy, e 64 nas outras eras. Feche os que você não precisa mais. O Program.LastError() diz qual foi o motivo.

> [!PROBLEM] O programa para no Close, com uma mensagem sobre o arquivo.
> Não deu para gravar o texto, e a mensagem diz por quê: o disco está cheio, ou o arquivo é um dos que são do sistema.

> [!PROBLEM] O programa para e diz que o arquivo foi aberto com "r", que não escreve.
> Abra o arquivo em um modo que escreva, como w, a ou r+.

> [!PROBLEM] O programa para e diz que o arquivo foi aberto com "w", que não lê.
> Abra o arquivo em um modo que leia, como r, r+ ou a+.

> [!PROBLEM] O programa para e diz que o arquivo está fechado.
> Abra o arquivo de novo com File.Open antes de usar.

> [!SEE] jsc:folders_library, jsc:disks, jsc:drives
