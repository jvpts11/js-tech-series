---
section: sigma_start
order: 408
---
# Compilando com sgsc e scc

Compilar é transformar o seu arquivo-fonte em uma listagem, que é o que o computador consegue rodar. Você compila pela linha de comando, com o compilador da sua linguagem: sgsc para o Sigma#, scc para o Sigma. Cada um vem em um pacote com o mesmo nome, que precisa ser instalado antes ([](jsc:sigma_installing)).

A {{table}} mostra os dois compiladores.

Table: Os dois compiladores

| Comando | Linguagem | Conjunto de instruções padrão |
| --- | --- | --- |
| `sgsc` | Sigma# | `x86` |
| `scc` | Sigma | `IA-16` |

Os dois aceitam as mesmas opções. Se você digitar o comando sem nenhum arquivo, ele mostra a linha de uso.

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sgsc", "typed": true}, {"text": "usage: sgsc <file.sgs> [more.sgs ...] [-o <out.asm>] [--arch <isa>] [--lang <version>]"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

Se você colocar vários arquivos depois do comando, eles são compilados juntos, como um programa só.

A {{table}} mostra as opções do sgsc e do scc.

Table: As opções do sgsc e do scc

| Opção | O que faz |
| --- | --- |
| `-o <file>` | Escolhe o nome da listagem. Sem ela, a listagem fica com o nome do primeiro arquivo-fonte, terminando em .asm. |
| `--arch <isa>` | Compila para um conjunto de instruções, com o nome que ele tem na página dos processadores, como IA-16, x86, x86-64, PowerPC ou ARM64. Maiúsculas e minúsculas tanto faz. Sem ela, vale o padrão da linguagem. |
| `--lang <version>` | Prende a compilação a uma versão da linguagem, de 1 a 3. Sem ela, vale a mais nova que o compilador instalado conhece. |
| `--debug` | Compila para o depurador: a listagem leva as linhas que ele lê, e DEBUG fica definido ([](jsc:sigma_debugging)). |

A página completa de cada compilador vem a seguir.

```command
id: jsc:command/linux/sgsc
```

```command
id: jsc:command/linux/scc
```

Quando dá certo, o compilador mostra primeiro o nome e a versão dele, depois como a compilação está indo e, no fim, o que gravou. Aqui ele compila um arquivo chamado hello.sgs:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sgsc hello.sgs", "typed": true}, {"text": "Σ# Compiler 3.0"}, {"text": "Building on 8 cores at 4.0 GHz"}, {"text": "[1/1] hello.sgs               1.0 s"}, {"text": "[####################] 100%"}, {"text": ""}, {"text": "sgsc: wrote hello.asm"}, {"text": "run it with: sigma run hello.asm"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

O número da primeira linha é a versão do compilador instalado no seu computador, e o primeiro dígito dele é a versão mais nova da linguagem que ele compila. O pacote mais novo é o 3.0.

Compilar não roda o programa. É a última linha que diz como rodar: com o comando sigma, ou pelo nome da listagem, se o computador for um Vintage ([](jsc:sigma_run)).

Uma listagem é texto, então dá para abrir e ler linha por linha. Só que, quando ela passa de 32.767 caracteres, é guardada compactada: roda igual, mas não há o que ler nela.

## Quanto tempo leva

Compilar leva tempo, como qualquer trabalho do computador: de um a vinte segundos. Quanto mais código, mais demora, e quanto melhor o processador, menos. Uma compilação para lançar, que é trabalhada para rodar rápido, demora mais do que a do depurador. Os estúdios levam o mesmo tempo que o prompt para o mesmo código no mesmo computador.

Enquanto isso, o compilador ocupa o terminal e um pouco da memória. Cada arquivo tem a sua linha, com o segundo em que ficou pronto, e embaixo uma barra diz quanto falta. [[Ctrl]]+[[C]] para tudo, e nada é gravado.

## Quando o arquivo-fonte tem um erro

O compilador mostra cada erro em uma linha, como hello.sgs(3,5): erro S2001: esperava ';', mas encontrou 'x'.

Table: Como ler um erro

| Parte | O que significa |
| --- | --- |
| hello.sgs | O arquivo-fonte que tem o erro. |
| (3,5) | A linha e a coluna em que está o problema. |
| erro CODE: mensagem | O tipo de mensagem, um código que identifica o problema e a explicação dele. |

Um aviso tem a mesma cara, só que diz aviso em vez de erro e aparece em um texto mais apagado. Quando a compilação falha, a última linha conta os erros, como em "sgsc: 1 erro, nada foi escrito", e nenhuma listagem é gravada. Comece sempre pelo primeiro erro, porque muitas vezes os outros são consequência dele. Cada código está explicado em [](jsc:sigma_errors).

## Compilando com sigma build

O runtime tem o próprio comando de compilar, o sigma build, que faz mais do que um compilador. Ele descobre a linguagem pelo final do nome do arquivo e, se você não disser qual arquivo, compila todos os da pasta em que você está, ou os da pasta src que estiver dentro dela.

