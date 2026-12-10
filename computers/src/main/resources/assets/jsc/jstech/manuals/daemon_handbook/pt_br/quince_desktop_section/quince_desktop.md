---
section: quince_desktop_section
order: 357
---
# A barra de menus, o Seeker e o Dock

Todo sistema da Quince inicia na sua área de trabalho. No alto fica a barra de menus: o menu da fruta à esquerda, depois Arquivo, Editar e Visualizar. O menu da fruta abre Sobre Este Computador. Nos sistemas clássicos ele também guarda alguns programas, e o menu Especial guarda Esvaziar Lixo, Apagar Disco, Definir Inicialização, Reiniciar e Desligar. Apagar Disco lista os volumes que o sistema lê e pergunta antes de apagar o que você escolher, formatando-o de novo no seu próprio sistema de arquivos; o disco de inicialização aparece na lista, e nunca é escolhido. Definir Inicialização lista os volumes com um sistema, e a máquina inicia pelo que você escolher na próxima vez que ligar. A partir do Quince OS X o menu da fruta guarda Preferências do Sistema, Forçar Encerrar, Reiniciar e Desligar, e os menus Ir e Janela entram na barra.

> [!DEFINE] Barra de menus
> A barra no alto da área de trabalho da Quince, com o menu da fruta à esquerda.

Os discos e o Lixo ficam na área de trabalho. Dê um clique duplo num disco para abri-lo no Seeker, o navegador de arquivos da Quince. Arraste um arquivo para o Lixo para jogá-lo fora; esvaziar o Lixo apaga-o de vez.

> [!DEFINE] Seeker
> O navegador de arquivos da Quince, onde se abrem os discos, as pastas e os arquivos.

A partir do Quince OS X há também o Dock, ao longo da parte de baixo da tela. Ele guarda os programas que você mais abre e todo programa aberto; clique num para abri-lo ou trazê-lo para a frente.

> [!DEFINE] Dock
> A fileira de programas ao longo da parte de baixo da tela, a partir do Quince OS X.

```drawing jsc:desktop 97 O quinceOS: a barra de menus, a mesa e o Dock.
{"system":"jsc:quinceos"}
```

## O Seeker em cada sistema

Cada sistema desenha o Seeker como o seu tempo o desenhava, e dá à janela dele o título da pasta em que está. Na raiz do disco o título é Quince HD, que é como um sistema da Quince chama o disco de inicialização até você dar um nome a ele. O Seeker abre nos seus ícones. Como o de verdade, ele deixa fora de vista as pastas Unix, Volumes e a Pasta da Área de Trabalho na raiz do disco.

Table: O Seeker em cada sistema

| Sistema | O que mostra |
| --- | --- |
| Quince System | Sob o título ele conta os itens, e diz quanto há no disco e quanto está livre. |
| Quince OS 9 | Sobre a lista ele diz os itens e o espaço que sobra. |
| A partir do Quince OS X | Voltar, avançar e as visões sobre uma barra lateral de dispositivos e locais, com os itens e o espaço que sobra ao longo do pé. As visões dele são ícones, lista e colunas, e um menu de ações oferece uma nova pasta, Abrir, Obter Informações e Mover para o Lixo. |

Os discos ficam na área de trabalho com os seus nomes inteiros. Uma janela tem barras de rolagem e, no pé, uma caixa de crescimento que você arrasta para mudar o tamanho dela. Na visão de lista, um triângulo antes de uma pasta a abre no lugar e mostra o que há nela. Na visão de colunas do Quince OS X, a pasta que você abriu e as duas acima dela ficam lado a lado.

## Tamanho, ponteiros e o Dock

As áreas de trabalho dos sistemas da Quince são desenhadas no tamanho cheio, o tamanho para o qual os sistemas delas foram projetados, enquanto todos os outros sistemas ficam em três quartos. A configuração Tela muda um ou o outro.

O ponteiro é uma seta, preta com a borda branca. Sobre um texto em que você pode digitar ele vira um cursor em I, e sobre um link vira uma mão que aponta. O Quince OS X e o quinceOS acrescentam uma mão aberta sobre o que pode ser arrastado, e uma mão fechada enquanto você o arrasta.

No Quince OS X e no quinceOS, uma janela que você minimiza se despeja no seu lugar no Dock, pé primeiro, e sai de volta do mesmo jeito. Uma janela abre um pouco menor enquanto fica nítida, e fecha encolhendo um pouco enquanto some. Um programa que está iniciando salta no Dock até a janela dele aparecer.

Table: Como cada programa se chama

| Programa | Sistemas clássicos | A partir do Quince OS X |
| --- | --- | --- |
| Arquivos | Seeker | Seeker |
| Editor | TextPad | TextPad |
| Configurações | Painéis de Controle | Preferências do Sistema |
| Ajuda | Central de Ajuda | Visualizador de Ajuda |
| Prompt de Comando | Nenhum | Terminal |
| Monitor do Sistema | Nenhum | Monitor de Atividade |

> [!SEE] jsc:quince_systems, jsc:desktops
