---
section: shell_basics
order: 250
---
# Pipes, redirecionamento, jobs em segundo plano, variáveis, curingas e Tab

Alguns sinais pequenos mudam o que um comando lê, para onde vai a resposta dele e quando ele roda. Com eles você junta comandos simples num que faz o que nenhum faz sozinho: interac list | grep oak, por exemplo, mostra só as linhas que falam de carvalho. Eles funcionam igual em todos os sistemas Unix.

## Pipes e redirecionamento

O pipe, que se escreve com uma barra em pé, pega o que o comando da esquerda mostrou e entrega para o da direita. Os dois passam a trabalhar como um só, e dá para juntar quantos você quiser. A barra não precisa de espaço em volta.

Já uma seta manda a resposta para um arquivo no lugar da tela, ou lê um arquivo como se você tivesse digitado ele. Por exemplo, ls -l > list.txt guarda a listagem no list.txt, e cat list.txt mostra ela.

A {{table}} mostra os operadores.

Table: Os operadores

| Operador | O que faz |
| --- | --- |
| `\|` | Manda a resposta do comando da esquerda para o da direita. |
| `>` | Grava a resposta num arquivo, no lugar do que ele tinha. |
| `>>` | Acrescenta a resposta no fim de um arquivo. |
| `<` | Lê um arquivo como entrada do comando. |
| `&` | Roda em segundo plano o comando que vem antes dele. |

Também existem sinais que vão entre comandos inteiros, para rodar um depois do outro, e uma seta para aquilo de que um comando reclama ([](jsc:command_lines)).

O nome do arquivo pode vir grudado na seta, como em >notes.txt, ou separado, como em > notes.txt. Numa linha com pipes, só o primeiro comando pode ler de um arquivo, e só o último pode gravar em um. Entre aspas, um operador vira texto comum, então echo "a > b" mostra isso mesmo.

Um pipe leva no máximo 4.096 linhas de um comando para o outro.

Alguns comandos tomam o terminal inteiro, por isso não aceitam pipe nem seta: os editores, o less com um arquivo, o info, o fetch, o interac sozinho e o man quando abre uma página dos manuais. O iql é um caso à parte: ele lê o resto da linha como a instrução dele, então um > ali compara dois valores e não grava arquivo nenhum.

> [!DEFINE] Pipe
> Uma ligação que entrega o que um comando mostrou para o próximo comando ler.

> [!DEFINE] Redirecionamento
> Mandar a resposta de um comando para um arquivo com as setas > e >>, ou fazer ele ler de um arquivo com <.

## Jobs em segundo plano

Coloque um & depois de um comando, separado da palavra anterior, e ele roda em segundo plano. O shell responde com o número do job, como [1], e devolve o prompt na hora.

O que um job mostra não aparece na tela. Então, se você quer ler depois, mande para um arquivo: ls -l > list.txt &. Se ele fizer uma pergunta, a resposta é a padrão. Para ver as linhas que ainda esperam a vez, digite jobs ([](jsc:processes_and_jobs)).

> [!DEFINE] Job
> Um comando que você iniciou com o & e deixou rodando em segundo plano. Ele tem um número, que serve para listar ou parar ele.

Cada job da lista ocupa 1 MB da memória da máquina. Quando não há mais espaço, o shell recusa o próximo.

## Variáveis

Uma variável é um nome que vale por um texto, para quando você digitaria a mesma coisa toda hora. Você dá o valor com NOME=valor numa linha só para isso, e usa com um cifrão: $NOME, ou ${NOME} quando há letras logo em seguida.

1. Digite BASE=/home/player/work para dar um valor ao nome BASE.
2. Digite echo $BASE para ler ele de volta.
3. Digite cd $BASE para ir até lá.

> [!DEFINE] Variável
> Um nome que vale por um texto, como USER para o nome de quem está usando.

O nome só pode ter letras, números e sublinhados, e não começa com número; maiúsculas e minúsculas nele são a mesma coisa. Um valor com espaços vai entre aspas, e pode ter até 1.024 caracteres. O comando export também dá valor a um nome, set sozinho lista os que você criou, e unset esquece um.

