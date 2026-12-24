---
section: frd_mirror_parts
order: 783
---
# Páginas que você não escreveu

Antes da sua loja já tinha trabalho dos outros nesta rede, atendendo navegadores sem ouvir nem um obrigado.

## A página do Mirror

Um Mirror Server entrega programas para a rede inteira, e não tem página nenhuma ([](jsc:mirror_servers)). Existe um site pronto para ele, a Página Inicial do Mirror: coloque no mesmo computador, e ela mostra cada repositório e quantos pacotes ele tem, lidos na hora ([](jsc:websites)). É um site em Blazar como o seu, e os arquivos dele estão lá para você abrir. Os da loja pronta, a Ores Supply, também: ela faz o que os últimos capítulos fizeram, só que sem você.

> [!TIP] Ler um site que funciona é o jeito mais rápido de escrever um. Mudar um pouquinho e dizer que é seu se chama experiência.

## A página do próprio servidor

Todo servidor de rack tem mais uma, na porta de gerenciamento. Digite o nome dele com -mgmt no fim, como `rack-07-mgmt`, e quem responde é o Dwell Remote Access Controller, até com o servidor desligado ([](jsc:server_controller)). Ele liga, desliga e reinicia o servidor, e mostra a tela dele enquanto inicia.

Guarde esse endereço. Na segunda-feira, quando mais nada responder, ele vai.

> [!PROBLEM] A Página Inicial do Mirror diz que este mirror ainda não tem nada.
> Ela lê o Mirror Server do próprio computador, e ali não tem nenhum. Coloque os dois na mesma máquina.

> [!PROBLEM] O endereço com -mgmt não responde.
> O servidor não está em um rack, ou o rack dele está sem energia nenhuma.

> [!SEE] jsc:mirror_servers, jsc:websites, jsc:server_controller
