---
section: fed_down_parts
order: 610
---
# Uma linha que cai

Uma linha cai quando um dos gateways para, perde o BorderLink, tem a porta desligada, ou perde o cabo entre eles. O BorderLink então mostra a porta DOWN até você subir a linha de novo, e o log da rede diz isso.

O que estava atravessando a linha quando ela caiu se perde, enquanto a configuração item_loss.network_split do servidor está ligada, como está a menos que o servidor a mude: a Operation diz The line to e a rede do outro lado, went down: interrupted. Com a configuração desligada, a Operation espera a linha voltar.

Uma Operation cujo outro lado não está carregado não falha: ela diz que a rede do outro lado não está carregada e espera os seus chunks. Um pedido que esperava itens de uma rede que sai falha, e diz que essa rede não está alcançada agora.

> [!SEE] jsc:fed_borderlink_window, jsc:fed_messages
