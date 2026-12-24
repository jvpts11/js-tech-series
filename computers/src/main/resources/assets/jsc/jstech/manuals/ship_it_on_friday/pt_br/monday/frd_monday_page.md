---
section: frd_monday_parts
order: 785
---
# É segunda-feira

Você subiu na sexta. Aqui está o que as pessoas dizem, e o que isso quer dizer.

Table: O que o navegador mostra, e onde olhar

| O que ele mostra | O que quer dizer | O que fazer |
| --- | --- | --- |
| O nome não foi encontrado | O servidor está desligado, ou mudou de nome | A página -mgmt dele |
| O servidor recusou a conexão | O servidor está ligado, e o site não | `systemctl status ores` |
| A conexão demorou demais | Um firewall joga fora o que eles mandam | Libere a porta |
| 404 | Não tem página nesse endereço | Confira as suas linhas `@page` |
| 500 | O seu código parou com um erro | O log do serviço, que diz qual foi |
| 503 | Todas as sessões estão ocupadas | Aumente o limite de memória |

Um site que cai é iniciado de novo, se você marcou aquela caixa. Um que cai cinco vezes em dez segundos fica no chão, porque o sistema já viu o bastante. Conserte, compile e instale de novo.

## Vendo ele trabalhar

`/_blazar` depois do endereço do seu site é uma página que você não escreveu e de que não consegue se livrar. Ela mostra quantas visitas ele tem agora, o máximo que teve hoje, a memória parte por parte, e quantas levaram um 503. Só a sua própria rede vê essa página.

Para testar um endereço na mão, quantas vezes quiser e sem um navegador lembrando de nada, use o Postie ([](jsc:blazar_sites)). Ele mostra o número, quanto demorou e o que veio de verdade.

## Voltando atrás

Não tem botão para isso. Antes de subir, faça uma cópia da pasta do projeto e coloque a data nela. Para voltar, abra a antiga, compile e instale com o mesmo nome. Leva um minuto, e parece um ano.

Depois escreva na parede, com letras bem grandes, como este livro deveria se chamar.

> [!PROBLEM] Funciona para você, e para mais ninguém.
> Tem outro livro para isso.

> [!SEE] jsc:services, jsc:server_controller, jsc:blazar_sites
