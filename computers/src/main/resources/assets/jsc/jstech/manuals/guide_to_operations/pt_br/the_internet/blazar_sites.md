---
section: the_internet
order: 156
icon: jsc:mainframe
---
# Escrevendo um site com o Blazar

Com o Midsoft Blazar você escreve um site em componentes: arquivos que terminam em .blz e misturam o HTML da página com Sigma#. Depois de compilado, o site roda em um servidor como um serviço, e qualquer navegador da rede, ou das redes federadas, consegue abrir ele ([](jsc:browsers)). Dá para fazer uma página com o estoque da rede, uma loja, ou um painel das suas máquinas.

> [!DEFINE] Midsoft Blazar
> O jeito de escrever um site em componentes de Sigma#, os arquivos .blz, que um servidor roda como um serviço.

Você precisa do Virtual Studio, que roda no Frames ([](jsc:virtual_studio)), e de um servidor com Linux ou Frames para colocar o site. Fica mais fácil se você já conhece um pouco de Sigma# ([](jsc:sigma_first_program)). E, se a ideia é só ter um site no ar, pegue um pronto e mude ele ([](jsc:websites)).

## Um site novo

No Virtual Studio, Arquivo, Novo Projeto... tem dois modelos de Blazar embaixo de Sigma#. O Aplicativo Web Blazar é um site, com o seu Pages/Index.blz e o Site.sgs que liga ele. A Biblioteca de Componentes Blazar guarda componentes para outros sites usarem. Compilar junta o site em um arquivo só, e a saída diz quantos componentes ele leu e quanto da memória do servidor cada sessão vai gastar.

Esta página inteira lista tudo o que a rede tem guardado, com a imagem de cada item:

```listing
@page "/"
<title>Our stock</title>
<h1>Our stock</h1>
<ul>@foreach (StockInfo row in Network.Stock()) {
<li><img src="item:@row.Item" alt="@row.Item"> @row.Item, @row.Amount</li>
}</ul>
```

## As partes de um componente

Table: O que vai em um componente .blz

| Linha | O que faz |
| --- | --- |
| `@page "/items"` | O endereço em que o componente responde. Todo site precisa de pelo menos um. |
| `@inject Network` | Deixa a página ler a rede: o estoque, as máquinas, as Operações. |
| `@count` | Escreve na página o valor de um campo, ou de qualquer expressão. |
| `@foreach (StockInfo row in Network.Stock()) { ... }` | Repete o HTML de dentro para cada linha. Escreva o tipo da linha se um clique lá dentro precisar dela. |
| `@if (count > 0) { ... } else { ... }` | Só mostra o HTML de dentro quando a condição é verdadeira. |
| `<button @onclick="Add">` | Um botão que roda um método do componente. |
| `<input @bind="name">` | Um campo de texto que vai para um campo do componente. |
| `@code { ... }` | Os campos e os métodos do componente, em Sigma#. |
| `<Counter Start="5" />` | Coloca outro componente ali, com os campos públicos dele como parâmetros. |
| `Param("item")` | O que o endereço diz depois do ? para aquele nome: `diamond`, em `/item?item=diamond`. Vem vazio quando ele não diz nada. |
| `public override void OnInitialized() { ... }` | Dentro do `@code`, o que a página faz uma vez para cada navegador, antes de aparecer: ler uma lista, contar uma visita. |

Não tem script nenhum rodando no navegador. Quando você aperta um botão ou preenche um campo, a página volta para o servidor, que roda o método e manda a página nova. Cada navegador que abre o site ganha uma sessão no servidor, com os seus próprios campos, enquanto estiver nele. Um minuto depois de sair, a sessão é liberada.

## Como colocar em um servidor

Compile o site antes. Depois, Projeto, Instalar como serviço... coloca ele em um servidor da rede, com Linux ou Frames:

1. Escolha o servidor, e digite o nome do serviço e o nome com que ele aparece.
2. Escolha onde ele escuta: porta 80 com http, porta 443 com https e o certificado da rede, ou porta 8080.
3. Defina o limite de memória. A janela diz quantas sessões cabem nele.
4. Marque Iniciar com o servidor e Reiniciar quando cair, se quiser.
5. Aperte Instalar. A saída diz em que endereço o site responde: digite ele em um navegador para ver.

## Quanto um site pesa

O site gasta a memória do servidor com o programa, com as páginas em cache e com cada sessão. Quando as sessões chegam no limite de memória, o próximo navegador recebe um 503 Service Unavailable, até alguma sessão ser liberada. Aumente o limite nas configurações do serviço, ou passe o site para um servidor maior.

O Gerenciador de Tarefas mostra o site como (site Blazar), com as sessões dele, e clicando nele você vê a memória parte por parte. O `systemctl status` mostra a memória e o limite. E os computadores da rede do servidor podem abrir a página de status do site, em `/_blazar`, com as sessões, as páginas em cache, as requisições por segundo e os 503 de hoje.

## Testando com o Postie

O Postie manda uma requisição por vez e mostra a resposta, o que serve para testar as rotas de um site ou de um servidor em Sigma#. Escolha o método, digite o endereço e aperte Enviar. Parâmetros mostra a query do endereço, Cabeçalhos muda os cabeçalhos, Corpo é o corpo da requisição, e Autenticação leva um token Bearer. Na resposta vêm o status, quanto demorou, o tamanho e se passou por HTTPS, além do corpo, dos cabeçalhos e dos cookies. Tudo o que você envia fica em Coleções, e um clique envia de novo.

Ele instala em um computador da era Standard ou mais novo, com área de trabalho. Instale `postie` pelo Mirror da sua rede, ou pelo disco dele ([](jsc:programs)).

> [!DEFINE] Postie
> O programa que manda uma requisição por vez para um servidor e mostra a resposta.

## Se algo der errado

> [!PROBLEM] A compilação diz que o site não tem página.
> Coloque uma linha `@page` em algum componente.

> [!PROBLEM] A compilação diz que um bloco nunca é fechado.
> Falta a chave que fecha um `@if` ou um `@foreach`.

> [!PROBLEM] A compilação diz que um clique dentro de um @foreach não consegue guardar a linha.
> O laço usa var. Escreva o tipo da linha, como em `@foreach (StockInfo row in Network.Stock())`.

> [!PROBLEM] O Instalar como serviço não lista nenhum servidor.
> Ele lista os computadores da rede que rodam Linux ou Frames. Veja se o servidor está ligado, e se está nesta rede.

> [!PROBLEM] Os navegadores recebem 503 Service Unavailable.
> Todas as sessões que cabem na memória do site estão ocupadas. Aumente o limite de memória, ou espere um minuto até alguma ser liberada.

> [!SEE] jsc:browsers, jsc:websites, jsc:web_and_certificates, jsc:services
