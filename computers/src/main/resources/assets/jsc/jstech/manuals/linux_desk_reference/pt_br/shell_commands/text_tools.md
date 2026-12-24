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
> Ele procura exatamente o que você digitou, então confira a escrita. Com -i ele deixa de ligar para maiúsculas e minúsculas.

> [!PROBLEM] O grep não acha nada na resposta de outro comando, e a palavra está ali na tela.
> O pipe leva o que o comando diz em inglês, seja qual for o idioma do seu jogo. Procure pela palavra em inglês.

> [!PROBLEM] O less diz "arquivo inexistente".
> Saia com q, confira o nome com ls e abra de novo.

> [!PROBLEM] O less diz que toma o terminal inteiro, então não pode ser encadeado com pipe nem redirecionado.
> Dê ao less um arquivo e mais nada. Para ler só algumas linhas, separe elas com o grep num arquivo, como em grep wood notes.txt > wood.txt, e abra esse arquivo com o less.

> [!PROBLEM] Você passa um comando para o less com um pipe, e ele mostra tudo de uma vez.
> O less só pagina arquivos. Mande a resposta para um arquivo com >, e abra ele com o less.

> [!SEE] jsc:file_commands, jsc:pipes_and_variables
