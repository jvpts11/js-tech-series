---
section: racks
order: 62
icon: jsc:server_rack
---
# A controladora de acesso remoto de um servidor

Com a controladora de acesso remoto você liga, desliga e vê como está um servidor de qualquer computador da rede dele, sem ir até o rack. Todo servidor num rack tem uma, na porta de gerenciamento, e todo Servidor de Piso também. Não tem nada para instalar nem para ligar: ela já vem com o servidor, e responde até com ele desligado, com a energia de espera do rack.

> [!DEFINE] Controladora de acesso remoto
> Um computadorzinho que todo servidor tem na porta de gerenciamento, e que mostra como ele está e liga e desliga ele, mesmo com o servidor desligado.

## Como abrir

1. Sente num computador da mesma rede e abra um navegador ([](jsc:browsers)).
2. Digite o hostname do servidor com -mgmt no fim, como `web01-mgmt`, e aperte [[Enter]]. A aba Endereçamento do Gerenciador de Rede lista os hostnames ([](jsc:network_manager)), e a página [Endereços e hostnames](jsc:addresses) mostra como dar a um servidor um nome fácil de lembrar.

A página que abre é a Dwell Remote Access Controller. Ela se atualiza sozinha a cada dois segundos.

## O que a página mostra

A Visão geral tem quatro informações, e os botões logo embaixo.

Table: As quatro informações

| Informação | O que ela diz |
| --- | --- |
| Sistema | Se o servidor está ligado e que sistema roda nele, se está ligado sem sistema nenhum, se está fazendo o autoteste de inicialização, ou se está desligado. |
| Energia | Se ele está rodando com a energia do rack, ou em espera. |
| Hardware | Os processadores e o clock deles, a memória e os discos. |
| Saúde | As ventoinhas. |

Os botões ligam e desligam o servidor e mostram a tela dele.

Table: Os botões da controladora

| Botão | O que faz |
| --- | --- |
| Ligar | Liga o servidor, como o interruptor da baia dele faria, e abre o Console virtual. |
| Desligar | Desliga o servidor. |
| Reiniciar | Corta a energia dele e devolve na hora. |
| Console virtual | Mostra a tela do servidor: o autoteste de inicialização e, depois, o sistema iniciando. |

O Console virtual mostra as linhas do firmware (os processadores, a memória, os discos e a porta de gerenciamento) e depois o sistema iniciando. Ele serve para olhar, e não para digitar: para trabalhar no servidor, use ssh, o Controle Remoto ou um monitor ([](jsc:remote_access)).

No menu do lado da página, só Visão geral e Console virtual abrem. Os outros nomes, Energia, Sensores, Logs e Firmware, ficam apagados e não abrem nada.

> [!CAUTION] Reiniciar e Desligar não esperam os programas do servidor. Sempre que der, desligue o sistema por dentro.

## Se algo der errado

> [!PROBLEM] Nenhum servidor responde por esse nome nesta rede.
> Confira o hostname do servidor, e se o seu computador está na mesma rede que o rack. Um servidor que nunca foi ligado naquele rack ainda não está em rede nenhuma, então ninguém responde por ele.

> [!PROBLEM] O Console virtual diz "Sem sinal: o servidor está desligado."
> Aperte Ligar.

> [!PROBLEM] O botão Ligar não faz nada.
> O rack não tem energia para o servidor, a fonte dele queimou, ou o rack ainda está quente demais depois de um desligamento térmico ([](jsc:server_racks)).

> [!SEE] jsc:server_racks, jsc:remote_access, jsc:browsers, jsc:firmware
