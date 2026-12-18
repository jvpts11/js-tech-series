---
section: the_internet
order: 156
icon: jsc:mainframe
---
# Escrevendo um site com o Blazar

O Midsoft Blazar escreve um site como componentes: arquivos terminados em .blz que misturam o HTML da página com Sigma#. Um servidor roda o site compilado como serviço, e todo navegador da rede, e das federadas, consegue abri-lo ([](jsc:browsers)).

> [!DEFINE] Midsoft Blazar
> O jeito de escrever um site em componentes Sigma#, arquivos .blz que um servidor roda como serviço.

## Um site novo

No Virtual Studio, Arquivo, Novo Projeto oferece dois modelos Blazar sob Sigma#: Aplicativo Web Blazar, um site com o seu Pages/Index.blz e o Site.sgs que o inicia, e Biblioteca de Componentes Blazar, componentes que outros sites compartilham. Compilar compila o site num arquivo só, e a saída diz quantos componentes ele leu e quanta memória do servidor uma sessão dele usa.

## As partes de um componente

Table: O que um componente .blz diz

| Linha | O que faz |
| --- | --- |
| `@page "/items"` | O endereço em que o componente responde. Todo site precisa de pelo menos um. |
| `@inject Network` | Deixa a página ler a rede: o estoque, as máquinas, as Operations. |
| `@foreach (StockInfo row in Network.Stock()) { ... }` | Repete o HTML de dentro para cada linha. Dê o tipo da linha quando um clique dentro precisar dela. |
| `@if (count > 0) { ... }` | Mostra o HTML de dentro só quando a condição vale. |
| `<button @onclick="Add">` | Um botão que roda um método do componente quando apertado. |
| `<input @bind="name">` | Um campo cujo texto vai para um campo do componente. |
| `@code { ... }` | Os campos e métodos do componente, em Sigma#. |
| `<Counter Start="5" />` | Põe outro componente dentro, com os campos públicos dele como parâmetros. |

Uma página funciona sem script no navegador: um botão ou um campo envia a página de volta ao servidor, que roda o método e manda a página nova. Cada navegador que abre o site mantém uma sessão no servidor, com os próprios campos, enquanto estiver nele; a sessão é liberada um minuto depois que o navegador sai.

## Pondo num servidor

Projeto, Instalar como serviço... põe o site compilado num servidor Linux ou Frames da rede:

1. Escolha o servidor, e digite o nome do serviço e o nome com que ele é exibido.
2. Escolha onde ele escuta: porta 80 com http, porta 443 com https e o certificado da rede, ou porta 8080.
3. Defina o limite de memória. O diálogo diz quantas sessões ele comporta.
4. Marque Iniciar com o servidor e Reiniciar quando cair, como quiser.
5. Aperte Instalar. A saída diz onde o site responde.

## Quanto um site pesa

Um site usa a memória do servidor para o programa, para as páginas em cache e para cada sessão. Quando as sessões chegam ao limite de memória, o próximo navegador recebe 503 Service Unavailable até uma sessão ser liberada: aumente o limite nas configurações do serviço, ou dê ao site um servidor maior. O Gerenciador de Tarefas lista o site como (site Blazar), com as sessões dele, e escolhê-lo mostra a memória parte por parte; `systemctl status` mostra a memória e o limite dele. Os computadores da própria rede do servidor podem abrir a página de status do site em `/_blazar`: as sessões, as páginas em cache, as requisições por segundo e os 503 de hoje.

## Testando as rotas de um servidor com o Postie

O Postie envia uma requisição à mão e mostra a resposta, para testar as rotas de um site ou de um servidor Sigma#. Escolha o método, digite o endereço e aperte Enviar. Parâmetros lê a query do endereço, Cabeçalhos define os cabeçalhos da requisição, Corpo o corpo dela e Autenticação um token bearer. A resposta mostra o status, quanto demorou, o tamanho e se veio por HTTPS, com o corpo, os cabeçalhos e os cookies. Cada requisição que você enviou fica em Coleções, e um clique a envia de novo. O Postie instala da era Standard em diante.

> [!DEFINE] Postie
> O programa que envia uma requisição a um servidor à mão e mostra a resposta.

## Se algo der errado

> [!PROBLEM] A compilação diz que o site não tem página.
> Dê uma linha `@page` a um componente.

> [!PROBLEM] A compilação diz que um bloco nunca é fechado.
> Falta a chave de fechamento de um `@if` ou de um `@foreach`.

> [!PROBLEM] A compilação diz que um clique dentro de um @foreach não consegue guardar a sua linha.
> O laço usa var. Dê o tipo da linha, como em `@foreach (StockInfo row in Network.Stock())`.

> [!PROBLEM] Os navegadores recebem 503 Service Unavailable.
> Todas as sessões que a memória do site comporta estão ocupadas. Aumente o limite de memória, ou espere um minuto para as sessões serem liberadas.

> [!SEE] jsc:browsers, jsc:websites, jsc:web_and_certificates, jsc:services
