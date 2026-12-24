---
section: starting_a_computer
order: 9
icon: jsc:floppy_disk
---
# Quando nada inicia

Às vezes o firmware não acha nada para iniciar: nenhum disco com sistema e nenhuma mídia com instalador. Aí ele avisa na tela e fica esperando você. Todo computador novo faz isso até ganhar um sistema, então não quer dizer que alguma coisa quebrou.

As palavras mudam conforme a era da placa-mãe. A {{table}} mostra o que aparece.

Table: O que a tela diz

| Era | O que a tela diz |
| --- | --- |
| Vintage | "Disco sem sistema ou erro de disco", depois "Substitua e pressione qualquer tecla quando estiver pronto". |
| Legacy e Transition | "FALHA NA INICIALIZAÇÃO DO DISCO, INSIRA O DISCO DE SISTEMA E PRESSIONE ENTER". |
| Standard, Advanced e Exa | "Nenhum dispositivo inicializável encontrado", depois "Pressione qualquer tecla para entrar na Configuração". |

A tela mostra todos os discos e unidades que o computador conhece. Quando não cabem todos, a última linha diz quantos faltaram. Se a lista está vazia, aparece "Nenhum disco e nenhuma unidade estão conectados a este computador."

## O que fazer

1. Coloque uma mídia de instalação numa unidade ligada ao computador ({{table}}). Ele percebe sozinho em mais ou menos um segundo e abre o Setup.
2. Escolha a mídia lá e aperte [[Enter]] para iniciar o instalador ([](jsc:setup_utility)).
3. Siga o instalador ([](jsc:installing)).

Qualquer tecla nesta tela também abre o Setup, com ou sem mídia.

Table: Qual unidade lê cada mídia

| Mídia | Unidade que lê ela |
| --- | --- |
| Disquete | Unidade de Disquete. |
| CD-ROM | Unidade de CD, de DVD ou de Blu-ray. |
| DVD-ROM | Unidade de DVD ou de Blu-ray. |
| Pen drive | Dock Station, ou a porta USB da frente do gabinete, da Transition em diante. |

## Quando o sistema está quebrado

Também pode acontecer de o disco ter um sistema, mas faltar nele um arquivo sem o qual ele não inicia: o carregador, o kernel ou outro dos que o sistema de verdade também precisa. Nesse caso quem reclama é o próprio sistema, com o nome do arquivo, e a tela acrescenta "Insira uma mídia de instalação e instale por cima para reparar."

E como um arquivo desses some? É que o sistema deixa você apagar os arquivos dele, depois de um aviso. Quando o arquivo não é necessário para iniciar, some só o que ele fazia: sem o shell não há área de trabalho, sem o driver de rede não há rede, sem o driver de vídeo sobra só a tela básica, sem os arquivos de som não há som, sem o driver de uma unidade ela não aparece, e sem os arquivos de um programa ele não abre. Instalar de novo o sistema ou o programa traz os arquivos de volta, e o Rescue Stick também ([](jsc:rescue_stick)).

## Se algo der errado

> [!PROBLEM] A tela diz que nenhum dispositivo inicializável foi encontrado.
> Nenhum disco tem sistema ainda, e não há mídia de instalação em nenhuma unidade. Coloque uma ([](jsc:installing)).

> [!PROBLEM] Há uma mídia na unidade, mas ela não aparece na tela.
> Ou a mídia está na unidade errada, ou a unidade não está ligada ao computador. Veja a {{table:-1}} ([](jsc:drives)).

> [!PROBLEM] A tela diz "Nenhum disco e nenhuma unidade estão conectados a este computador."
> Ligue uma unidade ao computador, ou coloque um disco nele ([](jsc:drives)).

> [!SEE] jsc:installing, jsc:drives, jsc:boot_menu
