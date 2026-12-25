---
section: starting_a_computer
order: 7
icon: jsc:mainframe
---
# Como iniciar pela rede

Da era Legacy em diante, o firmware consegue iniciar o instalador de um sistema pela rede. Você não precisa de mídia nenhuma: o instalador vem pelo cabo, e a instalação roda igual à de um disco. É bom para não ficar carregando um pen drive de computador em computador. As máquinas da Sun fazem isso já na era Vintage, a partir de um servidor Solarix.

Para isso a rede precisa de um Mirror com as imagens de boot dos sistemas que você quer ([](jsc:mirror)). Ele passa a ter a imagem de um sistema quando você envia o disco daquele sistema para ele.

A {{table}} mostra onde fica a inicialização pela rede em cada era.

Table: Inicialização pela rede em cada era

| Era | Onde ela fica | O que ela abre |
| --- | --- | --- |
| Vintage | Só nas máquinas da Sun: NET, a última linha da Sequência de Boot | A instalação do servidor JumpStart que tem a máquina na lista, sem menu ([](jsc:solarix_network)). |
| Legacy | Boot Pela Rede, no menu do Setup, ou Rede (PXE), a última linha dos Dispositivos de Boot | O agente da placa de rede e depois o menu do Mirror, no azul da BIOS. |
| Transition | Rede (PXE), a última linha da aba Boot do Setup | O mesmo agente e o mesmo menu. |
| Standard, Advanced e Exa | HTTP Boot, a última das unidades por onde o Setup inicia | A lista do Mirror na página do próprio firmware, com INSTALAR e VOLTAR. |

1. Ligue o computador a uma rede que tenha um Mirror e aperte o botão de energia.
2. Aperte [[DEL]] durante o autoteste para abrir o Setup ([](jsc:setup_utility)).
3. Escolha Rede (PXE) ou HTTP Boot e aperte [[Enter]].
4. Escolha um sistema com as setas e aperte [[Enter]]. O computador reinicia já no instalador dele ([](jsc:installing)).

O menu só mostra os sistemas que rodam nesta máquina, conforme a era e o processador dela, cada um com o nome de quem faz ele. Um sistema escrito por um jogador mostra o autor e a palavra comunidade. A última linha é sempre a de inicializar pelo disco local.

Os computadores da Quince iniciam do jeito deles, e não têm inicialização pela rede ([](jsc:quince_computers)).

> [!DEFINE] PXE
> Preboot Execution Environment, o jeito de uma BIOS iniciar um programa que veio da rede.

> [!DEFINE] Comunidade
> A marca dos sistemas e das áreas de trabalho escritos por jogadores, ao lado do nome do autor.

## Se algo der errado

> [!PROBLEM] Aparece "Nenhum Mirror respondeu na rede".
> A rede desta máquina não tem um Mirror com sistemas para iniciar. Ligue a máquina à rede e envie o disco de um sistema para o repositório boot de um Mirror Server ([](jsc:mirror)).

> [!PROBLEM] Um sistema não está na lista.
> Ele não roda nesta máquina: compare a era e o processador que ele pede com os dela. Ou então o Mirror Server da rede ainda não tem a imagem de boot dele.

> [!SEE] jsc:boot_menu, jsc:player_systems, jsc:mirror
