---
section: fed_down_parts
order: 610
---
# Uma linha que cai

Uma linha cai quando um dos gateways para, perde o BorderLink ou tem a porta desligada, ou quando o cabo entre eles se rompe. O BorderLink mostra a porta como INATIVA até você colocar a linha no ar de novo, e o log da rede registra tudo.

O que estava atravessando na hora da queda se perde, se a opção item_loss.network_split do servidor estiver ligada, e ela vem ligada: a Operation diz que a linha caiu e foi interrompida. Com a opção desligada, a Operation espera a linha voltar.

Já uma Operation que tem a outra ponta descarregada não falha: ela avisa que a outra rede não está carregada e espera os chunks dela. O mesmo acontece quando o Mainframe de lá está desligado, porque isso não derruba a linha: a porta continua ATIVA, e a Operation segue assim que ele voltar. Agora, se uma encomenda esperava itens de uma rede que saiu do ar, ela falha e diz que essa rede não está ao alcance.

Antes de mandar muita coisa, cuide para nenhuma das pontas desligar no meio: coloque um UPS nos dois gateways ([](jsc:upses)) e uma Placa de Ancoragem de Rede no que está longe, para o chunk dele não descarregar ([](jsc:expansion_cards)).

> [!SEE] jsc:fed_borderlink_window, jsc:fed_messages
