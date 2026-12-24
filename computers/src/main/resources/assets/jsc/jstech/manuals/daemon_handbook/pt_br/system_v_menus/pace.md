---
section: system_v_menus
order: 352
---
# PACE, os menus em quadros

O PACE é o sistema de menus do UNIX System V, e só ele tem. Com o PACE você abre os seus arquivos, inicia os seus programas e dá uma olhada na máquina escolhendo em menus, sem saber os comandos. Ele abre um quadro de menus na tela, e cada escolha abre outro quadro por cima do anterior. O nome vem de Panelled Access Command Environment.

> [!DEFINE] Quadro
> Uma janela de menus do PACE. Cada quadro novo abre por cima do último, e você passa de um para o outro com as teclas.

Ele já vem com o sistema, então não precisa instalar nada. Digite pace para abrir. O PACE toma o terminal inteiro, e o primeiro quadro é o principal, com o título PACE. Para sair, escolha Sair do PACE, ou aperte [[F5]] no último quadro, e o terminal volta.

A {{table}} mostra o quadro principal.

Table: O quadro principal

| Escolha | O que abre |
| --- | --- |
| Escritório de player | O Escritório: o Arquivo, o Cesto de Lixo, Outros Usuários e Preferências. |
| Programas | Os programas instalados. ENTRAR roda um deles. |
| Administração do Sistema | Informações da Máquina, Sistemas de Arquivos e Instalação de Software. |
| Sistema UNIX | Um shell só para ele. Digite exit ali para voltar ao PACE. |
| Sair do PACE | Sai do PACE e devolve o terminal. |

A {{table}} mostra as teclas. A linha de baixo da tela diz o que cada tecla de função faz.

Table: As teclas no PACE

| Tecla | O que faz |
| --- | --- |
| Cima, Baixo, Home, End, Page Up e Page Down | Andam pelo quadro. |
| Enter ou F2 | ENTRAR: abre o item. |
| F1 | AJUDA: abre um quadro de ajuda. |
| F3 | ANT-QDR: vai para o quadro anterior. |
| F4 | PROX-QDR: vai para o próximo quadro. |
| F5 ou Esc | CANCELAR: fecha o quadro de cima. No último quadro, sai do PACE. |
| F6 | MENU-CMD: abre o menu de comandos. |
| Uma letra | Vai para o próximo item que começa com ela. |

Um clique do mouse traz o quadro para a frente e escolhe o item. Outro clique no mesmo item abre ele.

## Abrindo um arquivo pelo PACE

1. Digite pace e aperte [[Enter]].
2. Escolha Escritório de player e aperte [[Enter]].
3. Escolha Arquivo e aperte [[Enter]]. Ele abre a sua pasta pessoal, a /usr/player.
4. Vá até um arquivo com as setas e aperte [[Enter]]. Ele abre no vi ([](jsc:vi)).
5. Saia do vi com :wq para guardar o que mudou, ou com :q! para deixar como estava. Quando o PACE disser "Pressione ENTER para voltar ao PACE.", aperte [[Enter]].

## O Escritório

O item Arquivo é a sua pasta pessoal. O Cesto de Lixo é a pasta WASTEBASKET dentro dela, e mostra "(vazio)" até você colocar alguma coisa ali: o rm apaga o arquivo de vez, e não manda nada para o Cesto. Outros Usuários lista as pastas que estão em /usr, menos bin, lib e player, e diz "(nenhum outro usuário)" quando não tem nenhuma. Preferências fica apagado, porque não tem nada para definir.

## Vendo uma pasta

O título do quadro de uma pasta é o nome e o caminho dela. O quadro lista o que tem dentro, com o tipo de cada coisa ao lado. Uma listagem Sigma é um programa na linguagem Sigma, que [](jsc:sigma_two_languages) explica.

A {{table}} mostra o que ENTRAR faz com cada tipo.

Table: O que ENTRAR faz com cada tipo de item

| Tipo | O que ENTRAR faz |
| --- | --- |
| Diretório | Abre a pasta. |
| Listagem Sigma, um arquivo que termina em .sg | Abre o arquivo no vi. |
| Listagem Sigma#, um arquivo que termina em .sgs | Abre o arquivo no vi. |
| Executável, um arquivo em /usr/bin ou /bin | Roda, se for um programa que você mesmo compilou. Os instalados você inicia em Programas. |
| Arquivo comum | Abre o arquivo no vi. |

O [[F6]] abre o menu de comandos, menos numa listagem Sigma, em que ele passa o arquivo para o comando sigma. Os itens do menu são cancelar, sair, ajuda, quadro-seg, quadro-ant, atualizar, executar e sistema-unix. O atualizar lê a pasta de novo, e você precisa dele quando um arquivo mudou depois que o quadro abriu.

O executar abre uma linha de comando. Digite um comando do UNIX, aperte [[Enter]] e leia o que ele mostra. O [[Esc]] ou o [[F5]] cancela a linha. Quando o comando termina, o PACE diz "Pressione ENTER para voltar ao PACE."

## Administração do Sistema

Os três itens rodam comandos que você também poderia digitar no prompt, e mostram a resposta deles.

Table: O que cada item roda

| Item | Comando que ele roda |
| --- | --- |
| Informações da Máquina | `uname -a` |
| Sistemas de Arquivos | `df` |
| Instalação de Software | `installpkg` |

A Instalação de Software instala o programa da mídia que está na unidade ([](jsc:installpkg)). Se você instalar um programa com o PACE aberto, ele só aparece em Programas na próxima vez que você abrir o PACE.

```command
id: jsc:command/unix/pace
```

## Se algo der errado

> [!PROBLEM] Preferências está apagado.
> É sempre assim: a linha embaixo dos quadros diz "Nada para definir nesta máquina."

> [!PROBLEM] O quadro Outros Usuários diz "(nenhum outro usuário)".
> Ninguém mais tem uma pasta em /usr neste computador. A sua está no item Arquivo.

> [!PROBLEM] ENTRAR num programa de /usr/bin diz que ele não foi encontrado.
> Inicie ele pelo quadro Programas, ou digite o nome dele no shell do Sistema UNIX.

> [!PROBLEM] Você quer rodar uma listagem Sigma, e ENTRAR abre ela no vi.
> Uma listagem precisa ser compilada antes de rodar. Escolha Sistema UNIX e compile ela ali com o scc ([](jsc:sigma_c_programs)).

> [!SEE] jsc:installpkg, jsc:vi, jsc:cde_on_system_v
