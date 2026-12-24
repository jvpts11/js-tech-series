---
section: gateway
order: 165
---
# O Gerenciador de Gateway

O Gerenciador de Gateway é o programa em que você manda nos Gateways de Rede: ele lista os que estão ligados neste computador, deixa você escolher o que o ComputerCraft pode fazer por cada um, e mostra o que já foi feito.

Ele não vem com o sistema. É um programa da era Legacy ([](jsc:eras)), então procure o CD dele nas construções abandonadas dessa era ([](jsc:abandoned_buildings)), compre de um Programador ([](jsc:computer_villagers)) ou instale pelo Mirror da rede, onde o nome dele é gatewaymgr ([](jsc:programs)). Ele roda no Frames XP em diante e nas áreas de trabalho dos outros sistemas. Instale no host, que é o computador em que o Gateway está ligado ([](jsc:network_gateway)). E se você não tiver o programa, o [comando gateway](jsc:gateway_command) faz tudo isso pelo prompt.

> [!DEFINE] Teto
> A maior prioridade que um pedido vindo do ComputerCraft pode ter.

> [!DEFINE] Limite de chamadas
> Quantas chamadas do ComputerCraft o Gateway atende por tick do jogo.

Escolha um Gateway na lista da esquerda e use as abas e os botões da direita. Enquanto não houver nenhum Gateway ligado neste computador, a lista diz nenhum conectado ainda.

A {{table}} mostra as quatro abas.

Table: As quatro abas

| Aba | O que mostra ou ajusta |
| --- | --- |
| Status | A ligação, o Mainframe, o orçamento, o buffer, as chamadas atendidas e as últimas linhas do log. |
| Permissões | Os quatro ajustes: a leitura, as operações, o teto de prioridade e as chamadas por tick. |
| Computadores | Os computadores do ComputerCraft ligados ao Gateway, com ID, RÓTULO, ESTADO, AGENTE e VISTO POR ÚLTIMO. |
| Log | As últimas 40 coisas que o Gateway fez, com as colunas QUANDO, QUEM e RESULTADO. |

A aba Status tem dois cartões. ESTE LADO diz "Conectado a" e o nome do host, ou "Não conectado", e também se o Mainframe está online ou offline. LADO DO COMPUTERCRAFT mostra a versão do CC: Tweaked, ou avisa que ele não está instalado.

A linha do orçamento mostra quanto de cada tick as chamadas do Gateway tiram dos programas do host, como em "Orçamento: 12% de um tick".

## Os botões

Table: Os botões

| Botão | O que faz |
| --- | --- |
| Renomear | Abre a janelinha RENOMEAR GATEWAY, com APLICAR e CANCELAR. |
| Identificar | Faz as luzes do Gateway piscarem por 3 segundos. |
| Limpar buffer para a rede | Manda para a rede os itens que estão no buffer. |
| Abrir o log | Abre o log do Gateway. |
| Abrir Rede | Abre o programa Rede neste computador. |

Na aba Permissões, clique em uma caixa para ligar ou desligar a leitura ou as operações. O teto pode ser BAIXA, MÉDIA ou ALTA, e as chamadas por tick, 4, 8 ou 16.

Na aba Computadores, os botões Ligar, Reiniciar, Desligar e Evento de teste agem nos computadores do ComputerCraft ligados ao Gateway. Os três primeiros dependem de um programa agente no computador do ComputerCraft, que o jogo ainda não tem, então por enquanto eles só respondem que o agente não está lá. Já o Evento de teste funciona, e manda o evento jsc_test ([](jsc:computercraft_side)).

## Configurando um Gateway novo

1. Abra o Gerenciador de Gateway no computador em que o Gateway está ligado.
2. Escolha o Gateway na lista da esquerda e aperte Renomear para dar um nome que você reconheça.
3. Na aba Permissões, desligue o que o ComputerCraft não deve fazer: em um Gateway novo, a leitura e as operações já vêm ligadas ([](jsc:gateway_permissions)).
4. Escolha o teto de prioridade e as chamadas por tick.
5. Na aba Status, confira a ligação e o Mainframe.
6. Aperte Evento de teste. Um programa do ComputerCraft que esteja esperando por jsc_test recebe o evento, e a aba Log diz quantos computadores ele alcançou.

## Se algo der errado

> [!PROBLEM] Aparece a mensagem "selecione um gateway primeiro".
> Nenhum Gateway está escolhido. Clique em um na lista da esquerda e aperte o botão de novo.

> [!PROBLEM] Aparece a mensagem "CC: Tweaked não está instalado".
> Falta o mod do lado do ComputerCraft. Instale o CC: Tweaked.

> [!PROBLEM] A mensagem diz que a ação precisa do agente no computador ComputerCraft.
> Ligar, Reiniciar e Desligar sempre respondem isso, porque o agente ainda não existe. Use o Evento de teste, ou ligue e desligue o computador do ComputerCraft com a mão.

> [!PROBLEM] Aparece a mensagem "nenhum Mainframe nesta rede".
> As operações precisam de um Mainframe ligado. Coloque um na rede ([](jsc:mainframes)).

> [!PROBLEM] Aparece a mensagem "o buffer está vazio" depois de Limpar buffer para a rede.
> Não há nada no buffer para mandar. Coloque itens nele você mesmo, ou peça para um programa do ComputerCraft puxar alguns.

> [!SEE] jsc:gateway_permissions, jsc:gateway_command
