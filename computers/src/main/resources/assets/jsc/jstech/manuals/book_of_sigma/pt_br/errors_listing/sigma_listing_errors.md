---
section: errors_listing
order: 491
---
# Erros de listagem

A listagem é o arquivo de texto que o compilador grava a partir do seu programa, e é ela que a máquina lê quando o programa vai começar. Um erro de listagem é uma linha que a máquina não conseguiu ler. Quando isso acontece, o programa nem começa, e a máquina mostra só o primeiro erro, então corrija ele e tente de novo para ver se tem mais algum.

A mensagem traz o nome do programa, dois-pontos e a linha com o erro, assim: "hello.asm: (4,1): erro A4003: 'nonsense' não é uma instrução". O primeiro número entre parênteses é a linha da listagem, e não a do seu código-fonte. O segundo, a coluna, em uma listagem é sempre 1.

Quase ninguém vê um erro desses, porque uma listagem que o compilador gravou, e em que ninguém mexeu, não tem nenhum. Eles aparecem por três motivos: a listagem foi editada à mão, foi gravada por outra versão do mod, ou foi compilada para um processador que não é o desta máquina. E a solução quase sempre é a mesma: volte ao código-fonte e compile de novo, no computador que vai rodar o programa.

Toda listagem começa com uma linha de versão, como ".asm 4", que diz em qual versão do formato ela está escrita. O runtime lê as versões 2, 3 e 4. Se essa linha não existe, ele dá A4001 e não lê mais nada, e faz a mesma coisa quando a versão é uma que ele não lê. Por isso, nesses casos, só aparece esse erro.

> [!DEFINE] rótulo
> Um nome escrito antes de uma linha de um método, para onde um salto pode ir.

> [!DEFINE] diretiva
> Uma linha que começa com ponto, como .arch, .field ou .method, e que dá nome a uma parte do programa.

> [!DEFINE] operando
> O que vem escrito depois do nome de uma instrução, como um número ou um nome.

> [!DEFINE] lugar
> Um espaço numerado dentro de um método, em que ele guarda um valor enquanto roda.

> [!DEFINE] linha de slots
> O fim da primeira linha de um método, como "slots 3", que diz quantos lugares o método tem.

A {{table}} mostra os erros no texto da listagem:

Table: Erros no texto da listagem

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `A4001` | a listagem precisa começar com uma linha de versão | A primeira linha não é a de versão, ou não diz qual é a versão. Compile o código-fonte de novo. |
| `A4002` | este runtime lê a versão <versão> do assembly, e esta listagem é a versão <versão> | A listagem foi gravada por uma versão do mod mais nova que esta. Compile o código-fonte de novo aqui. |
| `A4003` | '<nome>' não é uma instrução | Esse nome não é uma instrução do formato da listagem. Confira se está escrito certo, ou compile o código-fonte de novo. |
| `A4004` | '<nome>' precisa de algo depois dele | A instrução precisa de um operando e está sem nenhum. Escreva ele, ou compile o código-fonte de novo. |
| `A4005` | '<nome>' não aceita nada depois dele | A instrução tem um operando que ela não aceita. Apague ele. |
| `A4006` | '<texto>' não é o que '<nome>' espera | O operando não serve para essa instrução ou diretiva, como uma palavra no lugar de um número inteiro. |
| `A4007` | '<nome>' não é uma linha que este formato tenha | A linha começa com ponto, mas não é nenhuma das que o formato tem. Confira se está escrita certo. |
| `A4008` | uma instrução precisa estar dentro de um método | Tem uma instrução fora de qualquer método. Coloque ela embaixo de uma linha .method. |
| `A4009` | '<nome>' precisa estar dentro de um tipo | A diretiva está fora de qualquer tipo, ou é uma das que ficam dentro de um método e está fora dele. Coloque ela embaixo da linha .class ou .method dela. |
| `A4010` | nada neste método está rotulado como '<nome>' | Um salto vai para um rótulo que o método não tem. Confira se está escrito certo, ou coloque o rótulo. |
| `A4012` | esta listagem é a versão <versão> do assembly e este runtime lê a versão <versão> em diante: compile o código-fonte novamente | A listagem foi gravada por uma versão antiga do mod. Compile o código-fonte de novo. |
| `A4016` | este método não tem linha de slots, então não tem corpo | O método não diz quantos lugares tem. Compile o código-fonte de novo. |
| `A4017` | o lugar <lugar> não existe: este método tem <quantidade> | A instrução usa um lugar que o método não tem. Os lugares são contados a partir de 0, então, com 3 deles, o último é o 2. |
| `A4018` | '<nome>' rotula mais de uma linha deste método | Duas linhas do mesmo método têm o mesmo rótulo. Deixe um rótulo para cada linha. |
| `A4019` | '<nome>' veio na versão <versão> do formato, e esta listagem está escrita na versão <versão> | A listagem tem uma instrução ou uma linha de um formato mais novo que o da linha de versão dela. Compile o código-fonte de novo, que ele grava a versão certa. |

Mesmo com o texto todo certo, a listagem ainda pode chamar algo que a máquina não tem, ou ter sido compilada para outra máquina. Aí os códigos são estes:

Table: Erros do programa e da máquina

| Código | Mensagem | O que quer dizer e como corrigir |
| --- | --- | --- |
| `A4013` | nada responde por '<nome>' | Uma chamada, um objeto novo ou um campo usa um nome que a máquina não tem. Confira se está escrito certo. Se ninguém editou a listagem, foi outra versão do mod que gravou ela, então compile o código-fonte de novo. |
| `A4014` | '<nome>' pode ser lido mas não escrito | O programa escreve em uma propriedade que só dá para ler. Leia o valor dela, sem escrever nela. |
| `A4015` | compilado para <conjunto de instruções>; esta máquina é <conjunto de instruções> | O programa foi compilado para outra linha de processadores, ou para um mais novo que o deste computador. Compile de novo neste computador, ou para o conjunto de instruções dele. |

O A4015 é diferente dos outros: a listagem está certa, e a máquina é que não é a dela. Para um programa só rodar em vários tipos de computador, faça um build universal, que leva uma listagem para cada um ([](jsc:sigma_compile)). E os nomes de que o A4013 fala são os que estão descritos [na biblioteca](jsc:sigma_library).

## Se algo der errado

> [!PROBLEM] Aparece o erro A4001, de linha de versão que falta.
> Uma listagem editada à mão pode ter perdido a linha de versão. Compile o código-fonte de novo.

> [!PROBLEM] Aparece o erro A4002, de listagem mais nova do que o runtime lê.
> Ela veio de uma versão do mod mais nova. Compile o código-fonte de novo neste computador.

> [!PROBLEM] Aparece o erro A4012, de listagem mais antiga do que o runtime lê.
> Ela veio de uma versão antiga do mod. Compile o código-fonte de novo neste computador.

> [!PROBLEM] Aparece o erro A4015, dizendo que o programa foi compilado para outro conjunto de instruções.
> Compile o programa para o conjunto de instruções desta máquina, ou rode ele em uma que tenha o dele. Para saber qual é, passe o mouse no processador do computador: a descrição dele diz ([](jsc:processors)).

> [!SEE] jsc:sigma_runtime_stops