A {{table}} mostra os nomes que a máquina já conhece, sem você criar.

Table: Os nomes que a máquina conhece

| Nome | Valor |
| --- | --- |
| `HOSTNAME` | O hostname do computador. |
| `USER` | O nome de quem está usando, que é sempre player. |
| `HOME` | A sua pasta pessoal. Um til no começo de um caminho vale por ela também, como em cd ~/work. |
| `PWD` | A pasta em que você está. |
| `OS` | O sistema: Linux, FreeBSD, UNIX e por aí vai. |
| `PATH` | As pastas em que o UNIX System V procura um programa. Nos outros, fica vazia até você dar um valor. |
| `?` | O número com que o último comando terminou ([](jsc:command_lines)). |

A variável é do computador, e não da janela: ela vale em qualquer terminal dele, e continua lá depois de reiniciar.

## Curingas

O asterisco vale por qualquer texto num nome de arquivo, e a interrogação, por um caractere só. Antes de rodar o comando, o shell troca a palavra pelos nomes dos arquivos que combinam com ela: cat *.txt mostra todos os arquivos que terminam em .txt, um depois do outro, e echo *.txt mostra só os nomes.

Uma palavra que não combina com nada fica como você digitou. O rm, o cp e o mv aceitam quantos arquivos você indicar, então o asterisco também serve para eles: mv *.txt notes leva todos os arquivos de texto para a pasta notes. Antes de dar um asterisco ao rm, dê ele ao echo e veja quais arquivos seriam apagados.

> [!DEFINE] Curinga
> Um símbolo, como o asterisco, que vale por outro texto num nome. O shell troca ele pelos nomes que combinam.

Coloque a palavra entre aspas, como em "notes\*", e o shell deixa o asterisco como está. No MC-DOS e nos sistemas Frames, quem recebe o asterisco é o próprio comando.

## Tab

O [[Tab]] completa a palavra que você está digitando, seja um comando, um arquivo, uma pasta ou um dispositivo, e passa pelos nomes quando mais de um serve. A página do prompt explica como ([](jsc:shell_prompt)).

## O que não existe aqui

Se você já usou um Unix de verdade, vai sentir falta de algumas coisas. A tabela diz o que acontece com cada uma.

Table: O que não existe aqui

| Recurso | O que acontece |
| --- | --- |
| `$(command)` | Um comando não pode ficar no lugar da resposta dele. |
| `alias` | Não existe o comando alias, nem o histórico com !. A seta para cima traz as suas linhas de volta. |
| `find` | Não no Unix, porque find é um comando do DOS; para procurar nas linhas de um arquivo, use o grep. |
| `more` | Não no Unix, onde quem mostra um arquivo página por página é o less. |

## Se algo der errado

> [!PROBLEM] O shell diz "erro de sintaxe próximo ao token inesperado", seguido de um sinal ou de newline.
> Um pipe precisa de um comando de cada lado, e uma seta, de um nome de arquivo depois dela. E só o último comando da linha pode gravar num arquivo.

> [!PROBLEM] O shell diz que o comando toma o terminal inteiro, então não pode ser encadeado com pipe nem redirecionado.
> Rode o comando sozinho. Para ler uma resposta comprida, passe o comando que mostra ela para o grep ou o head, que deixam só as linhas que interessam, ou grave a resposta num arquivo e leia com o less.

> [!PROBLEM] O shell diz que a máquina não tem mais memória para outro job.
> Pare um job de que você não precisa mais com kill %1, em que 1 é o número dele na lista do jobs ([](jsc:processes_and_jobs)).

> [!PROBLEM] ls | wc -l mostra 1.
> O ls coloca todos os nomes numa linha só, a não ser que você use -l. Digite ls -l | wc -l, que conta uma linha para cada nome.

> [!PROBLEM] O shell diz que um nome tem letras, dígitos e sublinhados, e não começa com um dígito.
> Escolha um nome de variável só com esses caracteres, como BASE_2.

> [!SEE] jsc:command_lines, jsc:shell_prompt, jsc:processes_and_jobs
