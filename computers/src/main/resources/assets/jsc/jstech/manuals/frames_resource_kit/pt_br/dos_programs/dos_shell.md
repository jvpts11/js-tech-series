---
section: dos_programs
order: 206
---
# O DOSSHELL e as teclas dele

O MC-DOS Shell é um programa de menus para mexer nos arquivos do sistema. Você vê as pastas e os arquivos, copia, move, apaga e abre programas só com as teclas, sem ter que digitar cada comando. Por baixo, cada ação do menu Arquivo roda um comando do próprio MC-DOS.

Ele já vem com o MC-DOS, então não tem nada para instalar: digite dosshell no prompt e ele abre. Só existe no MC-DOS, ocupa a tela inteira e começa na raiz do C:. Para usar, você deve:

1. Digitar dosshell no prompt e apertar [[Enter]].
2. Apertar [[Tab]] para ir de uma área a outra, e as setas para andar dentro de cada uma.
3. Apertar [[Enter]] num programa para abrir ele como tarefa.
4. Segurar [[Alt]] e apertar [[Tab]] para escolher a próxima tarefa, e soltar o [[Alt]] para ir até ela.
5. Apertar [[F3]] para sair do shell, quando não houver mais tarefas na lista.

A {{table}} mostra as áreas da tela:

Table: As áreas da tela

| Área | O que mostra |
| --- | --- |
| Unidades | As unidades da máquina, no alto. As setas para os lados trocam de unidade. |
| Árvore de Diretórios | As pastas da unidade em que você está. |
| Os arquivos, sob o caminho da pasta | Os arquivos da pasta escolhida, cada um com o tamanho e a data. |
| Principal | Os programas que dá para abrir, em grupos. |
| Lista de Tarefas Ativas | As tarefas que você abriu. Aparece enquanto o Alternador de Tarefas está ligado. |

A tela pode ser arrumada de três jeitos, no menu Exibir:

Table: Os jeitos de ver

| Opção | O que mostra |
| --- | --- |
| Listas de Programas/Arquivos | A árvore e os arquivos em cima, os programas e as tarefas embaixo. É assim que o shell abre. |
| Lista Única de Arquivos | A árvore e a lista de arquivos, até o fim da tela. |
| Lista de Programas | Só os programas e as tarefas. |

Alguns itens dos menus ficam cinza, como Listas Duplas de Arquivos, Todos os Arquivos, Cores... e Selecionar Entre Diretórios. O shell não tem essas funções, e quando você para num deles a linha de baixo diz "Não disponível nesta máquina."

A lista de programas começa num grupo chamado Principal. Nele ficam o Prompt de Comando, que abre um prompt como tarefa, e o Sigma, se você instalou. Também ficam ali os grupos [Programas] e [Utilitários de Disco]. O [Programas] lista tudo o que você instalou, menos o Prompt de Comando. O [[Escape]] sai de um grupo.

O prompt aberto pelo shell também é uma tarefa: digite exit nele para encerrar. Já um programa avisa quando termina, com "Pressione qualquer tecla para voltar ao MC-DOS Shell."

A {{table}} mostra as teclas do shell. As letras dos menus são as dos nomes em inglês, então o menu Arquivo abre com F, de File:

Table: Teclas do shell

| Tecla | O que faz |
| --- | --- |
| `Tab` | Vai para a próxima área. Com Shift, volta. |
| `Setas` | Andam dentro de uma área. |
| `Page Up` | Sobe uma página da lista. |
| `Page Down` | Desce uma página da lista. |
| `Home` | Vai para o primeiro item. |
| `End` | Vai para o último item. |
| `Uma letra` | Vai para o próximo nome que começa com ela. |
| `Enter` | Abre o item escolhido, ou inicia um programa como tarefa. |
| `F10` | Abre o menu Arquivo. |
| `Alt+F` | Abre o menu Arquivo. |
| `Alt+O` | Abre o menu Opções. |
| `Alt+V` | Abre o menu Exibir. |
| `Alt+T` | Abre o menu Árvore. |
| `Alt+H` | Abre o menu Ajuda. |
| `F3` | Sai do shell, desde que não haja tarefa na lista. |
| `Alt+F4` | Sai do shell, igual ao F3. |
| `F5` | Lê o disco de novo. |
| `Shift+F5` | Desenha a tela de novo. |
| `F7` | Move o arquivo escolhido. |
| `F8` | Copia o arquivo escolhido. |
| `F9` | Mostra o conteúdo do arquivo escolhido. O Escape fecha. |
| `Shift+F9` | Abre um Prompt de Comando como tarefa. |
| `Del` | Exclui o arquivo escolhido, ou a pasta vazia escolhida na árvore. |
| `Alt+Tab` | Vai para a próxima tarefa. Shift+Alt+Tab volta. |
| `Escape` | Sai de um grupo da lista de programas, ou fecha um menu. |
| `+` | Na árvore: mostra as pastas dentro da pasta escolhida. |
| `*` | Na árvore: mostra todas as pastas abaixo da pasta escolhida. |
| `-` | Na árvore: recolhe as pastas abaixo da pasta escolhida. |

