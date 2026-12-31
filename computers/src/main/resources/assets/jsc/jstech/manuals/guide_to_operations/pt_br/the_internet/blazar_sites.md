---
section: the_internet
order: 155
icon: jsc:mainframe
---
# O seu primeiro site com o Blazar

Esta página vai de um projeto vazio até um site que qualquer navegador da sua rede consegue abrir. Leva uns dez minutos. Você digita tudo, e não precisa saber programar para começar. Se a ideia é só ter um fórum ou uma loja no ar, um site pronto é mais rápido ([](jsc:websites)).

## O que é um site

Um site é um programa que fica esperando em um computador. Alguém digita o endereço dele em um navegador ([](jsc:browsers)), o navegador pede uma página para aquele computador, e o programa responde com ela. No Blazar, você escreve as páginas, e o Blazar escreve o resto do programa.

> [!DEFINE] Midsoft Blazar
> O jeito de escrever um site em páginas de HTML com Sigma# no meio, que um servidor roda como um serviço.

> [!DEFINE] HTML
> A linguagem das páginas da web: palavras entre marcas que dizem o que cada coisa é, como `<h1>` para um título e `<p>` para um parágrafo.

## Do que você precisa

- Um computador com Frames XP ou mais novo e o Virtual Studio, com Sites Blazar marcado no Installer dele ([](jsc:virtual_studio)). É nele que você escreve o site.
- Um computador ou servidor da mesma rede, com Linux ou Frames, que fique sempre ligado. É nele que o site vai morar. Enquanto você está aprendendo, pode ser o mesmo computador.

## 1. Crie o projeto

No Virtual Studio, abra Arquivo, Novo Projeto. Embaixo de Sigma#, escolha Aplicativo Web Blazar, dê o nome `OurStock` e crie. O Gerenciador de Soluções mostra três arquivos:

Table: O que vem em um site novo

| Arquivo | O que é |
| --- | --- |
| `Pages/Index.blz` | A primeira página. Todas as suas páginas são arquivos como este. |
| `Site.css` | As cores e os tamanhos. |
| `Site.sgs` | O que liga o site. Não precisa mexer nele. |

## 2. Escreva a página

Abra o `Pages/Index.blz`, apague o que tem dentro e digite isto:

```listing
@page "/"
<title>Our stock</title>
<link rel="stylesheet"
  href="/Site.css">
<div class="bar">
  Our stock
</div>
<div class="card">
<h1>Hello!</h1>
<p>We keep
@Network.Stock().Count
kinds of item.</p>
</div>
```

Agora leia de cima para baixo:

Table: O que cada linha diz

| Linha | O que faz |
| --- | --- |
| `@page "/"` | O endereço da página. O `/` é o que o navegador abre primeiro. |
| `<title>` | O nome que aparece na aba do navegador. |
| `<link ...>` | Veste a página com o Site.css. |
| `<div class="bar">` | Uma caixa. O Site.css diz como ficam um `bar` e um `card`. |
| `<h1>`, `<p>` | Um título e um parágrafo. |
| `@Network.Stock().Count` | Quantos tipos de item a sua rede tem. |

A última linha é a ideia toda do Blazar. Um `@` na página quer dizer: calcule o que vem depois e escreva a resposta aqui. A conta é feita de novo para cada visitante, então o número é sempre o de agora.

## 3. Veja funcionando

1. Aperte [[Ctrl]]+[[Shift]]+[[B]] para compilar. A Saída diz quantos componentes foram lidos, ou em que linha está o erro.
2. Aperte [[Ctrl]]+[[F5]] para iniciar. Por enquanto o site roda neste computador mesmo.
3. Abra um navegador neste computador e digite `localhost`, que quer dizer este próprio computador. A sua página está lá.

Para mudar alguma coisa, pare o site, mude, compile e inicie de novo. Depois recarregue a página.

## 4. Mostre todos os itens

Um número já é um começo. Coloque isto no lugar do `<p>`, dentro do card:

```listing
<ul>
@foreach (StockInfo row
  in Network.Stock()) {
<li>
<img src="item:@row.Id"
  alt="*">
@row.Item: @row.Amount
</li>
}
</ul>
```

O `@foreach` passa pelo estoque um item de cada vez, chama cada um de `row`, e escreve o que está entre as chaves para cada um deles. `row.Item` é o nome do item, `row.Amount` é quantos tem, e `item:` seguido de `row.Id` desenha a imagem dele. Compile, inicie e recarregue: o seu armazenamento virou uma página da web.

## 5. Coloque em um servidor

Até aqui o site só existe enquanto o Virtual Studio está rodando ele. Como um serviço em um servidor, ele fica no ar dia e noite ([](jsc:services)):

1. Compile o site.
2. Abra Projeto, Instalar como serviço...
3. Escolha o servidor, e chame o serviço de `ourstock`.
4. Deixe na porta 80 com http, que é a porta que os navegadores usam quando ninguém diz outra.
5. Marque Iniciar com o servidor e Reiniciar quando cair.
6. Aperte Instalar. No fim, a Saída mostra o endereço do site.

Vá até outro computador, abra o navegador dele e digite aquele endereço. Para subir uma versão nova, compile e instale de novo com o mesmo nome de serviço.

> [!TIP] Um endereço como `rack-07` é difícil de lembrar. O DNS da rede pode dar um nome só para o site ([](jsc:names_and_domains)).

## Para onde ir agora

Table: O que ler depois

| Para... | Leia |
| --- | --- |
| Colocar botões, campos e mais páginas | [](jsc:blazar_pages) |
| Copiar uma loja, uma busca ou um livro de visitas | [](jsc:blazar_examples) |
| Mudar as cores e o layout | [](jsc:styling_a_site) |
| Saber quantos visitantes ele aguenta | [](jsc:blazar_server) |

## Se algo der errado

> [!PROBLEM] A compilação diz que o site não tem página.
> Nenhum arquivo começa com `@page` e um endereço entre aspas que comece com `/`.

> [!PROBLEM] A compilação diz que um bloco nunca é fechado.
> Falta a chave que fecha um `@foreach` ou um `@if`. Conte: cada `{` tem o seu `}`.

> [!PROBLEM] O Novo Projeto não mostra o Aplicativo Web Blazar.
> O Virtual Studio foi instalado sem ele. Abra o Installer, marque Sites Blazar e aperte Modificar.

> [!PROBLEM] O navegador não acha nada em localhost.
> O site não está rodando, ou o navegador está em outro computador. Inicie de novo e olhe a Saída.

> [!PROBLEM] A página diz 0 kinds of item.
> O computador onde o site roda não está em rede nenhuma, ou a rede dele está vazia.

> [!PROBLEM] O Instalar como serviço não lista nenhum servidor.
> Ele lista os computadores desta rede que rodam Linux ou Frames e estão ligados.

> [!SEE] jsc:blazar_pages, jsc:blazar_examples, jsc:blazar_server, jsc:styling_a_site, jsc:virtual_studio
