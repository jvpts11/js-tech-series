---
section: racks
order: 62
icon: jsc:server_rack
---
# A controladora de acesso remoto de um servidor

Todo servidor num rack tem uma controladora própria na porta de gerenciamento, que responde mesmo com o servidor desligado, pela energia de espera do rack. De qualquer computador da rede do servidor, abra um navegador e digite o nome do servidor com -mgmt depois, como `web01-mgmt` ([](jsc:browsers)). A página é a Dwell Remote Access Controller.

> [!DEFINE] Controladora de acesso remoto
> O computadorzinho próprio de um servidor na porta de gerenciamento, que mostra o estado dele e o liga e desliga mesmo com o servidor desligado.

## O que a página mostra

A Visão geral tem quatro fatos: o sistema, a energia, o hardware e a saúde. A energia diz se o servidor está ligado e o que roda nele, se está iniciando o autoteste de inicialização, se não tem sistema instalado, ou se está desligado. O hardware dá os processadores, a memória e os discos.

Table: Os botões da controladora

| Botão | O que faz |
| --- | --- |
| Ligar | Liga o servidor, como a chave da baia dele faria. |
| Desligar | Desliga-o. |
| Reiniciar | Desliga e liga de novo. |
| Console virtual | Mostra a tela do servidor: o autoteste de inicialização, e depois o sistema que ele inicia. |

O Console virtual mostra as linhas do firmware (os processadores, a memória, os discos, a porta de gerenciamento e as teclas do Setup, do menu de boot e do boot pela rede), e depois o sistema iniciando. Com o servidor desligado ele diz Sem sinal. A página se atualiza sozinha a cada dois segundos.

## Se algo der errado

> [!PROBLEM] Nenhum servidor responde por esse nome nesta rede.
> Confira o nome do servidor na tela do rack, e se o seu computador está na mesma rede que o rack.

> [!PROBLEM] O Console virtual diz Sem sinal.
> O servidor está desligado. Aperte Ligar.

> [!SEE] jsc:server_racks, jsc:browsers, jsc:firmware