O menu Arquivo age sobre o programa ou o arquivo que você escolheu:

Table: O menu Arquivo

| Item | Tecla | O que faz |
| --- | --- | --- |
| Abrir | `Enter` | Inicia um programa, ou abre a pasta escolhida. |
| Executar..., com uma linha de comando | nenhuma | Roda o que você digitar, como uma tarefa própria. |
| Imprimir | nenhuma | Manda o arquivo para uma impressora, como o PRINT. |
| Procurar..., com um nome | nenhuma | Acha arquivos pelo nome no disco inteiro. |
| Exibir Conteúdo do Arquivo | `F9` | Mostra o arquivo, como o TYPE. |
| Mover..., com os nomes de origem e destino | `F7` | Move um arquivo, como o MOVE. |
| Copiar..., com os nomes de origem e destino | `F8` | Copia um arquivo, como o COPY. |
| Excluir..., com uma pergunta se a Confirmação estiver ligada | `Del` | Apaga o arquivo, como o DEL, ou a pasta, como o RMDIR. |
| Renomear..., com o novo nome | nenhuma | Troca o nome do arquivo, como o REN. |
| Criar Diretório..., com a pasta de cima e um nome | nenhuma | Cria uma pasta, como o MKDIR. |
| Sair | `Alt+F4` | Sai do shell e volta para o prompt. |

No menu Opções, Confirmação... diz se o shell pergunta antes de excluir, e Opções de Exibição de Arquivos... escolhe quais arquivos aparecem, por um padrão de nome, e se eles vêm em ordem de nome, extensão, data ou tamanho. Mostrar Informações... abre os dados do arquivo escolhido, da pasta e do disco. Já Ativar Alternador de Tarefas guarda cada programa que você abre como tarefa, para você trocar entre eles. Ele começa ligado, e não dá para desligar enquanto houver tarefa na lista.

Em Utilitários de Disco só há o Formatar. O campo da janela dele vem com "a:", que é o primeiro drive de disquete. Deixe assim para um disquete, ou escreva outra unidade no lugar, e acrescente /y, como em a: /y. Sem o /y ele só mostra o aviso e não apaga nada.

> [!WARNING]
> Com /y, o Formatar apaga tudo o que está na unidade na hora, sem perguntar de novo ([](jsc:format_a_drive)).

O Imprimir fica cinza até você escolher um arquivo e ter uma impressora ligada ao computador ([](jsc:printers)).

A linha de baixo mostra as teclas principais: F10=Ações, Shift+F9=Prompt de Comando e, com o Alternador de Tarefas ligado, Alt+Tab=Próxima Tarefa.

> [!DEFINE] MC-DOS Shell
> O programa de menus do MC-DOS para arquivos e programas. Abre com o comando dosshell.

> [!DEFINE] tarefa
> Um programa ou um Prompt de Comando que roda a partir do shell e fica na Lista de Tarefas Ativas.

```command
id: jsc:command/mc_dos/dosshell
```

## Se algo der errado

> [!PROBLEM] Apertar Enter num arquivo não faz nada.
> O shell só abre arquivos terminados em .EXE, .COM e .BAT. Para ler um arquivo de texto, aperte [[F9]].

> [!PROBLEM] Você aperta Enter no arquivo .EXE de um programa instalado, e a tarefa diz "comando não encontrado".
> Pela lista de arquivos o shell só roda arquivos em lote e programas que você compilou. Programa instalado se abre pelo grupo [Programas].

> [!PROBLEM] A tela diz "Não é possível sair do MC-DOS Shell com programas na Lista de Tarefas Ativas; encerre esses programas primeiro."
> Vá até cada tarefa da Lista de Tarefas Ativas e encerre ela. Um prompt se encerra com exit. Depois aperte [[F3]].

> [!PROBLEM] A tela diz "Nenhum arquivo corresponde à especificação."
> A pasta está vazia, ou o padrão em Opções de Exibição de Arquivos... não serve para nenhum arquivo dela. Troque o padrão por \*.\* para ver todos.

> [!PROBLEM] A tela diz "A unidade não está pronta."
> A unidade está sem disco. Coloque um nela, ou escolha outra unidade.

> [!PROBLEM] Um item do menu está cinza, e a linha de baixo diz "Não disponível nesta máquina."
> O shell não tem essa função. Faça a mesma coisa pelos comandos do prompt.

> [!SEE] jsc:dos_msd, jsc:dos_help
