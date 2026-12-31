---
section: the_internet
order: 165
icon: minecraft:paper
---
# Postie

O navegador esconde o que acontece entre ele e um site. O Postie mostra: ele manda um pedido para um servidor, do jeito que você escrever, e coloca a resposta inteira na sua frente. Serve para descobrir por que uma página não vem, e para testar um servidor seu antes que outra pessoa faça isso ([](jsc:web_and_certificates)).

> [!DEFINE] Postie
> O programa que manda um pedido por vez para um servidor e mostra a resposta.

> [!DEFINE] Requisição
> O pedido que um navegador ou um programa faz a um servidor: um método, um endereço e, às vezes, algo para entregar.

## Como instalar

O Postie roda em uma área de trabalho da era Standard ou mais nova. Instale `postie` pelo Mirror da sua rede, ou pelo disco dele ([](jsc:programs)).

## O primeiro pedido

1. Deixe o método em GET, que pede uma página e não muda nada.
2. Digite o endereço de um site da sua rede, como `http://rack-07/`.
3. Aperte Enviar.

Em Resposta está o que voltou: o status, quanto demorou, quantos bytes, que endereço respondeu e se passou por HTTPS. Embaixo ficam o corpo, que em um site é o HTML da página, os cabeçalhos e os cookies.

Table: O status, em uma palavra

| Status | O que quer dizer |
| --- | --- |
| 200 | Aqui está. |
| 404 | O servidor não tem nada nesse endereço. |
| 500 | O programa do servidor parou com um erro. |
| 503 | O servidor está cheio agora. |

## O que dá para escrever

Table: As abas de um pedido

| Aba | O que vai nela |
| --- | --- |
| Parâmetros | O que o endereço diz depois do `?`, um nome e um valor por linha. |
| Cabeçalhos | O que vai junto com o pedido, como `Accept`. |
| Corpo | O que você entrega, com POST e PUT. |
| Autenticação | Um token, para um servidor que quer saber quem está chamando. |

Todo pedido que você manda fica em Coleções, na lateral. Clique em um para ter ele de volta como estava, e mande de novo depois de mexer no servidor.

## Se algo der errado

> [!PROBLEM] Ele diz Sem resposta.
> O motivo vem logo depois: nenhum computador com esse nome, nada naquela porta, ou um firewall no caminho ([](jsc:firewalls)).

> [!PROBLEM] O navegador mostra a página, e o Postie recebe o código "404".
> Compare os dois endereços letra por letra, sem esquecer da porta.

> [!SEE] jsc:blazar_server, jsc:web_and_certificates, jsc:browsers, jsc:firewalls