O que ele grava é um programa, e não uma listagem: `bin\Debug\hello.exe` no MC-DOS e no Frames, `bin/Debug/hello` no Linux e nos outros sistemas Unix, `hello.app` nos da Quince. Um programa roda pelo nome e não precisa do runtime.

Table: O comando sigma build

| Comando | O que faz |
| --- | --- |
| `sigma build <source> [-o <out.asm>] [--isa <isa>[,<isa>...]] [--lang <version>]` | Compila um arquivo-fonte para os conjuntos de instruções que você disser, ou para o padrão da linguagem, sem --isa. O final do nome do arquivo diz qual é a linguagem. |
| `sigma build --release` | Grava o programa em `bin/Release`, a pasta da versão que você entrega para os outros. |
| `sigma build --listing` | Grava também a listagem, na pasta obj, para você ler. |
| `sigma build --start` | Roda o programa assim que ele termina de compilar. |
| `sigma build --heap <n>M` | Pede essa quantidade de memória para o que o programa guarda, de 1 a 64 megabytes (MB), como em `--heap 8M`. |
| `sigma package` | Compila o programa da pasta e empacota ele para um gerenciador de pacotes ([](jsc:sigma_sharing)). |

Já com -o, ele grava uma listagem com o nome que você der, como o sgsc e o scc fazem.

Um programa que não pede memória fica com a que a máquina dá para todos: 1 megabyte (MB) em um computador Vintage ou Legacy, 4 em um Transition, 8 em um Standard, 16 em um Advanced e 32 em um Exa. Se ele guardar mais do que tem, ele para, e o terminal avisa. Peça mais aqui, com --heap, ou só para uma vez, com `sigma run hello.exe --heap 8M`. O programa pronto também pode ser grande: o arquivo dele, como qualquer outro, guarda até 1.048.576 caracteres, e ele fica compactado, então a listagem pode ser maior que isso.

Sem --isa, um programa em Sigma# é compilado para x86, o conjunto mais antigo que roda ele. Assim ele abre em qualquer PC da era Legacy em diante, inclusive nos de 64 bits.

## Compilando para vários conjuntos de instruções

Um programa só roda na linha de processadores para a qual foi compilado. As máquinas da Quince têm linhas próprias (68k, PowerPC e ARM64), então, para o mesmo programa rodar nelas e nas outras, você usa o sigma build. Colocando vários conjuntos de instruções depois de --isa, sai um build universal: um arquivo só, com uma listagem para cada conjunto, e cada máquina roda a do processador dela. O arquivo fica do tamanho de todas somadas. Aqui um deles é gravado em hello.asm:

```session
{"lines": [{"prompt": "player@pc:~$ ", "text": "sigma build hello.sgs --isa powerpc,x86-64 -o hello.asm", "typed": true}, {"text": "sigma: wrote hello.asm"}, {"text": "a universal build for PowerPC, x86-64, which runs on each"}, {"text": "run it with: sigma run hello.asm"}], "look": "jsc:guide/terminal/bash", "title": "Ubuntu"}
```

## Se algo der errado

> [!PROBLEM] Aparece "sgsc: 1 erro, nada foi escrito", ou a mesma mensagem com mais erros.
> Leia os erros que vieram antes dela, corrija as linhas indicadas e compile de novo.

> [!PROBLEM] O compilador mostra o nome do comando e um erro de leitura.
> Ele não achou o arquivo-fonte. Confira o nome, e se o arquivo está mesmo na pasta que você indicou.

> [!PROBLEM] Aparece a linha de uso, com as opções.
> Faltou dizer o arquivo-fonte: coloque pelo menos um.

> [!PROBLEM] Aparece "hello.sg é um arquivo Σ; o sgsc compila só Σ#: compile-o com o scc".
> Use o compilador que ele indica: o scc para um arquivo que termina em .sg, o sgsc para um que termina em .sgs.

> [!PROBLEM] Aparece "IA-16 executa somente Σ; escreva em Σ e compile com o scc".
> Um programa em Sigma# não roda em IA-16. Escreva em Sigma e compile com o scc, ou escolha x86 ou x86-64 no --arch.

> [!PROBLEM] Aparece "nenhum conjunto de instruções se chama", seguido dos nomes que existem.
> Use um dos nomes da lista, como IA-16, x86, x86-64, 68k, PowerPC ou ARM64.

> [!PROBLEM] Aparece "'4' não é uma versão do Σ#; existem da 1 à 3".
> Use 1, 2 ou 3 depois de --lang.

> [!PROBLEM] Aparece "este compilador conhece o Σ# 1 no máximo; o Σ# 2 precisa de um mais novo".
> Atualize o pacote do compilador, ou use uma versão menor depois de --lang.

> [!SEE] jsc:sigma_errors, jsc:sigma_run
