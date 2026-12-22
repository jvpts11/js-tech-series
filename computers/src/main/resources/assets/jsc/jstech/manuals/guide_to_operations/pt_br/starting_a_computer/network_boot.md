---
section: starting_a_computer
order: 7
icon: jsc:mainframe
---
# Iniciando pela rede

Da era Legacy em diante, o firmware pode iniciar o instalador de um sistema pela rede, a partir do Mirror da rede, que inicia os sistemas cujas imagens de boot ele guarda ([](jsc:mirror)). Você não precisa de mídia em nenhuma unidade: o instalador vem pelo cabo, e a instalação corre como a partir de uma mídia.

A {{table}} mostra a inicialização pela rede em cada era.

Table: Inicialização pela rede em cada era

| Era | Onde você encontra | O que abre |
| --- | --- | --- |
| Vintage | Em lugar nenhum | Uma placa Vintage não tem inicialização pela rede. |
| Legacy e Transition | Rede (PXE), na página Boot do Setup | O agente da placa de rede, e depois o menu do Mirror no azul da BIOS. |
| Standard e Advanced | HTTP Boot, no Gerenciador de Inicialização | A lista do Mirror na própria página do firmware, com INSTALAR e VOLTAR. |

O menu lista só os sistemas que esta máquina roda, pela era e pelo processador dela, cada um com a sua casa. Um sistema escrito por um jogador mostra o autor e a palavra comunidade. Inicializar pelo disco local é sempre a última entrada.

> [!DEFINE] PXE
> Preboot Execution Environment: o jeito de uma BIOS iniciar um programa que ela recebe da rede.

> [!DEFINE] Comunidade
> A marca de um sistema ou de um desktop escrito por um jogador, ao lado do autor.

## Se algo der errado

> [!PROBLEM] Aparece "Nenhum Mirror respondeu na rede".
> A rede desta máquina não tem um Mirror com sistemas para iniciar. Conecte a máquina à rede, e envie o disco de um sistema para o repositório boot de um Mirror Server ([](jsc:mirror)).

> [!PROBLEM] Um sistema não está na lista.
> Ele não roda nesta máquina: confira a era e o processador do sistema com os da máquina. Ou o Mirror Server da rede ainda não guarda a imagem de boot dele.

> [!SEE] jsc:boot_menu, jsc:player_systems, jsc:mirror
