---
section: shell_commands
order: 252
---
# Lendo e ordenando texto

As ferramentas de texto leem as linhas de um arquivo, ou as linhas que um pipe traz ([](jsc:pipes_and_variables)). Elas separam algumas, contam, colocam em ordem ou mostram uma tela de cada vez. Use quando a resposta é maior do que a sua tela: um log, uma listagem da rede, um arquivo de configurações. Todo sistema Unix já vem com elas, sem instalar nada.

A {{table}} mostra qual usar em cada caso.

Table: Qual ferramenta usar

| Você quer | Digite |
| --- | --- |
| As linhas de um arquivo que falam de wood | `grep wood notes.txt` |
| Quantos arquivos há nesta pasta | `ls -l \| wc -l` |
| As 5 primeiras linhas de um arquivo, ou as 5 últimas | `head -n 5 notes.txt`, `tail -n 5 notes.txt` |
| As linhas em ordem, cada uma só uma vez | `sort -u notes.txt` |
| Ler o arquivo inteiro com calma | `less notes.txt` |
| Trocar todo oak de um arquivo por spruce | `sed 's/oak/spruce/g' notes.txt` |
| Os arquivos desta pasta que falam de wood | `grep -l wood *` |

Uma linha é o texto entre duas quebras de linha. O head e o tail pegam 10 linhas quando você não diz quantas.

> [!DEFINE] Paginador
> Um programa que mostra uma tela de texto de cada vez, para dar para ler um arquivo comprido.

```command
id: jsc:command/linux/grep
```

```command
id: jsc:command/linux/wc
```

```command
id: jsc:command/linux/head
```

```command
id: jsc:command/linux/tail
```

```command
id: jsc:command/linux/sort
```

## Procurando por um padrão

O que você dá ao grep é um padrão: quase toda letra vale por ela mesma, e alguns sinais valem por outra coisa. A {{table}} mostra quais. Coloque entre aspas um padrão que tenha sinais, para o shell não mexer nele.

Table: Os sinais de um padrão

| Sinal | O que ele vale |
| --- | --- |
| `.` | Um caractere qualquer. |
| `*` | O que vem antes dele, quantas vezes for, ou nenhuma. |
| `^` e `$` | O começo e o fim da linha. |
| `[abc]` | Uma das letras de dentro. [a-z] é qualquer letra minúscula, e [^a-z], qualquer outro caractere. |
| `\` | Tira o sentido do sinal que vem depois, então \. é um ponto de verdade. |

Com -E existem mais: + para uma vez ou mais, ? para uma vez ou nenhuma, e uma barra em pé entre duas opções, como em grep -E "oak|birch" notes.txt. Com -F, todo sinal vira uma letra comum.

## Mudando linhas com o sed

O sed lê um texto linha por linha, faz com cada uma o que você mandar e mostra o resultado. O arquivo fica como estava, a não ser que você use -i, que grava ele de novo.

A {{table}} mostra o que dá para mandar.

Table: O que o sed faz com uma linha

| Você digita | O que acontece |
| --- | --- |
| `s/oak/spruce/` | Troca por spruce o primeiro oak de cada linha. Com um g no fim, troca todos. |
| `3d` | Joga fora a linha 3. |
| `/oak/d` | Joga fora toda linha que tem oak. |
| `2,4p` com -n | Mostra as linhas 2 a 4 e mais nada. |
| `$a the end` | Coloca uma linha depois da última. |

Escreva isso entre aspas simples: sed -n '2,4p' notes.txt.

```command
id: jsc:command/linux/sed
```

## As teclas do less

O less mostra um arquivo página por página. Ele toma o terminal inteiro até você apertar q, e a linha do rodapé diz em que linha você está. A {{table}} mostra as teclas para andar pelo arquivo.

Table: As teclas do less

| Tecla | O que faz |
| --- | --- |
| `Espaço, Page Down` | Mostra a próxima página. |
| `b, Page Up` | Mostra a página anterior. |
| `Setas, j, k` | Andam uma linha de cada vez. |
| `g, G` | Vão para o começo e para o fim do arquivo. |
| `/` | Procura daqui para baixo o que você digitar em seguida. Aperte Enter para começar. |
| `n` | Vai para o próximo lugar em que o texto aparece. |
| `q` | Sai do less e devolve o prompt. |

```command
id: jsc:command/linux/less
```

## Se algo der errado

> [!PROBLEM] O grep não mostra linha nenhuma.
> Confira a escrita, e use -i para ele deixar de ligar para maiúsculas e minúsculas. Um ponto, um asterisco ou um colchete no que você digitou é um sinal do padrão: com -F ele procura exatamente aquelas letras.

> [!PROBLEM] O sed diz "não dá para ler o script".
> Um s precisa das três barras, como em s/oak/spruce/. Quando as palavras têm uma barra dentro, use outro sinal no lugar das três, como em s,home/a,home/b,.

> [!PROBLEM] O grep não acha nada na resposta de outro comando, e a palavra está ali na tela.
> O pipe leva o que o comando diz em inglês, seja qual for o idioma do seu jogo. Procure pela palavra em inglês.

> [!PROBLEM] O less diz "arquivo inexistente".
> Saia com q, confira o nome com ls e abra de novo.

> [!PROBLEM] O less diz que toma o terminal inteiro, então não pode ser encadeado com pipe nem redirecionado.
> Dê ao less um arquivo e mais nada. Para ler só algumas linhas, separe elas com o grep num arquivo, como em grep wood notes.txt > wood.txt, e abra esse arquivo com o less.

> [!PROBLEM] Você passa um comando para o less com um pipe, e ele mostra tudo de uma vez.
> O less só pagina arquivos. Mande a resposta para um arquivo com >, e abra ele com o less.

> [!SEE] jsc:file_commands, jsc:pipes_and_variables
