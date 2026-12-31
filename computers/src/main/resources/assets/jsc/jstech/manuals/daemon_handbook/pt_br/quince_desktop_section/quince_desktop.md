---
section: quince_desktop_section
order: 357
---
# A barra de menus, o Seeker e o Dock

Todo sistema da Quince abre direto na área de trabalho, e você acha tudo em três lugares: a barra de menus em cima, os discos na área de trabalho e, a partir do Quince OS X, o Dock embaixo. A barra tem o menu da fruta na esquerda, e depois Arquivo, Editar e Visualizar. O menu da fruta abre Sobre Este Computador, que diz qual é a máquina e como a memória dela está sendo usada.

Nos sistemas clássicos, o menu da fruta também guarda alguns programas, e o menu Especial tem Esvaziar Lixo, Apagar Disco, Definir Inicialização, Reiniciar e Desligar. O Apagar Disco lista os volumes que o sistema lê, e pergunta antes de apagar o que você escolher, formatando ele no próprio sistema de arquivos. O disco de inicialização aparece na lista, mas não dá para escolher. O Definir Inicialização lista os volumes que têm um sistema, e a máquina liga pelo que você escolher da próxima vez.

A partir do Quince OS X, o menu da fruta tem Preferências do Sistema, Forçar Encerrar, Reiniciar e Desligar, e a barra ganha os menus Ir e Janela.

> [!DEFINE] Barra de menus
> A barra em cima da área de trabalho da Quince, com o menu da fruta na esquerda.

Os discos e o lixo ficam na área de trabalho. Dê um duplo clique num disco para abrir ele no Seeker, o navegador de arquivos da Quince. Para jogar um arquivo fora, arraste até o lixo. Esvaziar o lixo apaga de vez.

> [!DEFINE] Seeker
> O navegador de arquivos da Quince, onde você abre os discos, as pastas e os arquivos.

A partir do Quince OS X, embaixo da tela também tem o Dock, com os programas que você mais usa e todos os que estão abertos. Clique num deles para abrir ou trazer para a frente.

> [!DEFINE] Dock
> A fileira de programas embaixo da tela, a partir do Quince OS X.

Quando você sabe o nome do que quer, procure com o Limelight. Clique na lupa, na direita da barra de menus, ou aperte [[Ctrl]]+[[Espaço]], e digite. Ele acha programas, documentos e configurações enquanto você escreve, e faz contas como 12*64. As setas andam pela lista, e [[Enter]] abre o que estiver marcado.

> [!DEFINE] Limelight
> A busca do Quince OS X e do quinceOS, atrás da lupa da barra de menus.

```drawing jsc:desktop 97 O quinceOS: a barra de menus, a área de trabalho e o Dock.
{"system":"jsc:quinceos"}
```

## O Seeker em cada sistema

O Seeker tem a cara da época de cada sistema, e o título da janela é a pasta em que você está. Na raiz do disco, o título é Quince HD, que é como um sistema da Quince chama o disco de inicialização até você dar um nome. Ele abre mostrando ícones e, como o de verdade, esconde as pastas do Unix, a Volumes e a Desktop Folder na raiz do disco.

Table: O Seeker em cada sistema

| Sistema | O que ele mostra |
| --- | --- |
| Quince System | Embaixo do título, quantos itens tem na pasta, quanto o disco guarda e quanto está livre. |
| Quince OS 9 | Em cima da lista, os itens e o espaço que sobra. |
| A partir do Quince OS X | Voltar, avançar e os modos de exibição, com uma lateral dos dispositivos e locais, e embaixo os itens e o espaço que sobra. Os modos são ícones, lista e colunas, e um menu de ações oferece pasta nova, Abrir, Obter Informações e Mover para a lixeira. |

Os discos na área de trabalho mostram o nome inteiro. As janelas têm barras de rolagem e, no canto de baixo, uma caixinha que você arrasta para mudar o tamanho. No modo lista, o triângulo na frente de uma pasta abre ela ali mesmo. No modo colunas do Quince OS X, a pasta aberta e as duas de cima ficam lado a lado.

## Tamanho, ponteiros e Dock

As áreas de trabalho da Quince aparecem no tamanho inteiro, o mesmo em que foram desenhadas, enquanto as dos outros sistemas ficam em três quartos. Nas configurações de tela você muda isso em qualquer um.

O ponteiro é uma seta preta com borda branca. Em cima de um texto que dá para editar ele vira uma barra, e em cima de um link, uma mão apontando. O Quince OS X e o quinceOS ainda têm uma mão aberta em cima do que dá para arrastar, que se fecha enquanto você arrasta.

No Quince OS X e no quinceOS, uma janela minimizada escorre para o lugar dela no Dock, e volta do mesmo jeito. Ao abrir, a janela aparece um pouco menor e vai crescendo, e ao fechar ela encolhe enquanto some. Um programa que está abrindo fica pulando no Dock até a janela dele aparecer.

Table: Como cada programa se chama

| Programa | Sistemas clássicos | A partir do Quince OS X |
| --- | --- | --- |
| Arquivos | Seeker | Seeker |
| Editor | TextPad | TextPad |
| Configurações | Painéis de Controle | Preferências do Sistema |
| Ajuda | Central de Ajuda | Visualizador de Ajuda |
| Prompt de Comando | Não tem | Terminal |
| Monitor do Sistema | Não tem | Monitor de Atividade |
| Este Computador | Sobre Este Computador | Sobre Este Computador |
| Reprodutor de Mídia | QuinceTime Player | QuinceTime Player |
| A ferramenta de disco | Primeiros Socorros de Disco, no Quince OS 9 | Utilitário de Disco |

## O Console

> [!DEFINE] Console
> Um programa do Quince OS X e do quinceOS que mostra o que o sistema anotou sobre o computador: quando ele ligou, o que foi instalado e o que deu errado.

É ele que você abre quando o computador caiu e você quer saber por quê. Cada mensagem é uma linha, e a mais nova fica embaixo. A lista da esquerda tem Todas as Mensagens, Erros e Falhas e Desde que Iniciou. Digite uma palavra em Filtrar para ver só as mensagens que têm ela.

## Se algo der errado

> [!PROBLEM] Você procura um prompt num sistema clássico.
> Não tem. No Quince System e no Quince OS 9, tudo é feito com o mouse, fora as poucas teclas que toda área de trabalho tem ([](jsc:desktop_keys)).

> [!SEE] jsc:quince_systems, jsc:desktops, jsc:desktop_keys
