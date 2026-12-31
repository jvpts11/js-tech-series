---
section: desktop_apps
order: 80
icon: jsc:monitor
---
# Este Computador, Arquivos, o Editor e Configurações

Toda área de trabalho já vem com alguns programas, só que cada sistema dá o próprio nome a eles. Esta página fala de quatro: o Este Computador mostra a máquina e as unidades dela, o Arquivos mexe com os seus arquivos, o Editor escreve texto, e o Configurações muda o jeito como a área de trabalho e a máquina funcionam. A janela Rede tem uma página só dela ([](jsc:network_interactor)).

Você não precisa instalar nenhum. Se não achar um deles, procure pelo nome que a sua área de trabalho usa:

Table: Os quatro programas, com o nome em cada área de trabalho

| Área de trabalho | Este Computador | Arquivos | Editor | Configurações |
| --- | --- | --- | --- | --- |
| Frames 95 e XP | Meu computador | Arquivos | Editor | Configurações |
| Frames 7 | Computador | Arquivos | Editor | Painel de Controle |
| Frames 10 em diante | Este Computador | Explorador de Arquivos | Editor | Configurações |
| KDE Plasma | Centro de Informações | Dolphin | Kate | Configurações do Sistema |
| GNOME | Sobre | Arquivos | Editor de Texto | Configurações |
| Cinnamon | Informações do Sistema | Nemo | xed | Configurações do Sistema |
| CDE | não tem | Gerenciador de Arquivos | Editor de Texto | Gerenciador de Estilos |
| Quince OS X em diante | Sobre Este Computador | Seeker | TextPad | Preferências do Sistema |

## Este Computador

No Frames, Este Computador é a janela de arquivos aberta nas unidades do computador ([](jsc:this_pc)). Nas outras áreas de trabalho, ele é a página da própria máquina, com um nome próprio em cada uma. Em cima, um cartão mostra o nome do computador, o tipo, a era, o sistema e a rede. Embaixo ficam os dispositivos e unidades: cada disco com uma barra que mostra o quanto ele está cheio, e cada unidade ligada, com o que tem dentro dela. Se for um disco de instalação, aparece o nome do programa que ele instala, então é por aqui que você instala um programa a partir do disco ([](jsc:programs)).

A {{table}} mostra as partes do Este Computador.

Table: Partes do Este Computador

| Parte | O que faz |
| --- | --- |
| Cartão | Mostra o nome, o tipo, a era, o sistema e a rede do computador. |
| Dispositivos e unidades | Cada disco, e cada unidade ligada, com os botões Instalar, Abrir e Ejetar. |
| Hardware | As peças que estão no computador. |
| Programas | Os programas instalados, em uma grade. |

No KDE Plasma, no GNOME e no Cinnamon a página é mais simples e só mostra o sistema e o hardware; as unidades você vê no programa de arquivos. O CDE tem no lugar dela as [Informações da Estação de Trabalho](jsc:cde_workstation_info).

## Arquivos

É o programa em que você mexe com os seus arquivos. A barra de ferramentas tem os botões de voltar, avançar e subir. Do lado fica o caminho da pasta em que você está, e dá para clicar em cada parte dele, e depois uma caixa de pesquisa.

A árvore da esquerda tem os atalhos de acesso rápido e todos os volumes, cada um com a sua letra. Um disco removível tem também um botão para ejetar. No meio fica a lista de arquivos da pasta, com um ícone para cada tipo, que você ordena por nome, tipo ou tamanho.

A {{table}} mostra as partes do Arquivos.

Table: Partes do Arquivos

| Parte | O que faz |
| --- | --- |
| Barra de ferramentas | Volta, avança e sobe uma pasta. |
| Caminho | Mostra a pasta em que você está, e cada parte dele é clicável. |
| Árvore de unidades | Os atalhos e todos os volumes, cada um com a sua letra. |
| Lista | Os arquivos da pasta, em ordem de nome, tipo ou tamanho. |
| Barra de status | Fica no pé da janela. |

Clique duas vezes em uma pasta para abrir. Em um instalador, os dois cliques começam a instalação; em um arquivo de texto, abrem ele no Editor. O menu do botão direito tem recortar, copiar, colar, renomear, excluir, novo arquivo, nova pasta e propriedades, e o que o volume não deixa fazer aparece em cinza. Um pacote abre com o 67ark ([](jsc:archiver)).

## O Editor

O Editor escreve texto simples, e só isso. Ele não é um ambiente de desenvolvimento integrado (IDE): não colore o código, não completa o que você digita e não compila. Para programar, use um dos editores feitos para isso ([](jsc:sigma_editors)).

A {{table}} mostra as partes do Editor.

Table: Partes do Editor

| Parte | O que faz |
| --- | --- |
| Números de linha | Ficam ao lado de cada linha do texto. |
| Localizar e substituir | Acha um texto e troca por outro. |
| Ir para | Pula para a linha que você disser. |
| Barra de baixo | Mostra a linha e a coluna em que você está. |

Dá para ter até 8 arquivos abertos ao mesmo tempo, e [[Ctrl]]+[[S]] salva o que está na frente. Abrir e Salvar Como usam a janela de arquivos do próprio sistema. O Editor é o programa padrão para texto, então é nele que um arquivo .txt abre. Cada arquivo pode ter no máximo 1.048.576 caracteres.

## Configurações

É o painel de controle do computador. A lista da esquerda tem as páginas, e a que você escolher aparece à direita. Toda mudança vale na hora.

Table: As páginas de Configurações

| Página | O que você muda ou vê nela |
| --- | --- |
| Personalizar | O papel de parede, a cor de destaque, o tema e o relógio. |
| Sistema | O nome do computador, o hardware, e o botão que reinicia ele no firmware. |
| Rede | As pastas que você compartilha, e se programas de outros computadores podem rodar aqui. |
| Endereço | O endereço do computador na rede. O Frames não tem essa página: lá, `ipconfig` mostra o endereço. |
| Armazenamento | Os discos, e qual deles tem o sistema. |
| Tela | O brilho, a escala e o monitor ligado. |
| Programas | Os programas instalados: desinstale ou atualize um deles. |
| Som | O volume, os alto-falantes e os sons do sistema. |
| Usuários | As contas deste computador. Não tem nada para mudar nela. |

É na página Programas que fica a linha Desinstalar um programa. Para experimentar os outros três, abra um arquivo de texto:

1. Abra o Arquivos na área de trabalho.
2. Clique duas vezes na pasta em que está o arquivo de texto.
3. Clique duas vezes no arquivo de texto. Ele abre no Editor.

## Se algo der errado

> [!PROBLEM] O Editor diz que o arquivo é muito grande para abrir aqui.
> Divida o texto em arquivos menores, e abra um por um.

> [!PROBLEM] O Editor diz que só abre 8 arquivos por vez.
> Feche antes um dos arquivos que estão no alto da janela.

> [!PROBLEM] Um item do menu do botão direito está cinza.
> O volume não deixa fazer aquilo. Escolha outra opção, ou outro volume.

> [!PROBLEM] O disco está na unidade, mas não aparece no Este Computador.
> A unidade não está ligada a este computador, ou a bandeja está aberta. Confira o cabo e feche a bandeja ([](jsc:drives)).

> [!SEE] jsc:programs, jsc:archiver, jsc:help_on_a_computer
