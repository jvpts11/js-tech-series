---
section: network_tools
order: 87
icon: jsc:monitor
---
# Controle Remoto

O Controle Remoto coloca a tela de outra máquina da rede no seu monitor, e deixa você usar ela dali. É o [ssh](jsc:remote_access) de quem prefere clicar a digitar. Ele faz mais falta para um servidor de rack, que não tem tela própria ([](jsc:server_racks)). E como ele mostra tudo o que a máquina mostra, até o firmware, dá para instalar um sistema nela sem sair do lugar.

O programa é da Midsoft e não vem em uma área de trabalho nova. Procure o DVD dele nas construções abandonadas da era Standard ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)) ou instale pelo Mirror da rede, onde o nome dele é remotectl ([](jsc:programs)). Ele roda no Frames XP em diante e nas áreas de trabalho do Linux, dos BSDs, dos UNIX e do Quince OS X.

## Assumindo o controle de uma máquina

1. Abra o Controle Remoto em um computador da rede. A janela lista as máquinas da rede pelo nome. Embaixo do nome ficam o nome completo, o endereço, o tipo e o sistema, e do lado aparece se ela está ativa ou desligada.
2. Clique em uma máquina ativa e aperte Assumir controle.

A partir daí, o seu monitor mostra a sessão dela, seja qual for: o autoteste de quando ela liga, o firmware, o terminal ou a área de trabalho completa ([](jsc:monitors)).

O monitor continua com a outra máquina até você se sentar na frente dele de novo. Feche a tela e use o monitor como você faz para usar o seu próprio computador: ele volta a mostrar o seu, e a sessão remota acaba ali.

A {{table}} mostra as partes do Controle Remoto.

Table: Partes do Controle Remoto

| Parte | O que mostra |
| --- | --- |
| Cabeçalho | Máquinas nesta rede. |
| Linhas | O nome, o endereço, o tipo e o sistema da máquina, e se ela está ativa ou desligada. |
| Botão | Assumir controle, ou Selecione uma máquina quando nenhuma linha está escolhida. |

Um rack ocupa uma linha só, com o nome do servidor que o monitor dele mostra. Se ele tem dois servidores ou mais, primeiro aparece a barra de canais, e ali você escolhe o servidor. Para isso, o rack precisa de um KVM Switch ([](jsc:kvm_switch)). Computadores de Crafting e Computadores de Gerenciamento de Cluster não aparecem na lista: para eles, use o ssh ou uma [área de trabalho remota](jsc:remote_desktop).

## Se algo der errado

> [!PROBLEM] Uma máquina aparece como desligada.
> Vá até ela e ligue. Só dá para assumir o controle de uma máquina ativa.

> [!PROBLEM] A lista diz que nenhuma outra máquina está alcançável.
> Confira se este computador está na mesma rede das máquinas que você quer usar.

> [!PROBLEM] Uma máquina da rede não está na lista.
> Ela recusa os outros computadores. Digite config remote on nela ([](jsc:remote_access)). Se for um servidor, veja também se ele não está dentro da linha do rack dele.

> [!PROBLEM] O botão Assumir controle não faz nada.
> Nenhuma linha está escolhida, ou a máquina que você escolheu está desligada. Clique em uma que esteja ativa e aperte de novo.

> [!PROBLEM] A janela fecha, e uma mensagem diz que o rack precisa de um KVM Switch.
> O rack tem mais de um servidor, e o monitor não tem como saber qual você quer. Coloque um KVM Switch nele ([](jsc:kvm_switch)), ou entre no servidor por ssh.

> [!PROBLEM] O monitor continua mostrando a outra máquina.
> A sessão remota dura até você se sentar na frente do monitor de novo. Use o monitor, e ele volta para o seu computador.

> [!SEE] jsc:mainframes, jsc:remote_access, jsc:monitors
